import { useAccessStore } from '@vben/stores';

import { baseRequestClient, requestClient } from '#/api/request';

export namespace AuthApi {
  /** 登录接口参数 */
  export interface LoginParams {
    password?: string;
    username?: string;
  }

  export interface SmsCodeDto {
    type: number;
    requestId: string;
    phoneNum: string;
  }

  export interface PhoneNumLoginDto {
    requestId: string;
    phoneNum: string;
    smsCode: string;
  }

  /** 登录接口返回值 */
  export interface LoginResult {
    accessToken: string;
    refreshToken: string;
    accessTokenExpiresAt: number;
    refreshTokenExpiresAt: number;
  }
}

export interface RegisterDto {
  tenantName: string;
  username: string;
  password: string;
  phoneNum: string;
  smsCode: string;
}

/**
 * 登录
 */
export async function loginApi(data: AuthApi.LoginParams) {
  return requestClient.post<AuthApi.LoginResult>('/unpapi/login/account', data);
}

export async function phoneNumLoginApi(data: AuthApi.PhoneNumLoginDto) {
  return requestClient.post<AuthApi.LoginResult>(
    '/unpapi/login/phoneNum',
    data,
  );
}

export async function getSmsCodeApi(data: AuthApi.SmsCodeDto) {
  return requestClient.post<boolean>('/unpapi/captcha/smsCode', data);
}

/**
 * 刷新accessToken
 */
export async function refreshTokenApi() {
  const response = await baseRequestClient.post<{
    data: { data: AuthApi.LoginResult };
  }>('/unpapi/token/refresh', { refreshToken: useAccessStore().refreshToken });
  return response.data.data;
}

export async function logoutApi() {
  return requestClient.post('/api/logout');
}

/**
 * 获取用户权限码
 */
export async function getAccessCodesApi() {
  return requestClient.post<string[]>('/api/common/codes');
}

export async function registerApi(data: RegisterDto) {
  return requestClient.post<boolean>('/unpapi/register', data);
}
