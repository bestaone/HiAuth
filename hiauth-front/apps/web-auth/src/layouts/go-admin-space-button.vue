<script setup lang="ts">
import { useRouter } from 'vue-router';

import { resetAllStores } from '@vben/stores';

import { Button } from 'ant-design-vue';

import { intoAdminSpaceApi } from '#/api/core/tenant';
import { useAuthStore } from '#/store';

const router = useRouter();
const authStore = useAuthStore();

async function onClick() {
  const tokens = await intoAdminSpaceApi();
  resetAllStores();
  await authStore.changeSpace(tokens, async () => {
    await router.replace(`/?r=${Date.now()}`);
  });
}
</script>

<template>
  <Button
    class="mr-1 inline-flex w-8 items-center justify-center px-1"
    type="text"
    @click="onClick()"
  >
    <span class="icon-[ant-design--swap-outlined]"></span>
  </Button>
</template>
