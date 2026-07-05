import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/home', component: () => import('@/pages/home/Home.vue') },
  { path: '/goodslist', component: () => import('@/pages/home/GoodsList.vue') },
  { path: '/goodsDetail', component: () => import('@/pages/home/GoodsDetail.vue') },
  { path: '/cart', component: () => import('@/pages/home/Cart.vue') },
  { path: '/orders', component: () => import('@/pages/home/Orders.vue') },
  { path: '/login', component: () => import('@/pages/home/Login.vue') },
  { path: '/register', component: () => import('@/pages/home/Register.vue') },
  { path: '/user', component: () => import('@/pages/home/User.vue') },
  { path: '/message', component: () => import('@/pages/home/Message.vue') },
  { path: '/chat', component: () => import('@/pages/home/Chat.vue') },
  { path: '/merchant', component: () => import('@/pages/merchant/Dashboard.vue') },
  { path: '/admin/login', redirect: '/login' },
  {
    path: '/admin',
    component: () => import('@/pages/admin/Layout.vue'),
    redirect: '/admin/index',
    children: [
      { path: 'index', component: () => import('@/pages/admin/subpages/Index.vue') },
      { path: 'dashboard', component: () => import('@/pages/admin/subpages/Dashboard.vue') },
      { path: 'goods', component: () => import('@/pages/admin/subpages/Goods.vue') },
      { path: 'accounts', component: () => import('@/pages/admin/subpages/Accounts.vue') },
      { path: 'applications', component: () => import('@/pages/admin/subpages/Applications.vue') },
      { path: 'eventTrack', component: () => import('@/pages/admin/subpages/EventTrack.vue') },
      { path: 'userProfile', component: () => import('@/pages/admin/subpages/UserProfile.vue') },
      { path: 'recommend', component: () => import('@/pages/admin/subpages/Recommend.vue') },
      { path: 'chatLog', component: () => import('@/pages/admin/subpages/ChatLog.vue') },
      { path: 'knowledgeBase', component: () => import('@/pages/admin/subpages/KnowledgeBase.vue') },
      { path: 'setting', component: () => import('@/pages/admin/subpages/Setting.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()
  if (!userStore.user) {
    try {
      await userStore.refresh()
    } catch (error) {
      userStore.user = null
    }
  }
  if (to.path.startsWith('/admin') && userStore.user?.role !== 'ADMIN') {
    return '/login'
  }
  if (to.path === '/merchant' && userStore.user?.role !== 'MERCHANT') {
    return '/login'
  }
  return true
})

export default router
