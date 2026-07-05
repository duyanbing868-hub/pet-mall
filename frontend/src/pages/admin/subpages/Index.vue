<template>
  <section class="panel">
    <h1>管理员后台</h1>
    <p class="muted">保留原项目的商家申请、账号管理、商品监管流程，新增数据埋点、用户画像、运营看板、智能推荐和 AI 客服配置。</p>
  </section>

  <section class="metrics">
    <div class="metric"><span>商家申请</span><strong>{{ overview.applications?.length || 0 }}</strong></div>
    <div class="metric"><span>账号数量</span><strong>{{ overview.accounts?.length || 0 }}</strong></div>
    <div class="metric"><span>商品数量</span><strong>{{ overview.products?.length || 0 }}</strong></div>
  </section>

  <section class="grid admin-menu">
    <router-link class="card admin-card" to="/admin/applications">
      <div class="card-body">
        <h3>商家申请审批</h3>
        <p class="muted">审核商家入驻申请，通过后商家可以上架商品。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/accounts">
      <div class="card-body">
        <h3>账号管理</h3>
        <p class="muted">管理普通用户、商家和管理员账号状态。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/goods">
      <div class="card-body">
        <h3>所有商家商品</h3>
        <p class="muted">查看和监管平台内所有商家商品。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/dashboard">
      <div class="card-body">
        <h3>运营数据可视化看板</h3>
        <p class="muted">查看转化漏斗、分类收入、今日事件等运营指标。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/eventTrack">
      <div class="card-body">
        <h3>前后端数据埋点</h3>
        <p class="muted">查看用户浏览、搜索、加购、下单等行为事件。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/userProfile">
      <div class="card-body">
        <h3>用户画像系统</h3>
        <p class="muted">沉淀用户偏好分类、价值分层和行为标签。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/recommend">
      <div class="card-body">
        <h3>智能推荐算法</h3>
        <p class="muted">根据用户画像和行为数据查看推荐结果。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/knowledgeBase">
      <div class="card-body">
        <h3>AI 客服配置</h3>
        <p class="muted">持久化保存 API Key、模型地址、提示词并测试调用。</p>
      </div>
    </router-link>
    <router-link class="card admin-card" to="/admin/chatLog">
      <div class="card-body">
        <h3>客服会话记录</h3>
        <p class="muted">查看用户和商家智能客服对话记录。</p>
      </div>
    </router-link>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAdminOverview } from '@/api/admin'

const overview = ref({})
onMounted(async () => {
  overview.value = await getAdminOverview()
})
</script>
