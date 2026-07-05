<template>
  <aside class="admin-aside">
    <div class="admin-brand">
      <strong>Pet Mall Admin</strong>
      <span>后台管理系统</span>
    </div>
    <nav class="admin-menu">
      <router-link to="/admin/index">仪表盘</router-link>
      <router-link to="/admin/dashboard">运营看板</router-link>
      <router-link to="/admin/applications">商家审核</router-link>
      <router-link to="/admin/accounts">账号管理</router-link>
      <router-link to="/admin/goods">商品监管</router-link>
      <router-link to="/admin/userProfile">用户画像</router-link>
      <router-link to="/admin/recommend">智能推荐</router-link>
      <router-link to="/admin/chatLog">客服会话</router-link>
      <router-link to="/admin/knowledgeBase">AI 配置</router-link>
      <router-link to="/home">返回商城</router-link>
    </nav>
  </aside>
</template>
