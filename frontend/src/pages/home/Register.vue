<template>
  <main class="auth-page">
    <TabBar />
    <section class="auth-shell">
      <div class="panel auth-card wide">
        <h1>注册账号</h1>
        <form class="auth-form" @submit.prevent="submit">
          <div class="form-grid">
            <label class="form-row">用户名<input v-model="form.username" /></label>
            <label class="form-row">密码<input v-model="form.password" type="password" /></label>
            <label class="form-row">显示名<input v-model="form.displayName" /></label>
            <label class="form-row">手机号<input v-model="form.phone" /></label>
            <label class="form-row">角色
              <select v-model="form.role">
                <option value="CUSTOMER">普通用户</option>
                <option value="MERCHANT">商家</option>
              </select>
            </label>
            <label v-if="form.role === 'MERCHANT'" class="form-row">店铺名称<input v-model="form.shopName" /></label>
            <label v-if="form.role === 'MERCHANT'" class="form-row full">申请说明<textarea v-model="form.reason" /></label>
          </div>
          <button class="auth-submit" type="submit">注册</button>
        </form>
        <div class="auth-switch">
          <router-link to="/login">已有账号？去登录</router-link>
          <router-link to="/home">返回首页</router-link>
        </div>
      </div>
    </section>
  </main>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'
import TabBar from '@/components/home/TabBar.vue'

const router = useRouter()
const form = reactive({ username: '', password: '', displayName: '', phone: '', role: 'CUSTOMER', shopName: '', reason: '' })

async function submit() {
  const data = await register(form)
  ElMessage.success(data.message || '注册成功')
  router.push('/login')
}
</script>
