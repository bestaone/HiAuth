<script lang="ts" setup>
import { tenantStatusLabels } from '#/api/core/tenant';
import type { TenantStatus, TenantVo } from '#/api/core/tenant';

import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';

import { useVbenDrawer } from '@vben/common-ui';
import { resetAllStores } from '@vben/stores';

import { Button, Card, List, Popconfirm } from 'ant-design-vue';

import {
  deleteTenantsApi,
  getTenantByIdApi,
  switchTenantApi,
  listTenantApi,
} from '#/api/core/tenant';
import { ACTION } from '#/common/constants';
import { useAuthStore } from '#/store';

import TenantDrawerCom from './tenant-drawer.vue';

const router = useRouter();
const authStore = useAuthStore();

const tenants = ref<TenantVo[]>();

function statusLabel(status: TenantStatus) {
  return tenantStatusLabels[status];
}

onMounted(async () => {
  await reloadGrid();
});

const [TenantDrawer, tenantDrawerApi] = useVbenDrawer({
  connectedComponent: TenantDrawerCom,
});

async function mgrTenant(tenant: TenantVo) {
  const tokens = await switchTenantApi(tenant.id);
  await resetAllStores();
  await authStore.changeSpace(tokens, async () => {
    await router.replace(`/?r=${Date.now()}`);
  });
}

async function reloadGrid() {
  tenants.value = await listTenantApi();
}

async function addDrawer() {
  tenantDrawerApi.setState({ title: '新增' });
  tenantDrawerApi.setData({ action: ACTION.ADD, callback: reloadGrid });
  tenantDrawerApi.open();
}

async function editDrawer(vo: TenantVo) {
  const tenant: TenantVo = await getTenantByIdApi(vo.id);
  tenantDrawerApi.setState({ title: '编辑' });
  tenantDrawerApi.setData({ action: ACTION.EDIT, tenant, callback: reloadGrid });
  tenantDrawerApi.open();
}

async function del(row: TenantVo) {
  await deleteTenantsApi({ ids: [row.id] });
  await reloadGrid();
}
</script>

<template>
  <div style="padding: 20px">
    <List :data-source="tenants" :grid="{ gutter: 16 }">
      <template #renderItem="{ item }">
        <List.Item row-key="id" style="padding: 0">
          <Card
            :key="item.id"
            :title="item.name"
            hoverable
            style="width: 260px"
          >
            <template #cover>
              <img
                alt="example"
                src="https://gw.alipayobjects.com/zos/rmsportal/JiqGstEfoWAOHiTxclqi.png"
              />
            </template>
            <p>租户编码：{{ item.code }}</p>
            <p>企业状态：{{ statusLabel(item.status) }}</p>
            <p>部门数量：{{ item.orgCount }}个</p>
            <p>用户数量：{{ item.orgCount }}个</p>
            <template #actions>
              <Button type="text" @click="mgrTenant(item)">
                <span class="icon-[ant-design--file-search-outlined]"></span>
              </Button>
              <Button type="text" @click="editDrawer(item)">
                <span class="icon-[ant-design--edit-twotone]"></span>
              </Button>
              <Popconfirm
                :description="`确定要删除【${item.name}】?`"
                cancel-text="否"
                ok-text="是"
                title="删除"
                @confirm="() => del(item)"
              >
                <Button type="text">
                  <span class="icon-[ant-design--delete-outlined]"></span>
                </Button>
              </Popconfirm>
            </template>
          </Card>
        </List.Item>
      </template>
    </List>
    <Button @click="addDrawer">创建企业</Button>
    <TenantDrawer />
  </div>
</template>
