<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { setAuth, homeForRole } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const mode = ref('login') // login | register

const form = reactive({
  username: '',
  password: '',
  role: 'SEEKER'
})

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  if (mode.value === 'register') {
    await request.post('/user/register', form) // 拦截器已统一处理错误
    ElMessage.success('注册成功，请登录')
    mode.value = 'login'
    return
  }
  const data = await request.post('/user/login', {
    username: form.username,
    password: form.password
  })
  setAuth(data)
  ElMessage.success(`欢迎，${data.username}`)
  router.push(route.query.redirect || homeForRole(data.role))
}
</script>

<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2>JobHub · 招聘平台</h2>
      <el-form label-width="0" @keyup.enter="submit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="账号" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" show-password />
        </el-form-item>
        <el-form-item v-if="mode === 'register'">
          <el-radio-group v-model="form.role">
            <el-radio value="SEEKER">求职者</el-radio>
            <el-radio value="HR">招聘者</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-button type="primary" class="full" @click="submit">
          {{ mode === 'login' ? '登录' : '注册' }}
        </el-button>
      </el-form>
      <div class="switch">
        <a @click="mode = mode === 'login' ? 'register' : 'login'">
          {{ mode === 'login' ? '没有账号？注册' : '已有账号？登录' }}
        </a>
      </div>
      <div class="back">
        <a @click="router.push('/jobs')">先去逛逛职位 →</a>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.login-wrap {
  display: flex;
  justify-content: center;
  padding-top: 12vh;
}
.login-card { width: 380px; }
h2 { text-align: center; margin: 8px 0 24px; font-size: 18px; }
.full { width: 100%; }
.switch { text-align: center; margin-top: 16px; }
.switch a { color: #409eff; cursor: pointer; font-size: 13px; }
.back { text-align: center; margin-top: 10px; }
.back a { color: #909399; cursor: pointer; font-size: 12px; }
</style>
