<script lang="ts" setup>
import { tenantStatusLabels } from '#/api/core/tenant';
import { ref } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { createTenantApi, updateTenantApi } from '#/api/core/tenant';
import { ACTION } from '#/common/constants';

defineOptions({ name: 'TenantDrawer' });

const drawerAction = ref<ACTION>(ACTION.VIEW);
let gridCallback = () => {};

const [Form, formApi] = useVbenForm({
  commonConfig: {
    componentProps: {
      class: 'w-full',
    },
  },
  handleSubmit: onSubmit,
  schema: [
    {
      component: 'Input',
      componentProps: {
        type: 'hidden',
      },
      fieldName: 'id',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入',
      },
      fieldName: 'name',
      label: '名称：',
      rules: z
        .string()
        .min(5, { message: '长度应在5至30个字符内' })
        .max(30, { message: '长度应在5至30个字符内' }),
    },
    {
      component: 'Input',
      componentProps: () => ({
        disabled: drawerAction.value !== ACTION.ADD,
        maxlength: 5,
        placeholder: '5 位字母或数字，留空自动生成',
      }),
      fieldName: 'code',
      label: '租户编码：',
      rules: z
        .string()
        .regex(/^([A-Za-z0-9]{5})?$/, '租户编码须为 5 位英文字母或数字')
        .optional(),
    },
    {
      component: 'Select',
      componentProps: {
        options: Object.entries(tenantStatusLabels).map(([value, label]) => ({ value, label })),
        placeholder: '请选择',
      },
      fieldName: 'status',
      label: '状态：',
      rules: z.enum(['TRIAL', 'ACTIVE', 'SUSPENDED', 'CANCELLED']),
    },
  ],
  showDefaultActions: false,
});

const [Drawer, drawerApi] = useVbenDrawer<Record<string, any>>({
  onCancel() {
    drawerApi.close();
  },
  onConfirm: async () => {
    await formApi.submitForm();
  },
  onOpenChange(isOpen: boolean) {
    if (isOpen) {
      formApi.resetForm();
      const data = drawerApi.getData();
      if (!data) return;
      const { action, tenant, callback } = data;
      const disabled = action === ACTION.VIEW;
      formApi.setState({ commonConfig: { disabled } });
      drawerApi.setState({ showConfirmButton: !disabled });
      drawerAction.value = action;
      gridCallback = callback;
      if (tenant) {
        formApi.setValues(tenant);
      }
    }
  },
  title: '应用抽屉',
});

async function onSubmit(values: Record<string, any>) {
  const { valid } = await formApi.validate();
  if (!valid) return;
  if (drawerAction.value === ACTION.EDIT) {
    await updateTenantApi({ id: values.id, name: values.name, status: values.status });
  } else if (drawerAction.value === ACTION.ADD) {
    await createTenantApi({ name: values.name, status: values.status, code: values.code || undefined });
  }
  await drawerApi.close();
  await gridCallback();
}
</script>

<template>
  <Drawer>
    <Form />
  </Drawer>
</template>
