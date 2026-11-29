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
  if (!auth.token) {
    avatar.value = ''
    return
  }
  try {
    const d = await request.get('/user/me')
    avatar.value = d.avatar || ''
  } catch {
    /* 拦截器已提示 */
  }
}
watch(() => auth.token, loadMe)
onMounted(loadMe)
const isLogin = computed(() => route.path === '/login')
// 已登录且不在登录页 → 展示侧边栏工作台
const showShell = computed(() => !isLogin.value && logged.value)

const seekerMenu = [
  { path: '/jobs', title: '职位大厅' },
  { path: '/companies', title: '公司广场' },
  { path: '/my/applications', title: '我的投递' },
  { path: '/resume/upload', title: '简历分析' },
  { path: '/stats', title: '数据看板' },
  { path: '/profile', title: '个人资料' }
]
const hrMenu = [
  { path: '/my/positions', title: '职位管理' },
  { path: '/my/received', title: '收到的投递' },
  { path: '/company', title: '我的公司' },
  { path: '/jobs', title: '职位大厅' },
  { path: '/stats', title: '数据看板' },
  { path: '/profile', title: '个人资料' }
]
const menu = computed(() => (role.value === 'HR' ? hrMenu : seekerMenu))

const activeMenu = computed(() => {
  // 子路径（如 /jobs/3、/resume/report/5）高亮到父菜单
  const hit = menu.value.find((m) => route.path === m.path || route.path.startsWith(m.path + '/'))
  return hit ? hit.path : route.path
})

function logout() {
  ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    .then(() => {
      clearAuth()
      router.push('/login')
    })
    .catch(() => {})
}
</script>

<template>
  <!-- 登录页：纯内容 -->
  <router-view v-if="isLogin" />

  <!-- 已登录：侧边栏工作台 -->
  <div v-else-if="showShell" class="shell">
    <aside class="side">
      <div class="brand">JobHub</div>
      <div class="role-tag">{{ role === 'HR' ? '招聘者' : '求职者' }}</div>
      <nav class="menu">
        <router-link
          v-for="m in menu"
          :key="m.path"
          :to="m.path"
          :class="{ on: activeMenu === m.path }"
        >{{ m.title }}</router-link>
      </nav>
    </aside>
    <div class="main">
      <header class="top">
        <div class="userbox">
          <el-avatar :size="32" :src="avatar || undefined">{{ (username || '?').charAt(0) }}</el-avatar>
          <span class="crumb">{{ username }}</span>
        </div>
        <el-button size="small" @click="logout">退出登录</el-button>
      </header>
      <section class="content">
        <router-view />
      </section>
    </div>
  </div>

  <!-- 游客：公开页顶部导航 -->
  <div v-else class="guest">
    <header class="guest-top">
      <span class="brand">JobHub</span>
      <nav class="guest-nav">
        <router-link to="/jobs">职位大厅</router-link>
        <router-link to="/companies">公司广场</router-link>
      </nav>
      <el-button type="primary" size="small" @click="router.push('/login')">登录 / 注册</el-button>
    </header>
    <section class="guest-content">
      <router-view />
    </section>
  </div>
</template>

<style>
* { box-sizing: border-box; }
body {
  margin: 0;
  background: #f5f7fa;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  color: #303133;
}
a { text-decoration: none; }

/* ===== 工作台布局 ===== */
.shell { display: flex; min-height: 100vh; }
.side {
  width: 200px;
  background: #1f2d3d;
  color: #cfd8e3;
  padding: 20px 0;
  flex-shrink: 0;
}
.brand { font-size: 20px; font-weight: 700; color: #fff; padding: 0 24px 4px; }
.role-tag { font-size: 12px; color: #8a99ab; padding: 0 24px 18px; }
.menu { display: flex; flex-direction: column; }
.menu a {
  color: #cfd8e3;
  padding: 12px 24px;
  font-size: 14px;
  border-left: 3px solid transparent;
  transition: all .15s;
}
.menu a:hover { background: #2a3b4d; color: #fff; }
.menu a.on { background: #2a3b4d; color: #409eff; border-left-color: #409eff; }

.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.top {
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  padding: 0 24px;
}
.userbox { display: flex; align-items: center; gap: 8px; }
.crumb { color: #606266; font-size: 14px; }
.content { padding: 24px; max-width: 1100px; width: 100%; margin: 0 auto; }

/* ===== 游客布局 ===== */
.guest { min-height: 100vh; }
.guest-top {
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  gap: 32px;
  padding: 0 32px;
}
.guest-top .brand { color: #1f2d3d; padding: 0; }
.guest-nav { display: flex; gap: 20px; flex: 1; }
.guest-nav a { color: #606266; font-size: 14px; }
.guest-nav a.router-link-active { color: #409eff; font-weight: 600; }
.guest-content { max-width: 1100px; margin: 0 auto; padding: 24px; }
</style>
