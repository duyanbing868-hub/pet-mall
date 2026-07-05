<template>
  <section class="panel">
    <h2>账号管理</h2>
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>用户名</th>
          <th>角色</th>
          <th>显示名</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="`${row.role}-${row.id}`">
          <td>{{ row.id }}</td>
          <td>{{ row.username }}</td>
          <td>{{ roleText(row.role) }}</td>
          <td>{{ row.displayName }}</td>
          <td>{{ statusText(row.status) }}</td>
          <td><button class="warning" type="button" @click="toggle(row)">{{ row.status === 'ACTIVE' ? '禁用' : '启用' }}</button></td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAdminOverview, updateAccountStatus } from '@/api/admin'

const rows = ref([])
function roleText(role) {
  return { ADMIN: '管理员', MERCHANT: '商家', CUSTOMER: '普通用户' }[role] || role
}
function statusText(status) {
  return { ACTIVE: '正常', DISABLED: '禁用', PENDING: '待审核' }[status] || status
}
async function load() {
  rows.value = (await getAdminOverview()).accounts || []
}
async function toggle(row) {
  await updateAccountStatus({ id: row.id, role: row.role, status: row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE' })
  await load()
}
onMounted(load)
</script>
