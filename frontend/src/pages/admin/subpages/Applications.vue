<template>
  <section class="panel">
    <h2>商家申请审批</h2>
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>商家</th>
          <th>店铺</th>
          <th>说明</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="row.id">
          <td>{{ row.id }}</td>
          <td>{{ row.username }}</td>
          <td>{{ row.shopName }}</td>
          <td>{{ row.reason }}</td>
          <td>{{ statusText(row.status) }}</td>
          <td>
            <button type="button" @click="review(row, 'APPROVED')">通过</button>
            <button class="danger" type="button" @click="review(row, 'REJECTED')">拒绝</button>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminOverview, reviewApplication } from '@/api/admin'

const rows = ref([])
function statusText(status) {
  return { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已拒绝' }[status] || status
}
async function load() {
  rows.value = (await getAdminOverview()).applications || []
}
async function review(row, status) {
  await reviewApplication({ id: row.id, status, comment: '管理员后台处理' })
  ElMessage.success('已处理')
  await load()
}
onMounted(load)
</script>
