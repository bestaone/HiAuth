import type { AuthApi } from './auth';

import type { LimitDto, PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

export const tenantStatusLabels = {
  TRIAL: '试用',
  ACTIVE: '正常',
  SUSPENDED: '停用',
  CANCELLED: '注销',
} as const;

export type TenantStatus = keyof typeof tenantStatusLabels;

export interface TenantPageDto extends PageDto {
  code?: string;
  keyword?: string;
}

export interface TenantLimitDto extends LimitDto {
  keyword?: string;
}

export interface TenantCreateDto {
  code?: string;
  name?: string;
  status?: TenantStatus;
}

export interface TenantUpdateDto {
  id: string;
  name?: string;
  status?: TenantStatus;
}

export interface TenantVo {
  status: TenantStatus;
  id: string;
  code: string;
  name: string;
  appCount: number;
  orgCount: number;
  userCount: number;
}

export const listTenantApi = () => {
  return requestClient.post<TenantVo[]>('/api/adminSpace/tenantMgr/listTenant');
};

export const pageTenantApi = (params: TenantPageDto) => {
  return requestClient.post<PageVo<TenantVo>>(
    '/api/adminSpace/tenantMgr/page',
    params,
  );
};

export const limitTenantApi = (params: TenantLimitDto) => {
  return requestClient.post<TenantVo[]>('/api/adminSpace/tenantMgr/limit', params);
};

export const getTenantByIdApi = async (id: string) => {
  return requestClient.post<TenantVo>(
    `/api/adminSpace/tenantMgr/findById?id=${id}`,
  );
};

export const createTenantApi = (params: TenantCreateDto) => {
  return requestClient.post<TenantVo>('/api/adminSpace/tenantMgr/create', params);
};

export const updateTenantApi = (params: TenantUpdateDto) => {
  return requestClient.post<TenantVo>('/api/adminSpace/tenantMgr/update', params);
};

export const deleteTenantsApi = (params: { ids: string[] }) => {
  return requestClient.post('/api/adminSpace/tenantMgr/delete', params);
};

export const switchTenantApi = (tid: string) => {
  return requestClient.post<AuthApi.LoginResult>(
    `/api/adminSpace/tenantMgr/switchTenant?tid=${tid}`,
  );
};

export const intoAdminSpaceApi = () => {
  return requestClient.post<AuthApi.LoginResult>('/api/adminSpace/tenantMgr/intoAdminSpace');
};
