import type { PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

type ResourceKind = 'MENU' | 'DP';

export interface ResourcePageDto extends PageDto {
  appId: string;
  pid?: string;
  keyword?: string;
  permission?: string;
  path?: string;
  api?: string;
  name?: string;
  type?: ResourceKind;
}

interface ResourceFields {
  pid?: string | null;
  permission?: string | null;
  path?: string;
  api?: string;
  name: string;
  type: ResourceKind;
  sort?: number;
  icon?: string;
  visible?: boolean;
  actions?: { name: string; code: string }[];
  remark?: string;
  extend?: Record<string, unknown>;
}

export interface ResourceCreateDto extends ResourceFields {
  appId: string;
}

export interface ResourceUpdateDto extends ResourceFields {
  id: string;
}

export interface FindResourceIdsByRoleAndAppDto {
  appId: string;
  roleId: string;
}

export interface ResourceVo extends ResourceFields {
  id: string;
  appId: string;
  tid: string;
  createdAt: string;
  updatedAt: string;
}

export const ResourceType = { MENU: '菜单', DP: '动态权限' };
export const ResourceTypeOpt = Object.entries(ResourceType).map(([value, label]) => ({ value, label }));

export const pageResourceApi = (params: ResourcePageDto) => {
  return requestClient.post<PageVo<ResourceVo>>(
    `/api/common/resourceMgr/page`,
    params,
  );
};

export const getResourceByIdApi = async (id: string) => {
  return requestClient.post<ResourceVo>(
    `/api/common/resourceMgr/findById?id=${id}`,
  );
};

export const createResourceApi = (params: ResourceCreateDto) => {
  return requestClient.post<ResourceVo>(
    `/api/common/resourceMgr/create`,
    params,
  );
};

export const updateResourceApi = (params: ResourceUpdateDto) => {
  return requestClient.post<ResourceVo>(
    `/api/common/resourceMgr/update`,
    params,
  );
};

export const deleteResourcesApi = (params: { ids: string[] }) => {
  return requestClient.post(`/api/common/resourceMgr/delete`, params);
};

export const resourceTreeApi = (appId: string) => {
  return requestClient.post(
    `/api/common/resourceMgr/tree?appId=${appId}`,
    {},
  );
};

export const findResourceIdsByRoleAndAppApi = (
  params: FindResourceIdsByRoleAndAppDto,
) => {
  return requestClient.post<string[]>(
    `/api/common/resourceMgr/findResourceIdsByRoleAndApp`,
    params,
  );
};
