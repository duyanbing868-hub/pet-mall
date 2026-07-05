import { defineStore } from 'pinia'

export const useAdminStore = defineStore('admin', {
  state: () => ({
    activeMenu: '/admin/index'
  }),
  actions: {
    setActiveMenu(menu) {
      this.activeMenu = menu
    }
  }
})
