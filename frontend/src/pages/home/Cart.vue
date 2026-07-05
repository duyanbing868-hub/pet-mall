<template>
  <TabBar />
  <main class="page">
    <section class="panel">
      <h1>购物车</h1>
      <table>
        <thead>
          <tr>
            <th class="select-cell"><input v-model="checkAll" type="checkbox" @change="toggleAll" /></th>
            <th>商品</th>
            <th>单价</th>
            <th>数量</th>
            <th>小计</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in items" :key="row.cartId">
            <td class="select-cell"><input v-model="selected" :value="row.cartId" type="checkbox" /></td>
            <td>{{ row.productName }}</td>
            <td>￥{{ money(row.price) }}</td>
            <td>
              <div class="qty-control small">
                <button class="qty-btn" type="button" @click="changeQty(row, -1)">-</button>
                <input v-model.number="row.quantity" class="qty-input" type="number" min="1" @change="update(row)" />
                <button class="qty-btn" type="button" @click="changeQty(row, 1)">+</button>
              </div>
            </td>
            <td>￥{{ money(Number(row.price || 0) * Number(row.quantity || 0)) }}</td>
            <td><button class="danger" type="button" @click="remove(row)">移除</button></td>
          </tr>
        </tbody>
      </table>
      <div class="checkout-actions">
        <strong>已选合计：￥{{ money(selectedTotal) }}</strong>
        <button type="button" @click="openCheckout">去结算</button>
      </div>
    </section>

    <div v-if="checkoutVisible" class="modal-overlay">
      <section class="modal-card">
        <header class="modal-header">
          <h2>确认收货地址</h2>
          <button class="icon-close" type="button" @click="checkoutVisible = false">×</button>
        </header>
        <div class="checkout-form">
          <div class="address-grid">
            <label>省<input v-model="address.province" /></label>
            <label>市<input v-model="address.city" /></label>
            <label>区县<input v-model="address.county" /></label>
          </div>
          <label>详细地址<textarea v-model="address.detailAddress" /></label>
          <div class="checkout-confirm">
            <strong>应付：￥{{ money(selectedTotal) }}</strong>
            <button type="button" @click="submit">提交订单</button>
          </div>
        </div>
      </section>
    </div>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { checkout, getCart, removeCart, trackEvent, updateCart } from '@/api'
import TabBar from '@/components/home/TabBar.vue'

const router = useRouter()
const items = ref([])
const selected = ref([])
const checkAll = ref(false)
const checkoutVisible = ref(false)
const address = reactive({ province: '上海市', city: '上海市', county: '浦东新区', detailAddress: '世纪大道 1 号' })

const selectedTotal = computed(() => items.value
  .filter(item => selected.value.includes(item.cartId))
  .reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 0), 0))

function money(value) {
  return Number(value || 0).toFixed(2)
}

async function load() {
  const data = await getCart()
  items.value = data.items || []
  selected.value = items.value.map(item => item.cartId)
  checkAll.value = selected.value.length === items.value.length && items.value.length > 0
  await trackEvent({ eventType: 'CART_VIEW', source: 'cart', quantity: 1 })
}

function toggleAll() {
  selected.value = checkAll.value ? items.value.map(item => item.cartId) : []
}

async function changeQty(row, delta) {
  row.quantity = Math.max(1, Number(row.quantity || 1) + delta)
  await update(row)
}

async function update(row) {
  row.quantity = Math.max(1, Number(row.quantity || 1))
  await updateCart({ productId: row.productId, quantity: row.quantity })
}

async function remove(row) {
  await removeCart({ productId: row.productId })
  await load()
}

function openCheckout() {
  if (!selected.value.length) {
    ElMessage.warning('请先选择商品')
    return
  }
  checkoutVisible.value = true
}

async function submit() {
  await checkout({ selectedCartIds: selected.value, ...address })
  ElMessage.success('结算成功')
  router.push('/orders')
}

onMounted(load)
</script>


