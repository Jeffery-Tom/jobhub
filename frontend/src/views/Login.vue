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
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let code = ''
  for (let i = 0; i < 4; i++) code += chars[Math.floor(Math.random() * chars.length)]
  captchaAnswer.value = code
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
    for (let i = 0; i < code.length; i++) {
      ctx.fillStyle = `rgb(${rand(30,120)},${rand(30,120)},${rand(30,120)})`
      const x = 12 + i * 26 + rand(-2, 2)
      const y = 28 + rand(-3, 3)
      const angle = (Math.random() - 0.5) * 0.3
      ctx.save(); ctx.translate(x, y); ctx.rotate(angle)
      ctx.fillText(code[i], 0, 0)
      ctx.restore()
    }
  })
}

// submit 里：if (captchaCode.value.toUpperCase() !== captchaAnswer.value.toUpperCase())

onMounted(generateCaptcha)

function switchMode() {
  mode.value = mode.value === 'login' ? 'register' : 'login'
  generateCaptcha()
}

async function submit() {
  if (!form.username || !form.password) { ElMessage.warning('请输入账号和密码'); return }
  if (captchaCode.value.toUpperCase() !== captchaAnswer.value.toUpperCase()) {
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
    <!-- 左屏：品牌展示 -->
    <div class="brand-panel">
      <div class="bg-glow bg-g1"></div>
      <div class="bg-glow bg-g2"></div>
      <div class="bg-glow bg-g3"></div>
      <div class="bp-content">
        <div class="bp-brand">
          <span class="bp-logo">JobHub</span>
          <span class="bp-dot"></span>
        </div>
        <p class="bp-tagline">连接每一个更好的机会</p>

        <div class="bp-features">
          <div class="bf-item">
            <span class="bf-icon">🤖</span>
            <div>
              <div class="bf-title">AI 智能简历分析</div>
              <div class="bf-desc">7 Agent 协作，四维度精准评分</div>
            </div>
          </div>
          <div class="bf-item">
            <span class="bf-icon">💼</span>
            <div>
              <div class="bf-title">海量优质职位</div>
              <div class="bf-desc">覆盖 10+ 行业，每日更新</div>
            </div>
          </div>
          <div class="bf-item">
            <span class="bf-icon">⚡</span>
            <div>
              <div class="bf-title">实时投递追踪</div>
              <div class="bf-desc">状态变更即时可见</div>
            </div>
          </div>
        </div>

        <div class="bp-stats">
          <div class="bs-item">
            <span class="bs-num">100+</span>
            <span class="bs-label">入驻企业</span>
          </div>
          <div class="bs-divider"></div>
          <div class="bs-item">
            <span class="bs-num">500+</span>
            <span class="bs-label">在线职位</span>
          </div>
          <div class="bs-divider"></div>
          <div class="bs-item">
            <span class="bs-num">2,000+</span>
            <span class="bs-label">求职者</span>
          </div>
        </div>

        <div class="bp-quote">「让每一次求职都更有方向」</div>
      </div>
    </div>

    <!-- 右屏：登录卡片 -->
    <div class="login-panel">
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
/* ===== 全屏分栏 ===== */
.page { display: flex; min-height: 100vh; }
/* ===== 左屏：品牌展示 ===== */
.brand-panel {
  flex: 0 0 55%; position: relative; overflow: hidden;
  background: linear-gradient(162deg, #0f172a 0%, #1e293b 35%, #1e1b4b 65%, #431407 100%);
  display: flex; align-items: center; justify-content: center;
}
.bg-glow { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.18; }
.bg-g1 { width: 500px; height: 500px; background: #f59e0b; top: -100px; right: -80px; }
.bg-g2 { width: 350px; height: 350px; background: #6366f1; bottom: -60px; left: -40px; }
.bg-g3 { width: 220px; height: 220px; background: #10b981; top: 50%; left: 60%; }
.bp-content { position: relative; z-index: 2; padding: 60px; max-width: 480px; }
.bp-brand { display: flex; align-items: baseline; gap: 14px; margin-bottom: 12px; }
.bp-logo { font-family: var(--font-en); font-size: 54px; font-weight: 800; color: #fff; letter-spacing: -0.04em; }
.bp-dot { width: 14px; height: 14px; border-radius: 7px; background: #f59e0b; box-shadow: 0 0 24px rgba(245,158,11,0.6); }
.bp-tagline { color: rgba(255,255,255,0.5); font-size: 16px; margin: 0 0 48px; }

.bp-features { display: flex; flex-direction: column; gap: 28px; margin-bottom: 48px; }
.bf-item { display: flex; gap: 16px; align-items: flex-start; }
.bf-icon { font-size: 28px; flex-shrink: 0; margin-top: 2px; }
.bf-title { color: #fff; font-size: 16px; font-weight: 600; margin-bottom: 4px; }
.bf-desc { color: rgba(255,255,255,0.4); font-size: 13px; }

.bp-stats { display: flex; align-items: center; gap: 20px; margin-bottom: 36px; }
.bs-item { text-align: center; }
.bs-num { display: block; font-family: var(--font-en); font-size: 28px; font-weight: 800; color: #fbbf24; }
.bs-label { font-size: 12px; color: rgba(255,255,255,0.35); margin-top: 4px; display: block; }
.bs-divider { width: 1px; height: 36px; background: rgba(255,255,255,0.12); }

.bp-quote { color: rgba(255,255,255,0.25); font-size: 13px; font-style: italic; }

/* ===== 右屏：登录区 ===== */
.login-panel {
  flex: 0 0 45%; display: flex; align-items: center; justify-content: center;
  background: var(--c-surface); padding: 40px;
}
.card { width: 400px; padding: 8px; }
.title { font-family: var(--font-en); font-size: 22px; font-weight: 700; margin: 0 0 6px; }
.sub { color: var(--c-text-2); font-size: 13px; margin: 0 0 24px; }

.role-group { width: 100%; }
.role-group :deep(.el-radio-button__inner) { width: 154px; text-align: center; }

.captcha-row { display: flex; gap: 10px; width: 100%; align-items: center; }
.cap-input { flex: 1; }
.cap-canvas { height: 40px; width: 120px; border-radius: var(--radius-sm); cursor: pointer; border: 1px solid var(--c-border); flex-shrink: 0; }
.cap-canvas:active { transform: scale(0.95); }

.btn-submit { width: 100%; height: 44px; font-size: 16px !important; }

.switch { text-align: center; margin-top: 20px; }
.switch a { color: var(--c-accent); cursor: pointer; font-size: 13px; font-weight: 500; }
.bypass { text-align: center; margin-top: 8px; }
.bypass a { color: var(--c-text-3); cursor: pointer; font-size: 12px; }

@media (max-width: 860px) {
  .page { flex-direction: column; }
  .brand-panel { flex: 0 0 auto; padding: 40px 24px; }
  .bp-content { padding: 0; max-width: 100%; text-align: center; }
  .bp-brand { justify-content: center; }
  .bp-stats { justify-content: center; }
  .bp-features { align-items: center; }
  .bf-item { flex-direction: column; align-items: center; text-align: center; }
  .login-panel { flex: 1; padding: 24px; }
  .card { width: 100%; max-width: 380px; }
}
</style>