<script lang="ts" setup>
import type { Key } from 'ant-design-vue/es/_util/type';
import type { TreeDataNode } from 'ant-design-vue/lib/vc-tree-select/interface';

import type { VxeGridListeners, VxeGridProps } from '#/adapter/vxe-table';
import type { UserVo } from '#/api/core/user';

import { onMounted, ref } from 'vue';

import { Page, useVbenDrawer } from '@vben/common-ui';

import { Button, Flex, Input, Popconfirm, Tree } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { YesOrNoUseBool } from '#/api/core/common';
import { orgTreeApi } from '#/api/core/org';
import { deleteUsersApi, getUserByIdApi, pageUserApi } from '#/api/core/user';
import { ACTION } from '#/common/constants';

import UserDrawerCom from './user-drawer.vue';

const { Search } = Input;

const orgIds = ref<string[]>([]);
const keyword = ref<string>();

const gridOptions: VxeGridProps<UserVo> = {
  height: 'auto',
  size: 'medium',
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
    { title: '序号', type: 'seq', width: 50 },
    { field: 'no', title: '工号' },
    { field: 'name', title: '展示名称' },
    { field: 'email', title: '邮箱' },
    {
      field: 'isTenantAdmin',
      title: '企业管理员',
      slots: { default: 'isTenantAdmin' },
    },
    { field: 'createdAt', title: '创建时间', formatter: 'formatDateTime' },
    {
      field: 'action',
      fixed: 'right',
      slots: { default: 'action' },
      title: '操作',
      width: 160,
    },
  ],
  pagerConfig: {},
  proxyConfig: {
    ajax: {
      query: async ({ page }) => {
        return await pageUserApi({
          pageNum: page.currentPage,
          pageSize: page.pageSize,
          orgIds: orgIds.value,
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

const gridEvents: VxeGridListeners<UserVo> = {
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

const [UserDrawer, userDrawerApi] = useVbenDrawer({
  connectedComponent: UserDrawerCom,
});

async function reloadGrid() {
  await gridApi.query();
}

async function onSearch(value: string) {
  keyword.value = value;
  await gridApi.query();
}

async function viewDrawer(vo: UserVo) {
  const user: UserVo = await getUserByIdApi(vo.id);
  userDrawerApi.setState({ title: '查看' });
  userDrawerApi.setData({ action: ACTION.VIEW, user });
  userDrawerApi.open();
}

async function addDrawer() {
  userDrawerApi.setState({ title: '新增' });
  userDrawerApi.setData({ action: ACTION.ADD, callback: reloadGrid });
  userDrawerApi.open();
}

async function editDrawer(vo: UserVo) {
  const user: UserVo = await getUserByIdApi(vo.id);
  userDrawerApi.setState({ title: '编辑' });
  userDrawerApi.setData({ action: ACTION.EDIT, user, callback: reloadGrid });
  userDrawerApi.open();
}

async function delUser(row: UserVo) {
  await deleteUsersApi({ ids: [row.id] });
  await reloadGrid();
}

const treeData = ref<TreeDataNode[]>([]);
const expandedKeys = ref<string[]>([]);

async function expandAll() {
  const allKeys: string[] = [];
  const collectKeys = (nodes: TreeDataNode[]) => {
    nodes.forEach((node) => {
      allKeys.push(node.id);
      if (node.children) {
        collectKeys(node.children);
      }
    });
  };
  collectKeys(treeData.value);
  expandedKeys.value = allKeys;
}

async function onSelect(selectedKeys: Key[]) {
  orgIds.value = selectedKeys as string[];
  await gridApi.query();
}

onMounted(async () => {
  treeData.value = await orgTreeApi();
  await expandAll();
});
</script>

<template>
  <Page auto-content-height>
    <Flex :vertical="false" class="h-full">
      <div
        class="rounded-md bg-card"
        style="width: 15%; padding-top: 0.3em; margin-right: 0.6em"
      >
        <div class="item w-full">
          <Input placeholder="输入关键字过滤" />
        </div>
        <div v-if="false" class="item w-full">
          <Button class="w-full">全部</Button>
        </div>
        <div class="item w-full">
          <Tree
            :expanded-keys="expandedKeys"
            :field-names="{ title: 'name', key: 'id', children: 'children' }"
            :tree-data="treeData"
            default-expand-all
            @select="(keys) => onSelect(keys)"
          />
        </div>
      </div>
      <div style="width: 85%">
        <Grid>
          <template #toolbar-actions>
            <Search
              :style="{ width: '240px' }"
              allow-clear
              placeholder="姓名、工号、邮箱"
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
          <template #isTenantAdmin="{ row }">
            <div>
              {{
                YesOrNoUseBool[
                  row.isTenantAdmin?.toString() as keyof typeof YesOrNoUseBool
                ]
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
              @confirm="() => delUser(row)"
            >
              <Button type="link">删除</Button>
            </Popconfirm>
          </template>
        </Grid>
      </div>
    </Flex>
    <UserDrawer />
  </Page>
</template>
<style>
.item {
  padding: 0.3em 0.6em 0;
}
</style>
