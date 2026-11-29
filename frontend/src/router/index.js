import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getRole, homeForRole } from '../utils/auth'

const routes = [
  { path: '/', redirect: () => (getToken() ? homeForRole(getRole()) : '/jobs') },

  // 公开页（游客可浏览）
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  { path: '/jobs', component: () => import('../views/JobBoard.vue'), meta: { public: true } },
  { path: '/jobs/:id', component: () => import('../views/JobDetail.vue'), meta: { public: true } },
  { path: '/companies', component: () => import('../views/CompanyList.vue'), meta: { public: true } },

  // 求职者专属
  { path: '/my/applications', component: () => import('../views/MyApplications.vue'), meta: { role: 'SEEKER' } },
  { path: '/resume/upload', component: () => import('../views/ResumeUpload.vue'), meta: { role: 'SEEKER' } },
  { path: '/resume/history', component: () => import('../views/ResumeHistory.vue'), meta: { role: 'SEEKER' } },
  { path: '/resume/report/:id', component: () => import('../views/ResumeReport.vue'), meta: { role: 'SEEKER' } },

  // 招聘者专属
  { path: '/my/positions', component: () => import('../views/MyPositions.vue'), meta: { role: 'HR' } },
  { path: '/my/received', component: () => import('../views/ReceivedApplications.vue'), meta: { role: 'HR' } },
  { path: '/company', component: () => import('../views/CompanyMine.vue'), meta: { role: 'HR' } },

  // 通用（需登录）
  { path: '/stats', component: () => import('../views/Stats.vue') },
  { path: '/profile', component: () => import('../views/Profile.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = getToken()
  const role = getRole()

  if (to.meta.public) {
    if (to.path === '/login' && token) return homeForRole(role)
    return true
  }
  if (!token) return { path: '/login', query: { redirect: to.fullPath } }
  // 角色不符：踢回自己首页
  if (to.meta.role && to.meta.role !== role) return homeForRole(role)
})

export default router
