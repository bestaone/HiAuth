import type { RouteRecordRaw } from 'vue-router';

import { ROLE_TENANT_ADMIN } from '#/common/constants';
import { BasicLayout } from '#/layouts';

const routes: RouteRecordRaw[] = [
  {
    component: BasicLayout,
    name: 'orgMgr',
    path: '/tenantSpace/orgMgr',
    meta: {
      title: '部门管理',
      icon: 'ant-design:bank-twotone',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_TENANT_ADMIN],
    },
    children: [
      {
        name: 'orgList',
        path: '/tenantSpace/orgMgr/list',
        meta: {
          title: '部门列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/tenantSpace/orgMgr/index.vue'),
      },
    ],
  },
  {
    component: BasicLayout,
    name: 'userMgr',
    path: '/tenantSpace/userMgr',
    meta: {
      title: '租户用户管理',
      icon: 'mdi:account-hard-hat-outline',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_TENANT_ADMIN],
    },
    children: [
      {
        name: 'userList',
        path: '/tenantSpace/userMgr/list',
        meta: {
          title: '租户用户列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/tenantSpace/userMgr/index.vue'),
      },
    ],
  },
  {
    component: BasicLayout,
    name: 'roleMgr',
    path: '/tenantSpace/roleMgr',
    meta: {
      title: '角色管理',
      icon: 'ant-design:team-outlined',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_TENANT_ADMIN],
    },
    children: [
      {
        name: 'roleList',
        path: '/tenantSpace/roleMgr/list',
        meta: {
          title: '角色列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/tenantSpace/roleMgr/index.vue'),
      },
    ],
  },
  {
    component: BasicLayout,
    name: 'tenantAppMgr',
    path: '/tenantSpace/tenantAppMgr',
    meta: {
      title: '应用管理',
      icon: 'ant-design:appstore-twotone',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_TENANT_ADMIN],
    },
    children: [
      {
        name: 'tenantAppList',
        path: '/tenantSpace/tenantAppMgr/list',
        meta: {
          title: '应用列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/common/appMgr/index.vue'),
      },
      {
        name: 'appClientList',
        path: '/tenantSpace/appClientMgr/list',
        meta: {
          title: '客户端列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/tenantSpace/appClientMgr/index.vue'),
      },
    ],
  },
  {
    component: BasicLayout,
    name: 'sysMgr',
    path: '/tenantSpace/sysMgr',
    meta: {
      title: '系统管理',
      icon: 'ant-design:setting-outlined',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_TENANT_ADMIN],
    },
    children: [
      {
        name: 'dictMgr',
        path: '/tenantSpace/sysMgr/dictMgr/list',
        meta: {
          title: '字典管理',
          icon: 'material-symbols:book-3-outline',
        },
        component: () => import('#/views/tenantSpace/sysMgr/dictMgr/index.vue'),
      },
    ],
  },
];

export default routes;
