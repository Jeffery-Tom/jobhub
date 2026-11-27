<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const showNav = computed(() => route.path !== '/login' && !!localStorage.getItem('token'))
const username = localStorage.getItem('username') || ''

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  router.push('/login')
}
</script>

<template>
  <div class="app">
    <header v-if="showNav" class="nav">
      <span class="logo">JobHub · 简历智能分析</span>
      <nav>
        <router-link to="/resume/upload">上传分析</router-link>
        <router-link to="/resume/history">历史记录</router-link>
      </nav>
      <span class="user">
        {{ username }}
        <a @click="logout">退出</a>
      </span>
    </header>
    <main>
      <router-view />
    </main>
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
.nav {
  display: flex;
  align-items: center;
  gap: 32px;
  padding: 0 32px;
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.logo { font-weight: 600; font-size: 16px; }
.nav nav { display: flex; gap: 20px; flex: 1; }
.nav nav a { color: #606266; text-decoration: none; }
.nav nav a.router-link-active { color: #409eff; font-weight: 600; }
.user { color: #909399; font-size: 14px; }
.user a { color: #409eff; cursor: pointer; margin-left: 8px; }
main { max-width: 960px; margin: 0 auto; padding: 24px; }
</style>
