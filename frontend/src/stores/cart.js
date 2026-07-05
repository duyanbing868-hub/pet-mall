import { defineStore } from 'pinia'
import { getCart } from '@/api/mall'

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [],
    total: 0
  }),
  actions: {
    async refresh() {
      const data = await getCart()
      this.items = data.items || []
      this.total = data.total || 0
    }
  }
})
