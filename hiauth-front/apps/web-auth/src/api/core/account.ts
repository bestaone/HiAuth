import type { UserInfo } from '@vben/types';

import type { LimitDto, PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

export interface AccountPageDto extends PageDto {
  keyword: string;
  name: string;
  username: string;
  phoneNum: string;
  gender: number;
  status: number;
  registeredAt: string[];
  isSysAdmin: boolean;
}

export interface AccountLimitDto extends LimitDto {
  keyword?: string;
}

export interface AccountCreateDto {
  name?: string;
  avatar?: string;
  username?: string;
  phoneNum?: string;
  gender?: number;
  status?: number;
  isSysAdmin?: boolean;
}

export interface AccountUpdateDto {
  id: string;
  name?: string;
  avatar?: string;
  username?: string;
  phoneNum?: string;
  gender?: number;
  status?: number;
  isSysAdmin?: boolean;
}

export interface AccountVo {
  id: string;
  name: string;
  avatar: string;
  username: string;
  phoneNum: string;
  gender: number;
  status: number;
  registeredAt: string;
  lastLoginAt: string;
  lastLoginIp: null | string;
  isSysAdmin: boolean;
}

/**
 * @description：用户性别
 */
export const GenderType = { 0: '未知', 1: '男', 2: '女' };
export const GenderTypeOpt = [
  { label: '未知', value: 0 },
  { label: '男', value: 1 },
  { label: '女', value: 2 },
];

/**
 * 获取用户信息
 */
export async function getUserInfoApi() {
  return requestClient.post<UserInfo & { isSysAdmin: boolean }>('/api/common/accountInfo');
}

export async function pageAccountApi(params: AccountPageDto) {
  return requestClient.post<PageVo<AccountVo>>(
    '/api/adminSpace/accountMgr/page',
    params,
  );
}

export async function getAccountByIdApi(id: string) {
  return requestClient.post<AccountVo>(
    `/api/adminSpace/accountMgr/findById?id=${id}`,
  );
}

// 新增用户
export async function createAccountApi(params: AccountCreateDto) {
  return requestClient.post<AccountVo>('/api/adminSpace/accountMgr/create', params);
}

export async function updateAccountApi(params: AccountUpdateDto) {
  return requestClient.post<AccountVo>('/api/adminSpace/accountMgr/update', params);
}

export async function deleteAccountsApi(params: { ids: string[] }) {
  return requestClient.post('/api/adminSpace/accountMgr/delete', params);
}
