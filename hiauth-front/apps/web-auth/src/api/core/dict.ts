import type { LimitDto, PageDto, PageVo } from '#/api/core/common';

import { requestClient } from '#/api/request';

export interface DictPageDto extends PageDto {
  keyword: string | undefined;
  code?: string;
  name?: string;
  isRoot: boolean;
}

export interface DictLimitDto extends LimitDto {
  keyword?: string;
  pid?: string;
}

export interface DictCreateDto {
  sort?: number;
  code?: string;
  pid?: string;
  name?: string;
  value?: string;
}

export interface DictUpdateDto {
  id: string;
  sort?: number;
  code?: string;
  pid?: string;
  name?: string;
  value?: string;
  enabled?: boolean;
}

export interface DictVo {
  id: string;
  sort: number;
  code: string;
  pid: string;
  name: string;
  value: string;
  enabled: boolean;
  createdAt: string;
  createdBy?: string | null;
  updatedAt: string;
  updatedBy?: string | null;
  hasChild: boolean;
}

export async function pageDictApi(params: DictPageDto) {
  return requestClient.post<PageVo<DictVo>>(
    '/api/tenantSpace/dictMgr/page',
    params,
  );
}

export async function getDictByIdApi(id: string) {
  return requestClient.post<DictVo>(`/api/tenantSpace/dictMgr/findById?id=${id}`);
}

// 新增用户
export async function createDictApi(params: DictCreateDto) {
  return requestClient.post<DictVo>('/api/tenantSpace/dictMgr/create', params);
}

export async function updateDictApi(params: DictUpdateDto) {
  return requestClient.post<DictVo>('/api/tenantSpace/dictMgr/update', params);
}

export async function deleteDictApi(params: { ids: string[] }) {
  return requestClient.post('/api/tenantSpace/dictMgr/delete', params);
}

export async function findDictApi(params: DictLimitDto) {
  return requestClient.post<DictVo[]>(
    '/api/tenantSpace/dictMgr/findDict',
    params,
  );
}

export async function findSubDictApi(params: DictLimitDto) {
  return requestClient.post<DictVo[]>(
    '/api/tenantSpace/dictMgr/findSubDict',
    params,
  );
}
