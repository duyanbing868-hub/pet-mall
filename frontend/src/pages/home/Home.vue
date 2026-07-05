<template>
  <TabBar />
  <main class="page">
    <section class="hero">
      <div>
        <h1>宠物用品商城</h1>
        <p>精选宠物食品、清洁护理、智能用品和出行装备，普通用户可直接下单，商家可入驻上架商品。</p>
        <div class="toolbar">
          <router-link class="button" to="/goodslist">浏览全部商品</router-link>
          <router-link v-if="!userStore.user" class="button secondary" to="/login">立即登录</router-link>
        </div>
      </div>
      <section class="panel search-panel">
        <h2>搜索商品</h2>
        <div class="search">
          <input v-model="keyword" placeholder="搜索猫粮、猫砂、智能用品" @keyup.enter="load" />
          <button type="button" @click="load">搜索</button>
        </div>
        <div class="toolbar">
          <button v-for="item in categories" :key="item" class="pill" type="button" @click="selectCategory(item)">
            {{ item }}
          </button>
        </div>
      </section>
    </section>

    <section v-if="recommendations.length" class="panel">
      <h2>智能推荐</h2>
      <p class="muted">根据浏览、搜索、购物车和订单行为生成，属于新增的推荐算法展示。</p>
      <div class="grid">
        <ProductItem v-for="item in recommendations" :key="item.id" :product="item" />
      </div>
    </section>

    <section>
      <h2>热卖商品</h2>
      <div class="grid">
        <ProductItem v-for="item in products" :key="item.id" :product="item" />
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getProducts, trackEvent } from '@/api'
import ProductItem from './ProductItem.vue'
import TabBar from '@/components/home/TabBar.vue'
import { useUserStore } from '@/stores/user'

const keyword = ref('')
const category = ref('')
const products = ref([])
const recommendations = ref([])
const categories = ['宠物食品', '清洁用品', '智能用品', '户外用品', '衣饰用品']
const userStore = useUserStore()

async function load() {
  const data = await getProducts({ keyword: keyword.value, category: category.value })
  products.value = data.products || []
  recommendations.value = data.recommendations || []
  await trackEvent({ eventType: keyword.value || category.value ? 'SEARCH' : 'PAGE_VIEW', source: 'home', quantity: 1 })
}

function selectCategory(value) {
  category.value = value
  load()
}

onMounted(load)
</script>

