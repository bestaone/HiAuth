<script lang="ts" setup>
import { ref } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import {
  resourceTreeApi,
  ResourceTypeOpt,
  createResourceApi,
  updateResourceApi,
} from '#/api/core/resource';
import { ACTION } from '#/common/constants';

defineOptions({ name: 'ResourceDrawer' });

const drawerAction = ref<ACTION>(ACTION.VIEW);
const appIdRef = ref<string>('');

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
      component: 'ApiTreeSelect',
      componentProps: {
        api: getArTree,
        allowClear: true,
        childrenField: 'children',
        labelField: 'name',
        valueField: 'id',
      },
      fieldName: 'pid',
      label: '父权限：',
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
        .min(2, { message: '长度应在2至20个字符内' })
        .max(20, { message: '长度应在2至20个字符内' }),
    },
    {
      component: 'Select',
      componentProps: {
        options: ResourceTypeOpt,
        placeholder: '请选择',
      },
      fieldName: 'type',
      label: '类型：',
      defaultValue: 'MENU',
      rules: z.enum(['MENU', 'DP']),
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入',
      },
      fieldName: 'permission',
      label: '权限编码：',
      rules: z.string().trim().min(1, '请输入权限编码').max(100),
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入',
      },
      fieldName: 'path',
      label: '页面地址：',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入',
      },
      fieldName: 'api',
      label: '接口地址：',
    },
    {
      component: 'Input',
      fieldName: 'icon',
      label: '图标：',
      componentProps: { maxlength: 20 },
    },
    {
      component: 'Switch',
      fieldName: 'visible',
      label: '导航可见：',
      defaultValue: true,
      dependencies: { triggerFields: ['type'], show: (values) => values.type === 'MENU' },
    },
    {
      component: 'InputNumber',
      fieldName: 'sort',
      label: '排序：',
      defaultValue: 0,
      componentProps: { precision: 0 },
    },
    {
      component: 'Textarea',
      fieldName: 'actions',
      label: '操作定义：',
      componentProps: { rows: 4, placeholder: '[{"name":"编辑","code":"edit"}]' },
      rules: jsonField(z.array(z.object({ name: z.string().trim().min(1), code: z.string().trim().min(1) }))),
    },
    {
      component: 'Textarea',
      componentProps: {
        placeholder: '请输入',
        rows: 5,
        showCount: true,
      },
      fieldName: 'extend',
      rules: jsonField(z.record(z.string(), z.unknown())),
      label: '扩展：',
    },
    {
      component: 'Textarea',
      componentProps: {
        placeholder: '请输入',
        rows: 3,
        showCount: true,
        maxlength: 50,
      },
      fieldName: 'remark',
      label: '备注：',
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
      const { appId, action, resource, callback } = data;
      appIdRef.value = appId;
      const disabled = action === ACTION.VIEW;
      formApi.setState({ commonConfig: { disabled } });
      drawerApi.setState({ showConfirmButton: !disabled });
      drawerAction.value = action;
      gridCallback = callback;
      if (resource) {
        formApi.setValues({
          ...resource,
          actions: JSON.stringify(resource.actions ?? [], null, 2),
          extend: JSON.stringify(resource.extend ?? {}, null, 2),
        });
      }
    }
  },
  title: '应用抽屉',
});

function jsonField(schema: z.ZodType) {
  return z.string().optional().refine((value) => {
    if (!value?.trim()) return true;
    try {
      return schema.safeParse(JSON.parse(value)).success;
    } catch {
      return false;
    }
  }, { message: '请输入符合字段格式的 JSON' });
}

async function getArTree() {
  return resourceTreeApi(appIdRef.value);
}

async function onSubmit(values: Record<string, any>) {
  const { valid } = await formApi.validate();
  if (!valid) return;
  const fields = {
    ...values,
    name: values.name,
    type: values.type,
    actions: JSON.parse(values.actions?.trim() || '[]'),
    extend: JSON.parse(values.extend?.trim() || '{}'),
  };
  if (drawerAction.value === ACTION.EDIT) {
    await updateResourceApi({ id: values.id, ...fields });
  } else if (drawerAction.value === ACTION.ADD) {
    await createResourceApi({ appId: appIdRef.value, ...fields });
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
