import { defineStore } from 'pinia'
import { me, logout } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null
  }),
  getters: {
    isLogin: (state) => !!state.user,
    isCustomer: (state) => state.user?.role === 'CUSTOMER',
    isMerchant: (state) => state.user?.role === 'MERCHANT',
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async refresh() {
      const data = await me()
      this.user = data.user
      return this.user
    },
    async removeUser() {
      await logout()
      this.user = null
    }
  },
  persist: true
})
