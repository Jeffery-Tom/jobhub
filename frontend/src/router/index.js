import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/resume/upload' },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/resume/upload', component: () => import('../views/ResumeUpload.vue') },
  { path: '/resume/report/:id', component: () => import('../views/ResumeReport.vue') },
  { path: '/resume/history', component: () => import('../views/ResumeHistory.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录只能去登录页
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) return '/login'
  if (to.path === '/login' && token) return '/resume/upload'
})

export default router
