<template>
  <AdminHeader />
  <main class="page">
    <router-view />
  </main>
</template>

<script setup>
import AdminHeader from '@/components/admin/AdminHeader.vue'
</script>
