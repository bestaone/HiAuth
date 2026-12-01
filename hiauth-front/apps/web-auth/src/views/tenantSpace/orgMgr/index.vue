<script lang="ts" setup>
import type { VxeGridListeners, VxeGridProps } from '#/adapter/vxe-table';
import type { OrgVo } from '#/api/core/org';

import { ref } from 'vue';

import { Page, useVbenDrawer } from '@vben/common-ui';

import { Button, Input, Popconfirm } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { EnableStatusUseNum } from '#/api/core/common';
import { deleteOrgsApi, getOrgByIdApi, pageOrgApi } from '#/api/core/org';
import { ACTION } from '#/common/constants';

import OrgDrawerCom from './org-drawer.vue';

const { Search } = Input;

const keyword = ref<string>();

const gridOptions: VxeGridProps<OrgVo> = {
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
    { field: 'code', title: '编号' },
    {
      field: 'status',
      title: '状态',
      slots: { default: 'status' },
      width: 80,
    },
    { field: 'remark', title: '备注' },
    { field: 'createdAt', title: '创建时间', formatter: 'formatDateTime' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 160,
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
    expandAll: true,
  },
  proxyConfig: {
    ajax: {
      query: async ({ page }) => {
        return await pageOrgApi({
          pageNum: page.currentPage,
          pageSize: page.pageSize,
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

const gridEvents: VxeGridListeners<OrgVo> = {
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

const [OrgDrawer, orgDrawerApi] = useVbenDrawer({
  connectedComponent: OrgDrawerCom,
});

async function reloadGrid() {
  await gridApi.query();
  await gridApi.grid?.setAllTreeExpand(true);
}

async function onSearch(value: string) {
  keyword.value = value;
  await gridApi.query();
  await gridApi.grid?.setAllTreeExpand(true);
}

async function viewDrawer(vo: OrgVo) {
  const org: OrgVo = await getOrgByIdApi(vo.id);
  orgDrawerApi.setState({ title: '查看' });
  orgDrawerApi.setData({ action: ACTION.VIEW, org });
  orgDrawerApi.open();
}

async function addDrawer() {
  orgDrawerApi.setState({ title: '新增' });
  orgDrawerApi.setData({ action: ACTION.ADD, callback: reloadGrid });
  orgDrawerApi.open();
}

async function editDrawer(vo: OrgVo) {
  const org: OrgVo = await getOrgByIdApi(vo.id);
  orgDrawerApi.setState({ title: '编辑' });
  orgDrawerApi.setData({ action: ACTION.EDIT, org, callback: reloadGrid });
  orgDrawerApi.open();
}

async function delOrg(row: OrgVo) {
  await deleteOrgsApi({ ids: [row.id] });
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
          placeholder="名称、编号"
          @search="onSearch"
        />
      </template>
      <template #toolbar-tools>
        <Button
          class="vxe-button type--button size--medium is--circle"
          @click="addDrawer"
        >
          <span class="icon-[ant-design--plus-outlined]"></span>
        </Button>
      </template>
      <template #status="{ row }">
        <div>
          {{
            EnableStatusUseNum[row.status as keyof typeof EnableStatusUseNum]
          }}
        </div>
      </template>
      <template #action="{ row }">
        <Button type="link" @click="editDrawer(row)">编辑</Button>
        <Popconfirm
          :description="`确定要删除【${row.name}】?`"
          cancel-text="否"
          ok-text="是"
          title="删除"
          @confirm="() => delOrg(row)"
        >
          <Button type="link">删除</Button>
        </Popconfirm>
      </template>
    </Grid>
    <OrgDrawer />
  </Page>
</template>
