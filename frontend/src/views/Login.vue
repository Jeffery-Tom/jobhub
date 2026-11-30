<script setup>
import { reactive, ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { setAuth, homeForRole } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const mode = ref('login')

const form = reactive({ username: '', password: '', role: 'SEEKER' })
const captchaAnswer = ref(0)
const captchaCode = ref('')
const canvasRef = ref(null)

function rand(min, max) { return Math.floor(Math.random() * (max - min)) + min }

function generateCaptcha() {
  const a = rand(1, 20), b = rand(1, 20)
  captchaAnswer.value = a + b
  captchaCode.value = ''
  nextTick(() => {
    const cvs = canvasRef.value
    if (!cvs) return
    const w = 120, h = 40
    cvs.width = w; cvs.height = h
    const ctx = cvs.getContext('2d')
    ctx.fillStyle = '#f1f5f9'; ctx.fillRect(0, 0, w, h)
    for (let i = 0; i < 5; i++) {
      ctx.strokeStyle = `rgba(${rand(120,200)},${rand(120,200)},${rand(120,200)},0.4)`
      ctx.beginPath(); ctx.moveTo(rand(0, w), rand(0, h)); ctx.lineTo(rand(0, w), rand(0, h)); ctx.stroke()
    }
    for (let i = 0; i < 30; i++) {
      ctx.fillStyle = `rgba(${rand(100,180)},${rand(100,180)},${rand(100,180)},0.3)`
      ctx.fillRect(rand(0, w), rand(0, h), 2, 2)
    }
    ctx.font = 'bold 20px "Inter","PingFang SC",sans-serif'
    ctx.fillStyle = '#1a1a2e'
    ctx.fillText(`${a} + ${b} = ?`, 8, 28)
  })
}

onMounted(generateCaptcha)

function switchMode() {
  mode.value = mode.value === 'login' ? 'register' : 'login'
  generateCaptcha()
}

async function submit() {
  if (!form.username || !form.password) { ElMessage.warning('请输入账号和密码'); return }
  if (Number(captchaCode.value) !== captchaAnswer.value) {
    ElMessage.warning('验证码错误'); generateCaptcha(); return
  }

  if (mode.value === 'register') {
    try {
      await request.post('/user/register', form)
      ElMessage.success('注册成功，请登录')
      mode.value = 'login'
    } catch {} finally { generateCaptcha() }
    return
  }

  try {
    const data = await request.post('/user/login', { username: form.username, password: form.password })
    setAuth(data)
    ElMessage.success(`欢迎回来，${data.username}`)
    router.push(route.query.redirect || homeForRole(data.role))
  } catch { generateCaptcha() }
}
</script>

<template>
  <div class="page">
    <!-- 背景图层 -->
    <div class="bg-layer">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
      <div class="bg-overlay">
        <div class="brand-hero">
          <span class="bh-logo">JobHub</span>
          <span class="bh-dot"></span>
        </div>
        <p class="bh-sub">连接每一个更好的机会</p>
      </div>
    </div>

    <!-- 登录卡片 -->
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
              <el-input v-model="captchaCode" placeholder="计算结果" maxlength="3" size="large" class="cap-input" />
              <canvas ref="canvasRef" class="cap-canvas" title="点击刷新" @click="generateCaptcha"></canvas>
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
/* ===== 全屏容器 ===== */
.page {
  position: relative; min-height: 100vh; display: flex; align-items: center; justify-content: center;
  overflow: hidden;
}
/* ===== 背景图层 ===== */
.bg-layer {
  position: absolute; inset: 0;
  background: linear-gradient(148deg, #0f172a 0%, #1e293b 40%, #312e81 70%, #7c2d12 100%);
}
.bg-shape {
  position: absolute; border-radius: 50%; opacity: 0.12;
}
.shape-1 { width: 600px; height: 600px; background: #f59e0b; top: -150px; right: -100px; }
.shape-2 { width: 300px; height: 300px; background: #3b82f6; bottom: -80px; left: 10%; }
.shape-3 { width: 200px; height: 200px; background: #10b981; top: 40%; left: -60px; }
/* 品牌字覆盖在背景上 */
.bg-overlay {
  position: absolute; top: 60px; left: 72px; z-index: 2;
}
.brand-hero { display: flex; align-items: baseline; gap: 12px; }
.bh-logo {
  font-family: var(--font-en); font-size: 56px; font-weight: 800;
  color: rgba(255,255,255,0.92); letter-spacing: -0.03em;
  text-shadow: 0 4px 20px rgba(0,0,0,0.3);
}
.bh-dot {
  width: 12px; height: 12px; border-radius: 6px; background: #f59e0b;
  display: inline-block; box-shadow: 0 0 20px rgba(245,158,11,0.5);
}
.bh-sub {
  color: rgba(255,255,255,0.45); font-size: 16px; margin: 12px 0 0;
  font-family: var(--font-en); letter-spacing: 0.04em;
}
/* ===== 卡片 ===== */
.card-wrap { position: relative; z-index: 3; margin-left: auto; margin-right: 80px; flex-shrink: 0; }
.card { width: 420px; padding: 8px; }
.title { font-family: var(--font-en); font-size: 22px; font-weight: 700; margin: 0 0 6px; }
.sub { color: var(--c-text-2); font-size: 13px; margin: 0 0 24px; }

.role-group { width: 100%; }
.role-group :deep(.el-radio-button__inner) { width: 164px; text-align: center; }

.captcha-row { display: flex; gap: 10px; width: 100%; align-items: center; }
.cap-input { flex: 1; }
.cap-canvas {
  height: 40px; width: 120px; border-radius: var(--radius-sm); cursor: pointer;
  border: 1px solid var(--c-border); flex-shrink: 0;
}
.cap-canvas:active { transform: scale(0.95); }

.btn-submit { width: 100%; height: 44px; font-size: 16px !important; }

.switch { text-align: center; margin-top: 20px; }
.switch a { color: var(--c-accent); cursor: pointer; font-size: 13px; font-weight: 500; }
.bypass { text-align: center; margin-top: 8px; }
.bypass a { color: var(--c-text-3); cursor: pointer; font-size: 12px; }

@media (max-width: 860px) {
  .page { flex-direction: column; padding: 24px; }
  .bg-overlay { position: static; text-align: center; margin: 40px 0 24px; }
  .bh-logo { font-size: 36px; }
  .card-wrap { margin: 0 auto; }
  .card { width: 100%; max-width: 400px; }
}
</style>