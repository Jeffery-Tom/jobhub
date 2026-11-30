<script setup>
import { computed, ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { auth, clearAuth } from './utils/auth'
import request from './utils/request'

const route = useRoute()
const router = useRouter()

const logged = computed(() => !!auth.token)
const role = computed(() => auth.role)
const username = computed(() => auth.username)
const avatar = ref('')

async function loadMe() {
  if (!auth.token) { avatar.value = ''; return }
  try { const d = await request.get('/user/me'); avatar.value = d.avatar || '' } catch {}
}
watch(() => auth.token, loadMe)
onMounted(loadMe)

const isLogin = computed(() => route.path === '/login')
const showShell = computed(() => !isLogin.value && logged.value)

const seekerMenu = [
  { path: '/jobs',          title: '职位大厅',     icon: '🔍' },
  { path: '/companies',     title: '公司广场',     icon: '🏢' },
  { path: '/my/applications', title: '我的投递',   icon: '📋' },
  { path: '/resume/upload', title: '简历分析',     icon: '🤖' },
  { path: '/stats',         title: '数据看板',     icon: '📊' },
  { path: '/profile',       title: '个人资料',     icon: '👤' }
]
const hrMenu = [
  { path: '/my/positions',  title: '职位管理',     icon: '💼' },
  { path: '/my/received',   title: '收到的投递',   icon: '📬' },
  { path: '/company',       title: '我的公司',     icon: '🏭' },
  { path: '/jobs',          title: '职位大厅',     icon: '🔍' },
  { path: '/stats',         title: '数据看板',     icon: '📊' },
  { path: '/profile',       title: '个人资料',     icon: '👤' }
]
const menu = computed(() => role.value === 'HR' ? hrMenu : seekerMenu)

const activeMenu = computed(() => {
  const hit = menu.value.find((m) => route.path === m.path || route.path.startsWith(m.path + '/'))
  return hit ? hit.path : route.path
})

function logout() {
  ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    .then(() => { clearAuth(); router.push('/login') })
    .catch(() => {})
}
</script>

<template>
  <!-- 登录页：独立 -->
  <router-view v-if="isLogin" />

  <!-- 已登录：侧边栏工作台 -->
  <div v-else-if="showShell" class="shell">
    <aside class="side">
      <div class="brand">
        <span class="brand-text">JobHub</span>
        <span class="brand-dot"></span>
      </div>
      <div class="role-badge">{{ role === 'HR' ? '招聘者' : '求职者' }}</div>
      <nav class="menu">
        <router-link
          v-for="m in menu"
          :key="m.path"
          :to="m.path"
          :class="{ on: activeMenu === m.path }"
        >
          <span class="m-icon">{{ m.icon }}</span>
          <span class="m-label">{{ m.title }}</span>
        </router-link>
      </nav>
    </aside>
    <div class="main">
      <header class="top">
        <div class="userbox" @click="router.push('/profile')">
          <el-avatar :size="34" :src="avatar || undefined">{{ (username || '?').charAt(0).toUpperCase() }}</el-avatar>
          <span class="crumb">{{ username }}</span>
        </div>
        <el-button class="btn-logout" size="small" plain @click="logout">退出登录</el-button>
      </header>
      <section class="content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </section>
    </div>
  </div>

  <!-- 游客：公开页 -->
  <div v-else class="guest">
    <header class="guest-top">
      <span class="brand-text">JobHub</span>
      <nav class="guest-nav">
        <router-link to="/jobs">职位大厅</router-link>
        <router-link to="/companies">公司广场</router-link>
      </nav>
      <el-button type="primary" size="small" @click="router.push('/login')">登录 / 注册</el-button>
    </header>
    <section class="guest-content">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </section>
  </div>
</template>

<style>
/* ===================== 全局设计令牌 ===================== */
:root {
  --c-bg:       #fafaf8;
  --c-surface:  #ffffff;
  --c-border:   #e8e8e4;
  --c-text:     #1a1a2e;
  --c-text-2:   #64748b;
  --c-text-3:   #94a3b8;
  --c-accent:   #f59e0b;
  --c-accent-h: #d97706;
  --c-blue:     #3b82f6;
  --c-green:    #10b981;
  --c-red:      #ef4444;
  --c-sidebar:  #0f172a;
  --c-sidebar-hover: #1e293b;
  --c-sidebar-active: rgba(251,191,36,0.12);
  --radius: 12px;
  --radius-sm: 8px;
  --shadow-sm: 0 1px 2px rgba(0,0,0,0.04);
  --shadow:    0 4px 24px rgba(0,0,0,0.06);
  --shadow-lg: 0 12px 48px rgba(0,0,0,0.08);
  --font-en:   'Inter', 'Helvetica Neue', system-ui, sans-serif;
  --font-cn:   'PingFang SC', 'Microsoft YaHei', sans-serif;

  /* Element Plus 主题覆盖 */
  --el-color-primary: #f59e0b;
  --el-color-primary-light-3: #fbbf24;
  --el-color-primary-light-5: #fde68a;
  --el-color-primary-dark-2: #d97706;
  --el-color-success: #10b981;
  --el-color-warning: #f59e0b;
  --el-color-danger: #ef4444;
  --el-color-info: #6366f1;
  --el-border-radius-base: 8px;
  --el-border-radius-small: 6px;
  --el-font-family: var(--font-cn);
}

* { box-sizing: border-box; }
body {
  margin: 0;
  background: var(--c-bg);
  font-family: var(--font-cn);
  color: var(--c-text);
  -webkit-font-smoothing: antialiased;
}
a { text-decoration: none; }

/* Element Plus 全局微调 */
.el-card {
  border-radius: var(--radius) !important;
  border: 1px solid var(--c-border) !important;
  box-shadow: var(--shadow-sm) !important;
  transition: box-shadow .25s ease, transform .2s ease;
}
.el-card:hover:not(.el-table__body-wrapper *) {
  box-shadow: var(--shadow) !important;
}
.el-button--primary {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%) !important;
  border: none !important;
  font-weight: 600 !important;
  letter-spacing: 0.02em;
}
.el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(245,158,11,0.35) !important;
}
.el-button.is-link { color: #2563eb !important; font-weight: 500 !important; }
.el-button.is-link:hover { color: #1d4ed8 !important; }
.el-button.is-link.el-button--danger { color: var(--c-red) !important; }
.el-tag { border-radius: 6px !important; font-weight: 500 !important; }
.el-input__wrapper, .el-textarea__inner {
  border-radius: var(--radius-sm) !important;
  transition: box-shadow .2s !important;
}
.el-input__wrapper:hover, .el-textarea__inner:hover { box-shadow: 0 0 0 1px var(--c-border) inset !important; }
.el-avatar { background: linear-gradient(135deg, #f59e0b, #d97706); color: #fff; font-weight: 600; }

/* 路由动画 */
.page-enter-active { transition: opacity .18s ease, transform .18s ease; }
.page-leave-active   { transition: opacity .12s ease, transform .12s ease; }
.page-enter-from { opacity: 0; transform: translateY(10px); }
.page-leave-to   { opacity: 0; transform: translateY(-6px); }

/* ===================== 工作台布局 ===================== */
.shell { display: flex; min-height: 100vh; }
.side {
  width: 220px;
  background: linear-gradient(180deg, #0f172a 0%, #161e31 100%);
  color: #94a3b8;
  padding: 24px 0;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  border-right: 1px solid rgba(255,255,255,0.05);
}
.brand {
  display: flex; align-items: baseline; gap: 8px;
  padding: 0 24px 6px;
}
.brand-text {
  font-family: var(--font-en);
  font-size: 22px; font-weight: 800; color: #f1f5f9;
  letter-spacing: -0.02em;
}
.brand-dot {
  width: 6px; height: 6px; border-radius: 3px;
  background: var(--c-accent);
  display: inline-block; flex-shrink: 0;
}
.role-badge {
  font-size: 11px; color: var(--c-accent); text-transform: uppercase;
  letter-spacing: 0.08em; font-weight: 600; font-family: var(--font-en);
  padding: 0 24px 24px;
}
.menu { display: flex; flex-direction: column; flex: 1; }
.menu a {
  display: flex; align-items: center; gap: 10px;
  color: #94a3b8; padding: 11px 24px; font-size: 14px;
  border-left: 3px solid transparent;
  transition: all .18s ease;
}
.menu a:hover { background: rgb(255 255 255 / 5%); color: #e2e8f0; }
.menu a.on {
  background: var(--c-sidebar-active);
  color: #fbbf24;
  border-left-color: var(--c-accent);
  font-weight: 600;
}
.m-icon { font-size: 17px; width: 22px; text-align: center; flex-shrink: 0; }
.m-label { white-space: nowrap; }

.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.top {
  height: 60px;
  background: var(--c-surface);
  border-bottom: 1px solid var(--c-border);
  display: flex; align-items: center; justify-content: flex-end; gap: 14px; padding: 0 28px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
  z-index: 10;
}
.userbox {
  display: flex; align-items: center; gap: 10px; cursor: pointer;
  padding: 4px 10px; border-radius: 8px; transition: all .2s ease;
}
.userbox:hover { background: #f1f5f9; }
.userbox:hover .crumb { color: var(--c-accent); }
.crumb { color: var(--c-text-2); font-size: 14px; font-weight: 500; transition: color .2s; }
.btn-logout { border-color: var(--c-border) !important; color: var(--c-text-2); }
.btn-logout:hover { color: var(--c-red); border-color: var(--c-red) !important; }
.content { padding: 28px; flex: 1; }

/* ===================== 游客布局 ===================== */
.guest { min-height: 100vh; display: flex; flex-direction: column; }
.guest-top {
  height: 60px; background: var(--c-surface);
  border-bottom: 1px solid var(--c-border);
  display: flex; align-items: center; gap: 32px; padding: 0 32px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
}
.guest-top .brand-text { color: #0f172a; }
.guest-nav { display: flex; gap: 24px; flex: 1; }
.guest-nav a {
  color: var(--c-text-2); font-size: 14px; font-weight: 500;
  padding: 4px 0; border-bottom: 2px solid transparent; transition: all .15s;
}
.guest-nav a:hover, .guest-nav a.router-link-active { color: var(--c-text); border-bottom-color: var(--c-accent); }
.guest-content { flex: 1; max-width: 1140px; width: 100%; margin: 0 auto; padding: 28px 24px; }
</style>