<template>
  <header class="topbar">
    <div class="topbar-left">
      <router-link class="brand" to="/home">宠物商城</router-link>
      <router-link v-if="userStore.isCustomer" to="/cart">购物车</router-link>
      <router-link v-if="userStore.isCustomer" to="/orders">我的订单</router-link>
      <router-link v-if="userStore.isMerchant" to="/merchant">商家后台</router-link>
      <router-link v-if="userStore.isAdmin" to="/admin/index">管理员后台</router-link>
    </div>
    <nav class="topbar-actions">
      <span v-if="userStore.user" class="account-badge">{{ userStore.user.displayName }} / {{ userStore.user.role }}</span>
      <router-link v-if="!userStore.user" class="button secondary" to="/login">登录</router-link>
      <router-link v-if="!userStore.user" class="button" to="/register">注册</router-link>
      <button v-if="userStore.user" class="secondary" type="button" @click="logout">退出</button>
    </nav>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
async function logout() {
  await userStore.removeUser()
  router.push('/home')
}
</script>
