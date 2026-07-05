<template>
  <header class="topbar">
    <div class="topbar-left">
      <router-link to="/home">返回首页</router-link>
      <router-link class="brand" to="/admin/index">管理员后台</router-link>
    </div>
    <nav class="topbar-actions">
      <span v-if="userStore.user" class="account-badge">{{ userStore.user.displayName }} / {{ userStore.user.role }}</span>
      <button class="secondary" type="button" @click="logout">退出</button>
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
  router.push('/login')
}
</script>
