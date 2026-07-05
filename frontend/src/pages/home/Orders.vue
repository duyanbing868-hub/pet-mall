<template>
  <TabBar />
  <main class="page">
    <section class="panel">
      <h1>我的订单</h1>
      <table>
        <thead>
          <tr>
            <th>订单号</th>
            <th>商品</th>
            <th>商家</th>
            <th>金额</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in orders" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.productName }} × {{ row.quantity }}</td>
            <td>{{ row.merchantName || row.merchantId }}</td>
            <td>￥{{ money(row.totalAmount) }}</td>
            <td>{{ statusText(row.status) }}</td>
            <td><button v-if="row.status === 'CREATED'" class="warning" type="button" @click="cancel(row)">取消订单</button></td>
          </tr>
        </tbody>
      </table>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { cancelOrder, getOrders, trackEvent } from '@/api'
import TabBar from '@/components/home/TabBar.vue'

const orders = ref([])

function money(value) {
  return Number(value || 0).toFixed(2)
}

function statusText(status) {
  return { CREATED: '待发货', SHIPPED: '已发货', CANCELLED: '已取消' }[status] || status
}

async function load() {
  const data = await getOrders()
  orders.value = data.orders || []
  await trackEvent({ eventType: 'ORDER_VIEW', source: 'orders', quantity: 1 })
}

async function cancel(row) {
  await cancelOrder({ id: row.id })
  ElMessage.success('订单已取消')
  await load()
}

onMounted(load)
</script>


