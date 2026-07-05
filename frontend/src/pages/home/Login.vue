<template>
  <main class="auth-page">
    <TabBar />
    <section class="auth-shell">
      <div class="panel auth-card">
        <h1>账号登录</h1>
        <p class="muted">普通用户、商家、管理员都从这里登录，系统会根据账号角色进入对应页面。</p>
        <form class="auth-form" @submit.prevent="submit">
          <label class="form-row">用户名<input v-model="form.username" autocomplete="username" /></label>
          <label class="form-row">密码<input v-model="form.password" autocomplete="current-password" type="password" /></label>
          <button class="auth-submit" type="submit">登录</button>
        </form>
        <div class="auth-switch">
          <router-link to="/register">还没有账号？去注册</router-link>
          <router-link to="/home">先浏览商品</router-link>
        </div>
        <p class="muted">初始账号：admin1/admin1，user1/user1，seller1/seller1。</p>
      </div>
    </section>
  </main>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import TabBar from '@/components/home/TabBar.vue'

const router = useRouter()
const userStore = useUserStore()
const form = reactive({ username: 'user1', password: 'user1' })

async function submit() {
  const data = await login(form)
  userStore.user = data.user
  ElMessage.success('登录成功')
  router.push(data.user.role === 'ADMIN' ? '/admin/index' : data.user.role === 'MERCHANT' ? '/merchant' : '/home')
}
</script>
