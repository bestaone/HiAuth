<script lang="ts" setup>
import type { UserVo } from '#/api/core/user';

import { ref } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';

import { useDebounceFn } from '@vueuse/core';

import { useVbenForm, z } from '#/adapter/form';
import { YesOrNoUseBoolOpt } from '#/api/core/common';
import { orgTreeApi } from '#/api/core/org';
import { createUserApi, findAccountApi, updateUserApi } from '#/api/core/user';
import { limitRoleApi } from '#/api/core/role';
import { ACTION } from '#/common/constants';

defineOptions({ name: 'UserDrawer' });

const accountKeyword = ref('');
const roleKeyword = ref('');
const drawerAction = ref<ACTION>(ACTION.VIEW);
const userRef = ref<UserVo>();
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
        api: orgTreeApi,
        showSearch: true,
        multiple: true,
        treeDefaultExpandAll: true,
        allowClear: true,
        childrenField: 'children',
        labelField: 'name',
        valueField: 'id',
      },
      fieldName: 'orgIds',
      label: '部门：',
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入',
      },
      fieldName: 'name',
      label: '展示名称：',
      rules: z
        .string()
        .min(2, { message: '长度应在2至10个字符内' })
        .max(10, { message: '长度应在2至10个字符内' }),
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: '请输入',
      },
      fieldName: 'no',
      label: '工号：',
      rules: z
        .string()
        .min(2, { message: '长度应在2至10个字符内' })
        .max(10, { message: '长度应在2至10个字符内' }),
    },
    {
      component: 'Input',
      fieldName: 'email',
      label: '邮箱：',
      rules: z.string().email({ message: '请填写正确的邮箱' }),
    },
    {
      component: 'Select',
      componentProps: {
        options: YesOrNoUseBoolOpt,
        placeholder: '请选择',
      },
      fieldName: 'isTenantAdmin',
      label: '管理员：',
      rules: z.boolean({ error: '请选择状态' }),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        api: limitRoleApi,
        labelField: 'name',
        valueField: 'id',
        allowClear: true,
        mode: 'multiple',
        // 禁止本地过滤
        filterOption: false,
        // 搜索词变化时记录下来， 使用useDebounceFn防抖。
        onSearch: useDebounceFn((value: string) => {
          roleKeyword.value = value;
        }, 1000),
        // 远程搜索参数。当搜索词变化时，params也会更新
        params: { keyword: roleKeyword.value },
        showSearch: true,
      },
      fieldName: 'roleIds',
      label: '角色：',
    },
    {
      component: 'ApiSelect',
      componentProps: () => {
        return {
          api: findAccountApi,
          labelField: 'name',
          valueField: 'id',
          allowClear: true,
          // 禁止本地过滤
          filterOption: false,
          // 搜索词变化时记录下来， 使用useDebounceFn防抖。
          onSearch: useDebounceFn((value: string) => {
            accountKeyword.value = value;
          }, 1000),
          // 远程搜索参数。当搜索词变化时，params也会更新
          params: { keyword: accountKeyword.value, accountId: userRef?.value?.accountId },
          showSearch: true,
        };
      },
      fieldName: 'accountId',
      label: '绑定账号：',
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
      const { action, user, callback } = data;
      const disabled = action === ACTION.VIEW;
      formApi.setState({ commonConfig: { disabled } });
      drawerApi.setState({ showConfirmButton: !disabled });
      drawerAction.value = action;
      gridCallback = callback;
      if (user) {
        userRef.value = user;
        formApi.setValues(user);
      }
    }
  },
  title: '应用抽屉',
});

async function onSubmit(values: Record<string, any>) {
  const { valid } = await formApi.validate();
  if (!valid) return;
  if (drawerAction.value === ACTION.EDIT) {
    await updateUserApi({ id: values.id, ...values });
  } else if (drawerAction.value === ACTION.ADD) {
    await createUserApi({ ...values });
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
