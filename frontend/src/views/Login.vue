<script setup>
import { reactive, ref, onMounted } from 'vue'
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

const captcha = ref({ captchaId: '', image: '' })
const captchaCode = ref('')

async function loadCaptcha() {
  try {
    captcha.value = await request.get('/captcha')
    captchaCode.value = ''
  } catch {
    /* 拦截器已提示 */
  }
}

onMounted(loadCaptcha)

function switchMode() {
  mode.value = mode.value === 'login' ? 'register' : 'login'
  loadCaptcha()
}

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  if (!captchaCode.value) {
    ElMessage.warning('请输入验证码')
    return
  }
  const payload = {
    ...form,
    captchaId: captcha.value.captchaId,
    captchaCode: captchaCode.value
  }

  if (mode.value === 'register') {
    try {
      await request.post('/user/register', payload)
      ElMessage.success('注册成功，请登录')
      mode.value = 'login'
    } catch {
      /* 拦截器已提示 */
    } finally {
      loadCaptcha() // 验证码一次性，无论成败都刷新
    }
    return
  }

  try {
    const data = await request.post('/user/login', {
      username: form.username,
      password: form.password,
      captchaId: payload.captchaId,
      captchaCode: payload.captchaCode
    })
    setAuth(data)
    ElMessage.success(`欢迎，${data.username}`)
    router.push(route.query.redirect || homeForRole(data.role))
  } catch {
    loadCaptcha()
  }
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
        <el-form-item>
          <div class="captcha-row">
            <el-input v-model="captchaCode" placeholder="验证码" maxlength="4" />
            <img
              v-if="captcha.image"
              :src="captcha.image"
              class="captcha-img"
              title="点击刷新"
              @click="loadCaptcha"
            />
          </div>
        </el-form-item>
        <el-button type="primary" class="full" @click="submit">
          {{ mode === 'login' ? '登录' : '注册' }}
        </el-button>
      </el-form>
      <div class="switch">
        <a @click="switchMode">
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
.captcha-row { display: flex; gap: 10px; width: 100%; align-items: center; }
.captcha-row .el-input { flex: 1; }
.captcha-img {
  height: 40px; width: 120px; border-radius: 4px; cursor: pointer;
  border: 1px solid #dcdfe6; object-fit: cover;
}
.switch { text-align: center; margin-top: 16px; }
.switch a { color: #409eff; cursor: pointer; font-size: 13px; }
.back { text-align: center; margin-top: 10px; }
.back a { color: #909399; cursor: pointer; font-size: 12px; }
</style>
