<template>
  <section class="panel">
    <h2>前后端数据埋点</h2>
    <p class="muted">记录首页浏览、搜索、商品详情、购物车、订单等前台行为，后端统一落库用于画像和推荐。</p>
    <table>
      <thead>
        <tr>
          <th>时间</th>
          <th>用户</th>
          <th>事件</th>
          <th>商品</th>
          <th>分类</th>
          <th>来源</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="`${row.createdAt}-${row.eventType}-${row.productName}`">
          <td>{{ row.createdAt }}</td>
          <td>{{ row.customerName || '-' }}</td>
          <td>{{ eventText(row.eventType) }}</td>
          <td>{{ row.productName || '-' }}</td>
          <td>{{ row.category || '-' }}</td>
          <td>{{ row.source || '-' }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAnalytics } from '@/api/admin'

const rows = ref([])
function eventText(value) {
  return { PAGE_VIEW: '页面浏览', SEARCH: '搜索', PRODUCT_VIEW: '商品详情', CART_VIEW: '购物车', ORDER_VIEW: '订单', ADD_CART: '加入购物车', CHECKOUT: '下单' }[value] || value
}
onMounted(async () => {
  rows.value = (await getAnalytics()).recentEvents || []
})
</script>
