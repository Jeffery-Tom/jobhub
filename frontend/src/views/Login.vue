<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { setAuth, homeForRole } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const mode = ref('login')

const form = reactive({ username: '', password: '', role: 'SEEKER' })
const captcha = ref({ captchaId: '', image: '' })
const captchaCode = ref('')

async function loadCaptcha() {
  try { captcha.value = await request.get('/captcha'); captchaCode.value = '' } catch {}
}
onMounted(loadCaptcha)

function switchMode() {
  mode.value = mode.value === 'login' ? 'register' : 'login'
  loadCaptcha()
}

async function submit() {
  if (!form.username || !form.password) { ElMessage.warning('请输入账号和密码'); return }
  if (!captchaCode.value) { ElMessage.warning('请输入验证码'); return }
  const payload = { ...form, captchaId: captcha.value.captchaId, captchaCode: captchaCode.value }

  if (mode.value === 'register') {
    try {
      await request.post('/user/register', payload)
      ElMessage.success('注册成功，请登录')
      mode.value = 'login'
    } catch {} finally { loadCaptcha() }
    return
  }
  try {
    const data = await request.post('/user/login', {
      username: form.username, password: form.password,
      captchaId: payload.captchaId, captchaCode: payload.captchaCode
    })
    setAuth(data)
    ElMessage.success(`欢迎回来，${data.username}`)
    router.push(route.query.redirect || homeForRole(data.role))
  } catch { loadCaptcha() }
}
</script>

<template>
  <div class="page">
    <div class="hero">
      <div class="hero-brand">
        <span class="hero-logo">JobHub</span>
        <span class="hero-dot"></span>
      </div>
      <p class="hero-sub">连接优秀人才与卓越企业</p>
    </div>

    <div class="card-wrap">
      <el-card class="card" shadow="always">
        <h2 class="title">{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
        <p class="sub">{{ mode === 'login' ? '登录你的账户，继续求职或招聘' : '一分钟注册，开启新的职业旅程' }}</p>

        <el-form label-width="0" @keyup.enter="submit">
          <el-form-item><el-input v-model="form.username" placeholder="账号" size="large" /></el-form-item>
          <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>

          <el-form-item v-if="mode === 'register'">
            <el-radio-group v-model="form.role" class="role-group">
              <el-radio-button value="SEEKER">我是求职者</el-radio-button>
              <el-radio-button value="HR">我是招聘者</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item>
            <div class="captcha-row">
              <el-input v-model="captchaCode" placeholder="验证码" maxlength="4" size="large" class="cap-input" />
              <img v-if="captcha.image" :src="captcha.image" class="cap-img" title="点击刷新" @click="loadCaptcha" />
            </div>
          </el-form-item>

          <el-button type="primary" size="large" class="btn-submit" @click="submit">
            {{ mode === 'login' ? '登录' : '注册' }}
          </el-button>
        </el-form>

        <div class="switch">
          <a @click="switchMode">{{ mode === 'login' ? '还没有账号？立即注册' : '已有账号？去登录' }}</a>
        </div>
        <div class="bypass">
          <a @click="router.push('/jobs')">先逛逛职位大厅 →</a>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 72px;
  padding: 40px 24px;
  background: linear-gradient(135deg, #fafaf8 0%, #f0f0eb 100%);
}
/* 左侧品牌区 */
.hero { text-align: right; }
.hero-brand { display: flex; align-items: baseline; justify-content: flex-end; gap: 10px; }
.hero-logo {
  font-family: var(--font-en); font-size: 48px; font-weight: 800;
  color: #0f172a; letter-spacing: -0.03em; line-height: 1;
}
.hero-dot {
  width: 10px; height: 10px; border-radius: 5px; background: var(--c-accent);
  display: inline-block; flex-shrink: 0;
}
.hero-sub { color: var(--c-text-2); font-size: 15px; margin: 16px 0 0; }

/* 右侧卡片 */
.card-wrap { flex-shrink: 0; }
.card { width: 420px; padding: 8px; }
.title { font-family: var(--font-en); font-size: 22px; font-weight: 700; margin: 0 0 6px; }
.sub { color: var(--c-text-2); font-size: 13px; margin: 0 0 24px; }

.role-group { width: 100%; }
.role-group :deep(.el-radio-button__inner) { width: 164px; text-align: center; }

.captcha-row { display: flex; gap: 12px; width: 100%; align-items: center; }
.cap-input { flex: 1; }
.cap-img {
  height: 40px; width: 120px; border-radius: var(--radius-sm); cursor: pointer;
  border: 1px solid var(--c-border); object-fit: cover; flex-shrink: 0;
}
.cap-img:active { transform: scale(0.96); }

.btn-submit { width: 100%; height: 44px; font-size: 16px !important; }

.switch { text-align: center; margin-top: 20px; }
.switch a { color: var(--c-accent); cursor: pointer; font-size: 13px; font-weight: 500; }
.bypass { text-align: center; margin-top: 8px; }
.bypass a { color: var(--c-text-3); cursor: pointer; font-size: 12px; }

@media (max-width: 800px) {
  .page { flex-direction: column; gap: 32px; }
  .hero { text-align: center; }
  .hero-brand { justify-content: center; }
  .card { width: 100%; max-width: 400px; }
}
</style>