import type { AccountLimitDto, AccountVo } from '#/api';
import type { PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

export interface UserPageDto extends PageDto {
  tid?: string;
  orgIds?: string[];
  keyword?: string;
  name?: string;
}

export interface UserCreateDto {
  tid?: string;
  accountId?: string;
  no?: string;
  name?: string;
  email?: string;
  isTenantAdmin?: boolean;
  orgIds?: string[];
  roleIds?: string[];
}

export interface UserUpdateDto {
  id: string;
  accountId?: string;
  no?: string;
  name?: string;
  email?: string;
  isTenantAdmin?: boolean;
  orgIds?: string[];
  roleIds?: string[];
}

export interface UserVo {
  id: string;
  tid: string;
  accountId: string;
  no: string;
  name: string;
  email: string;
  createdAt: string;
  isTenantAdmin: boolean;
  orgIds: string[];
}

export const pageUserApi = (params: UserPageDto) => {
  return requestClient.post<PageVo<UserVo>>(
    '/api/tenantSpace/userMgr/page',
    params,
  );
};

export const getUserByIdApi = async (id: string) => {
  return requestClient.post<UserVo>(`/api/tenantSpace/userMgr/findById?id=${id}`);
};

// 新增用户
export const createUserApi = (params: UserCreateDto) => {
  return requestClient.post<UserVo>('/api/tenantSpace/userMgr/create', params);
};

export const updateUserApi = (params: UserUpdateDto) => {
  return requestClient.post<UserVo>('/api/tenantSpace/userMgr/update', params);
};

export const deleteUsersApi = (params: { ids: string[] }) => {
  return requestClient.post('/api/tenantSpace/userMgr/delete', params);
};

export const findAccountApi = (params: AccountLimitDto) => {
  return requestClient.post<AccountVo[]>('/api/tenantSpace/userMgr/findAccount', params);
};
