import type { LimitDto, PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

export interface RolePageDto extends PageDto {
  tid?: string;
  name?: string;
}

export interface RoleLimitDto extends LimitDto {
  keyword?: string;
}

export interface RoleCreateDto {
  tid?: string;
  name?: string;
  description?: string;
  enabled?: boolean;
}

export interface RoleUpdateDto {
  id: string;
  name?: string;
  description?: string;
  enabled?: boolean;
}

export interface RoleAuthDto {
  appId: string;
  roleId: string | undefined;
  resourceIds: string[];
  actions?: Record<string, string[]>;
}

export interface RoleVo {
  id: string;
  tid: string;
  name: string;
  createdAt: string;
  description: string;
  enabled: boolean;
}

export const pageRoleApi = (params: RolePageDto) => {
  return requestClient.post<PageVo<RoleVo>>(
    '/api/tenantSpace/roleMgr/page',
    params,
  );
};

export const limitRoleApi = (params: RoleLimitDto) => {
  return requestClient.post<RoleVo[]>('/api/tenantSpace/roleMgr/limit', params);
};

export const getRoleByIdApi = async (id: string) => {
  return requestClient.post<RoleVo>(`/api/tenantSpace/roleMgr/findById?id=${id}`);
};

// 新增用户
export const createRoleApi = (params: RoleCreateDto) => {
  return requestClient.post<RoleVo>('/api/tenantSpace/roleMgr/create', params);
};

export const updateRoleApi = (params: RoleUpdateDto) => {
  return requestClient.post<RoleVo>('/api/tenantSpace/roleMgr/update', params);
};

export const deleteRolesApi = (params: { ids: string[] }) => {
  return requestClient.post('/api/tenantSpace/roleMgr/delete', params);
};

export const authRoleApi = (params: RoleAuthDto) => {
  return requestClient.post<boolean>('/api/tenantSpace/roleMgr/auth', params);
};
