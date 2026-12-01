<script lang="ts" setup>
import type { VxeGridListeners, VxeGridProps } from '#/adapter/vxe-table';
import type { ResourceVo } from '#/api/core/resource';

import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';

import { Page, useVbenDrawer } from '@vben/common-ui';
import { useUserStore } from '@vben/stores';

import { Button, Input, Popconfirm } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  ResourceType,
  deleteResourcesApi,
  getResourceByIdApi,
  pageResourceApi,
} from '#/api/core/resource';
import { ACTION, ROLE_SYS_ADMIN } from '#/common/constants';

import ResourceDrawerCom from './resource-drawer.vue';

const { Search } = Input;

const route = useRoute();
const userStore = useUserStore();

const appIdRef = ref<string>('');
const keyword = ref<string>();
const roles = userStore.userInfo?.roles ?? [];
const isSysAdmin: boolean = roles.some((role) => ROLE_SYS_ADMIN.includes(role));

onMounted(async () => {
  appIdRef.value = route.params.id as string;
});

const gridOptions: VxeGridProps<ResourceVo> = {
  height: 'auto',
  size: 'medium',
  align: 'left',
  border: true,
  keepSource: true,
  checkboxConfig: {
    highlight: true,
  },
  rowConfig: {
    isCurrent: true,
    isHover: true,
  },
  columns: [
    { field: 'name', title: '名称', treeNode: true },
    { field: 'permission', title: '权限编码' },
    { field: 'path', title: '页面地址' },
    { field: 'api', title: '接口地址' },
    {
      field: 'type',
      title: '类型',
      slots: { default: 'type' },
      width: 80,
    },
    { field: 'createdAt', title: '创建时间', formatter: 'formatDateTime' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 160,
      visible: isSysAdmin,
    },
  ],
  pagerConfig: {
    pageSize: 200,
    pageSizes: [200, 500],
  },
  treeConfig: {
    parentField: 'pid',
    rowField: 'id',
    transform: true,
  },
  proxyConfig: {
    ajax: {
      query: async ({ page }) => {
        return await pageResourceApi({
          pageNum: page.currentPage,
          pageSize: page.pageSize,
          appId: appIdRef.value,
          keyword: keyword.value,
        });
      },
    },
    response: {
      result: 'records',
      total: 'totalCount',
    },
  },
  toolbarConfig: {
    custom: true,
    refresh: true,
    zoom: true,
  },
};

const gridEvents: VxeGridListeners<ResourceVo> = {
  cellDblclick: (e) => {
    if (e.column.field !== 'action') {
      viewDrawer(e.row);
      e.$event.stopPropagation();
    }
  },
};

const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions,
  gridEvents,
});

const [ResourceDrawer, resourceDrawerApi] = useVbenDrawer({
  connectedComponent: ResourceDrawerCom,
});

async function reloadGrid() {
  await gridApi.query();
}

async function onSearch(value: string) {
  keyword.value = value;
  await gridApi.query();
}

async function viewDrawer(vo: ResourceVo) {
  const resource: ResourceVo = await getResourceByIdApi(vo.id);
  resourceDrawerApi.setState({ title: '查看' });
  resourceDrawerApi.setData({
    appId: appIdRef.value,
    action: ACTION.VIEW,
    resource,
  });
  resourceDrawerApi.open();
}

async function addDrawer() {
  resourceDrawerApi.setState({ title: '新增' });
  resourceDrawerApi.setData({
    appId: appIdRef.value,
    action: ACTION.ADD,
    callback: reloadGrid,
  });
  resourceDrawerApi.open();
}

async function editDrawer(vo: ResourceVo) {
  const resource: ResourceVo = await getResourceByIdApi(vo.id);
  resourceDrawerApi.setState({ title: '编辑' });
  resourceDrawerApi.setData({
    appId: appIdRef.value,
    action: ACTION.EDIT,
    resource,
    callback: reloadGrid,
  });
  resourceDrawerApi.open();
}

async function delResource(row: ResourceVo) {
  await deleteResourcesApi({ ids: [row.id] });
  await reloadGrid();
}
</script>

<template>
  <Page auto-content-height>
    <Grid>
      <template #toolbar-actions>
        <Search
          :style="{ width: '240px' }"
          allow-clear
          placeholder="名称、权限编码"
          @search="onSearch"
        />
      </template>
      <template #toolbar-tools>
        <Button
          v-show="isSysAdmin"
          class="vxe-button type--button size--medium is--circle"
          @click="addDrawer"
        >
          <span class="icon-[ant-design--plus-outlined]"></span>
        </Button>
      </template>
      <template #type="{ row }">
        <div>
          {{ ResourceType[row.type as keyof typeof ResourceType] }}
        </div>
      </template>
      <template #action="{ row }">
        <Button type="link" @click="editDrawer(row)">编辑</Button>
        <Popconfirm
          :description="`确定要删除【${row.name}】?`"
          cancel-text="否"
          ok-text="是"
          title="删除"
          @confirm="() => delResource(row)"
        >
          <Button type="link">删除</Button>
        </Popconfirm>
      </template>
    </Grid>
    <ResourceDrawer />
  </Page>
</template>
