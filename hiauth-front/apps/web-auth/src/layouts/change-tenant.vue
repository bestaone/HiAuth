<script lang="ts" setup>
import type { TenantVo } from '#/api/core/tenant';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { useVbenModal } from '@vben/common-ui';
import { resetAllStores } from '@vben/stores';

import { Select } from 'ant-design-vue';

import { switchTenantApi, listTenantApi } from '#/api/core/tenant';
import { useAuthStore } from '#/store';

const router = useRouter();
const authStore = useAuthStore();
const tenants = ref<TenantVo[]>([]);
const selected = ref<string>();
const [Modal, modalApi] = useVbenModal({
  onCancel() {
    modalApi.close();
  },
  async onOpenChange(open) {
    if (open) {
      selected.value = undefined;
      tenants.value = await listTenantApi();
    }
  },
  async onConfirm() {
    if (!selected.value) return;
    modalApi.lock();
    try {
      const tokens = await switchTenantApi(selected.value);
      resetAllStores();
      await authStore.changeSpace(tokens, async () => {
        await router.replace(`/?r=${Date.now()}`);
      });
      modalApi.close();
    } finally {
      modalApi.unlock();
    }
  },
});
</script>
<template>
  <Modal class="w-[480px]" title="切换组织">
    <Select
      v-model:value="selected"
      class="w-full"
      placeholder="请选择组织"
      :options="tenants.map((tenant) => ({ label: tenant.name, value: tenant.id }))"
    />
  </Modal>
</template>
