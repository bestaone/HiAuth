/**
 * 该文件可自行根据业务逻辑进行调整
 */
import type { RequestClientOptions } from '@vben/request';

import { useAppConfig } from '@vben/hooks';
import { preferences } from '@vben/preferences';
import {
  defaultResponseInterceptor,
  errorMessageResponseInterceptor,
  RequestClient,
} from '@vben/request';
import { useAccessStore } from '@vben/stores';

import { message } from 'ant-design-vue';

import { useAuthStore } from '#/store';

import { refreshTokenApi } from './core';

const { apiURL } = useAppConfig(import.meta.env, import.meta.env.PROD);

function createRequestClient(baseURL: string, options?: RequestClientOptions) {
  const client = new RequestClient({
    ...options,
    baseURL,
  });

  /**
   * 重新认证逻辑
   */
  async function doReAuthenticate() {
    console.warn('Access token or refresh token is invalid or expired. ');
    const accessStore = useAccessStore();
    const authStore = useAuthStore();
    accessStore.setAccessToken(null);
    accessStore.setRefreshToken(null);
    if (
      preferences.app.loginExpiredMode === 'modal' &&
      accessStore.isAccessChecked
    ) {
      accessStore.setLoginExpired(true);
    } else {
      await authStore.logout();
    }
  }

  let refreshPromise: Promise<void> | undefined;

  function refreshAccessToken() {
    const store = useAccessStore();
    const refreshToken = store.refreshToken;
    refreshPromise ??= refreshTokenApi()
      .then((tokens) => {
        // 退出或切换组织后，旧会话的刷新结果不能覆盖当前身份。
        if (store.refreshToken !== refreshToken) {
          throw new Error('会话已切换，请重试');
        }
        store.setAccessToken(tokens.accessToken);
        store.setRefreshToken(tokens.refreshToken);
      })
      .catch(async (error) => {
        if (error.response?.status === 401 && store.refreshToken === refreshToken) {
          await doReAuthenticate();
        }
        throw error;
      })
      .finally(() => {
        refreshPromise = undefined;
      });
    return refreshPromise;
  }

  function formatToken(token: null | string) {
    return token ? `Bearer ${token}` : null;
  }

  // 请求头处理
  client.addRequestInterceptor({
    fulfilled: async (config) => {
      const accessStore = useAccessStore();

      config.headers.Authorization = formatToken(accessStore.accessToken);
      config.headers['Accept-Language'] = preferences.app.locale;
      return config;
    },
  });

  // 处理返回的响应数据格式
  client.addResponseInterceptor(
    defaultResponseInterceptor({
      codeField: 'code',
      dataField: 'data',
      successCode: 100_000,
    }),
  );

  client.addResponseInterceptor({
    rejected: async (error) => {
      const { config, response } = error;
      if (
        response?.status !== 401 ||
        !config.url.startsWith('/api/') ||
        config.url === '/api/logout'
      ) {
        throw error;
      }
      if (response.data?.code !== 100_101 || config.__isRetryRequest) {
        await doReAuthenticate();
        throw error;
      }
      await refreshAccessToken();
      // 请求拦截器会从 store 读取刷新后的 Token。
      return client.request(config.url, { ...config, __isRetryRequest: true });
    },
  });

  // 通用的错误处理,如果没有进入上面的错误处理逻辑，就会进入这里
  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      // 这里可以根据业务进行定制,你可以拿到 error 内的信息进行定制化处理，根据不同的 code 做不同的提示，而不是直接使用 message.error 提示 msg
      // 当前mock接口返回的错误字段是 error 或者 message
      const responseData = error?.response?.data ?? {};
      const errorMessage = responseData?.error ?? responseData?.message ?? '';
      // 如果没有错误信息，则会根据状态码进行提示
      message.error(errorMessage || msg);
    }),
  );

  return client;
}

export const requestClient = createRequestClient(apiURL, {
  responseReturn: 'data',
});

export const baseRequestClient = new RequestClient({ baseURL: apiURL });
