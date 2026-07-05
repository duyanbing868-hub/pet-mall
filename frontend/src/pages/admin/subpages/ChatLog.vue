<template>
  <section class="metrics">
    <div class="metric"><span>客服会话</span><strong>{{ data.sessionCount || 0 }}</strong></div>
    <div class="metric"><span>客服消息</span><strong>{{ data.messageCount || 0 }}</strong></div>
  </section>
  <section class="panel">
    <h2>客服会话记录</h2>
    <p class="muted">用户端和商家端的智能客服对话都会记录在这里，便于管理员查看服务情况。</p>
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>角色</th>
          <th>用户</th>
          <th>标题</th>
          <th>消息数</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in data.chatSessions || []" :key="row.id">
          <td>{{ row.id }}</td>
          <td>{{ roleText(row.userRole) }}</td>
          <td>{{ row.userName }}</td>
          <td>{{ row.title }}</td>
          <td>{{ row.messageCount }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAiConfig } from '@/api/admin'

const data = ref({})
function roleText(role) {
  return { ADMIN: '管理员', MERCHANT: '商家', CUSTOMER: '普通用户' }[role] || role
}
onMounted(async () => {
  data.value = await getAiConfig()
})
</script>
