import type { LimitDto, PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

export interface OrgPageDto extends PageDto {
  tid?: string;
  keyword?: string;
  code?: string;
  name?: string;
  status?: number;
}

export interface OrgLimitDto extends LimitDto {
  tid?: string;
  keyword?: string;
}

export interface OrgCreateDto {
  tid?: string;
  sort?: number;
  code?: string;
  name?: string;
  status?: number;
  remark?: string;
}

export interface OrgUpdateDto {
  id: string;
  sort?: number;
  code?: string;
  name?: string;
  status?: number;
  remark?: string;
}

export interface OrgVo {
  id: string;
  tid: string;
  sort: number;
  code: string;
  name: string;
  createdAt: string;
  status: number;
  remark: string;
}

export const pageOrgApi = (params: OrgPageDto) => {
  return requestClient.post<PageVo<OrgVo>>(
    '/api/tenantSpace/orgMgr/page',
    params,
  );
};

export const limitOrgApi = (params: OrgLimitDto) => {
  return requestClient.post<OrgVo[]>('/api/tenantSpace/orgMgr/limit', params);
};

export const getOrgByIdApi = async (id: string) => {
  return requestClient.post<OrgVo>(`/api/tenantSpace/orgMgr/findById?id=${id}`);
};

export const createOrgApi = (params: OrgCreateDto) => {
  return requestClient.post<OrgVo>('/api/tenantSpace/orgMgr/create', params);
};

export const updateOrgApi = (params: OrgUpdateDto) => {
  return requestClient.post<OrgVo>('/api/tenantSpace/orgMgr/update', params);
};

export const deleteOrgsApi = (params: { ids: string[] }) => {
  return requestClient.post('/api/tenantSpace/orgMgr/delete', params);
};

export const orgTreeApi = () => {
  return requestClient.post('/api/tenantSpace/orgMgr/orgTree', {});
};
