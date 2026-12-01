import type { RouteRecordRaw } from 'vue-router';

import { BasicLayout } from '#/layouts';

const routes: RouteRecordRaw[] = [
  {
    component: BasicLayout,
    name: 'resourceMgr',
    path: '/common/resourceMgr',
    meta: {
      title: '应用配置',
      icon: 'ic:baseline-view-in-ar',
      keepAlive: true,
      order: 1000,
      hideInMenu: true,
    },
    children: [
      {
        name: 'resourceList',
        path: '/common/resourceMgr/list/:id',
        meta: {
          title: '配置列表',
          isHide: true,
        },
        component: () => import('#/views/common/resourceMgr/index.vue'),
      },
    ],
  },
];

export default routes;
