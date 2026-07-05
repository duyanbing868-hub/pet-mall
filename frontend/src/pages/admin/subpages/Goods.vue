<template>
  <section class="panel">
    <h2>所有商家商品</h2>
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>商品</th>
          <th>商家</th>
          <th>分类</th>
          <th>价格</th>
          <th>库存</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="row.id">
          <td>{{ row.id }}</td>
          <td>{{ row.name }}</td>
          <td>{{ row.merchantName }}</td>
          <td>{{ row.category }}</td>
          <td>￥{{ money(row.price) }}</td>
          <td>{{ row.stock }}</td>
          <td>{{ statusText(row.status) }}</td>
          <td><button class="danger" type="button" @click="returnIt(row)">打回</button></td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAdminOverview, returnProduct } from '@/api/admin'

const rows = ref([])
function money(value) {
  return Number(value || 0).toFixed(2)
}
function statusText(status) {
  return { ON_SALE: '上架', OFF_SALE: '下架', RETURNED: '已打回' }[status] || status
}
async function load() {
  rows.value = (await getAdminOverview()).products || []
}
async function returnIt(row) {
  await returnProduct({ id: row.id, reason: '商品信息需修改，请商家完善后重新上架。' })
  await load()
}
onMounted(load)
</script>
