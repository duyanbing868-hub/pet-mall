<template>
  <TabBar />
  <main class="page">
    <router-link class="button secondary back-button" to="/home">返回首页</router-link>
    <section v-if="product" class="panel detail">
      <img :src="product.imageUrl || '/images/pet-default.svg'" alt="商品图片" />
      <div>
        <h1>{{ product.name }}</h1>
        <p class="muted">{{ product.category }} / {{ product.merchantName || product.merchantId }}</p>
        <p class="price">￥{{ money(product.price) }}</p>
        <p>{{ product.description }}</p>
        <p class="muted">库存 {{ product.stock }}</p>

        <div class="qty-control">
          <button class="qty-btn" type="button" @click="decrease">-</button>
          <input v-model.number="quantity" class="qty-input" type="number" min="1" />
          <button class="qty-btn" type="button" @click="increase">+</button>
        </div>

        <div v-if="userStore.isCustomer" class="toolbar">
          <button type="button" @click="add">加入购物车</button>
        </div>
        <p v-else-if="!userStore.user" class="muted">登录普通用户账号后可加入购物车。</p>
        <p v-else class="muted">商家和管理员账号不能购物。</p>
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addCart, getProduct, trackEvent } from '@/api'
import TabBar from '@/components/home/TabBar.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const product = ref(null)
const quantity = ref(1)

function money(value) {
  return Number(value || 0).toFixed(2)
}

function decrease() {
  quantity.value = Math.max(1, Number(quantity.value || 1) - 1)
}

function increase() {
  quantity.value = Number(quantity.value || 1) + 1
}

async function load() {
  const data = await getProduct(route.query.id)
  product.value = data.product
  if (product.value?.id) {
    await trackEvent({ eventType: 'PRODUCT_VIEW', productId: product.value.id, source: 'product-detail', quantity: 1 })
  }
}

async function add() {
  if (!userStore.isCustomer) return
  await addCart({ productId: product.value.id, quantity: quantity.value })
  ElMessage.success('已加入购物车')
}

onMounted(load)
</script>

