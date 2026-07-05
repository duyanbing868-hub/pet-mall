<template>
  <a class="card product-card" href="javascript:void(0)" @click="$router.push(`/goodsDetail?id=${product.id}`)">
    <img :src="product.imageUrl || '/images/pet-default.svg'" alt="">
    <div class="card-body">
      <h3>{{ product.name }}</h3>
      <p class="muted">{{ product.category }} / {{ product.merchantName || '平台商家' }}</p>
      <p>{{ product.description }}</p>
      <p class="price">￥{{ Number(product.price || 0).toFixed(2) }}</p>
    </div>
  </a>
</template>

<script setup>
defineProps({ product: { type: Object, required: true } })
defineEmits(['add'])
</script>
