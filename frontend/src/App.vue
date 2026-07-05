<template>
  <router-view />
  <ChatBubble v-if="userStore.user && !userStore.isAdmin" />
</template>

<script setup>
import ChatBubble from '@/components/home/ChatBubble.vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
</script>
