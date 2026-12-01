import type { RouteRecordRaw } from 'vue-router';

import { ROLE_SYS_ADMIN } from '#/common/constants';
import { BasicLayout } from '#/layouts';

const routes: RouteRecordRaw[] = [
  {
    component: BasicLayout,
    name: 'tenantMgr',
    path: '/adminSpace/tenantMgr',
    meta: {
      title: '租户管理',
      icon: 'ant-design:solution-outlined',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_SYS_ADMIN],
    },
    children: [
      {
        name: 'tenantList',
        path: '/adminSpace/tenantMgr/list',
        meta: {
          title: '租户列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/adminSpace/tenantMgr/index.vue'),
      },
    ],
  },
  {
    component: BasicLayout,
    name: 'accountMgr',
    path: '/adminSpace/accountMgr',
    meta: {
      title: '账号管理',
      icon: 'ant-design:user-outlined',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_SYS_ADMIN],
    },
    children: [
      {
        name: 'accountList',
        path: '/adminSpace/accountMgr/list',
        meta: {
          title: '账号列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/adminSpace/accountMgr/index.vue'),
      },
    ],
  },
  {
    component: BasicLayout,
    name: 'appMgr',
    path: '/adminSpace/appMgr',
    meta: {
      title: '应用管理',
      icon: 'ant-design:appstore-twotone',
      keepAlive: true,
      order: 1000,
      authority: [ROLE_SYS_ADMIN],
    },
    children: [
      {
        name: 'appList',
        path: '/adminSpace/appMgr/list',
        meta: {
          title: '应用列表',
          icon: 'ant-design:bars-outlined',
        },
        component: () => import('#/views/common/appMgr/index.vue'),
      },
    ],
  },
];

export default routes;
