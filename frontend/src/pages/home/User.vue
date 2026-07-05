<template>
  <TabBar />
  <main class="page">
    <section class="panel">
      <h1>个人中心</h1>
      <template v-if="userStore.user">
        <p><strong>{{ userStore.user.displayName }}</strong></p>
        <p class="muted">{{ userStore.user.username }} / {{ roleText(userStore.user.role) }}</p>
        <p v-if="userStore.user.role === 'MERCHANT'">商家审核状态：{{ userStore.user.merchantReviewStatus }}</p>
        <div class="toolbar">
          <button v-if="userStore.isMerchant" type="button" @click="router.push('/merchant')">商家中心</button>
          <button v-if="userStore.isAdmin" type="button" @click="router.push('/admin/index')">管理员后台</button>
          <button class="danger" type="button" @click="logout">退出登录</button>
        </div>
      </template>
      <template v-else>
        <p class="muted">当前未登录。</p>
        <button type="button" @click="router.push('/login')">去登录</button>
      </template>
    </section>
  </main>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import TabBar from '@/components/home/TabBar.vue'

const router = useRouter()
const userStore = useUserStore()
function roleText(role) {
  return { ADMIN: '管理员', MERCHANT: '商家', CUSTOMER: '普通用户' }[role] || role
}
async function logout() {
  await userStore.removeUser()
  router.push('/home')
}
</script>

