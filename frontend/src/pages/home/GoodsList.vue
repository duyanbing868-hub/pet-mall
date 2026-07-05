<template>
  <TabBar />
  <main class="page">
    <section class="panel search-panel">
      <h1>商品列表</h1>
      <div class="search">
        <input v-model="keyword" placeholder="关键词" @keyup.enter="load" />
        <select v-model="category">
          <option value="">全部分类</option>
          <option v-for="item in categories" :key="item" :value="item">{{ item }}</option>
        </select>
        <button type="button" @click="load">筛选</button>
      </div>
      <div class="toolbar">
        <button v-for="item in categories" :key="item" class="pill" type="button" @click="selectCategory(item)">
          {{ item }}
        </button>
      </div>
    </section>

    <div class="grid">
      <ProductItem v-for="item in products" :key="item.id" :product="item" />
    </div>
  </main>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getProducts, trackEvent } from '@/api'
import ProductItem from './ProductItem.vue'
import TabBar from '@/components/home/TabBar.vue'

const categories = ['宠物食品', '清洁用品', '智能用品', '户外用品', '衣饰用品']
const category = ref('')
const keyword = ref('')
const products = ref([])

async function load() {
  const data = await getProducts({ category: category.value, keyword: keyword.value })
  products.value = data.products || []
  await trackEvent({ eventType: 'SEARCH', source: 'goods-list', keyword: keyword.value, quantity: 1 })
}

function selectCategory(value) {
  category.value = value
  load()
}

onMounted(load)
</script>


