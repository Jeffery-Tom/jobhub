<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { auth } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const pos = ref(null)
const loading = ref(true)
const applying = ref(false)
const companyDialog = ref(false)
const companyDetail = ref(null)

async function load() {
  loading.value = true
  try { pos.value = await request.get(`/position/detail/${id}`) } finally { loading.value = false }
}
async function openCompany() {
  if (!pos.value?.companyId) return
  companyDialog.value = true; companyDetail.value = null
  try { companyDetail.value = await request.get(`/company/detail/${pos.value.companyId}`) } catch { companyDialog.value = false }
}
async function apply() {
  if (!auth.token) { router.push({ path: '/login', query: { redirect: route.fullPath } }); return }
  if (auth.role !== 'SEEKER') { ElMessage.warning('只有求职者可以投递简历'); return }
  applying.value = true
  try { await request.post(`/application/${id}`); ElMessage.success('投递成功') } catch {} finally { applying.value = false }
}
onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <el-button link class="back" @click="router.back()"><span class="b-arrow">←</span> 返回</el-button>

    <template v-if="pos">
      <!-- 头部信息 -->
      <div class="head-card">
        <div class="hc-main">
          <h1 class="hc-title">{{ pos.title }}</h1>
          <div class="hc-meta">
            <span class="hc-salary">💰 {{ pos.salary || '面议' }}</span>
            <span v-if="pos.city" class="hc-tag">📍 {{ pos.city }}</span>
            <span v-if="pos.experience" class="hc-tag">⏱ {{ pos.experience }}</span>
            <span v-if="pos.education" class="hc-tag">🎓 {{ pos.education }}</span>
          </div>
          <div class="hc-company" @click="openCompany">🏢 {{ pos.companyName || '未知公司' }} <span class="hc-more">查看详情 →</span></div>
        </div>
        <div class="hc-action">
          <el-button type="primary" size="large" class="btn-apply" :loading="applying" @click="apply" :disabled="auth.token && auth.role === 'HR'">
            {{ !auth.token ? '登录后投递' : auth.role === 'SEEKER' ? '🚀 立即投递' : '招聘者不可投递' }}
          </el-button>
          <div class="hc-counts">👁 浏览 {{ pos.views ?? 0 }} &nbsp;·&nbsp; 📨 投递 {{ pos.applyCount ?? 0 }}</div>
        </div>
      </div>

      <!-- 职位描述 -->
      <el-card class="desc-card">
        <h4 class="section-title">职位描述</h4>
        <div class="desc">{{ pos.description || '暂无描述' }}</div>
      </el-card>
    </template>

    <el-empty v-else-if="!loading" description="职位不存在或已下架" :image-size="100" />

    <!-- 公司详情弹窗 -->
    <el-dialog v-model="companyDialog" :title="companyDetail?.name || '公司详情'" width="520px">
      <div v-if="companyDetail">
        <p class="cd-meta">{{ [companyDetail.city, companyDetail.industry, companyDetail.scale].filter(Boolean).join(' · ') || '暂无信息' }}</p>
        <p class="cd-desc">{{ companyDetail.description || '暂无简介' }}</p>
        <p class="cd-views">浏览热度：{{ companyDetail.views ?? 0 }}</p>
      </div>
      <el-skeleton v-else :rows="3" animated />
    </el-dialog>
  </div>
</template>

<style scoped>
.back { margin-bottom: 16px; font-size: 14px; }
.back:hover .b-arrow { transform: translateX(-3px); }
.b-arrow { display: inline-block; transition: transform .2s; }

.head-card {
  display: flex; justify-content: space-between; gap: 32px; align-items: flex-start;
  background: var(--c-surface); border: 1px solid var(--c-border);
  border-radius: var(--radius); padding: 28px 32px; margin-bottom: 20px;
  box-shadow: var(--shadow-sm);
}
.hc-main { flex: 1; min-width: 0; }
.hc-title { margin: 0 0 14px; font-size: 24px; font-weight: 700; }
.hc-meta { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; margin-bottom: 14px; }
.hc-salary {
  font-family: var(--font-en); font-size: 20px; font-weight: 700;
  background: linear-gradient(135deg, #f59e0b, #d97706);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.hc-tag {
  font-size: 13px; padding: 4px 12px; border-radius: 6px;
  background: #f1f5f9; color: var(--c-text-2); font-weight: 500;
}
.hc-company { color: var(--c-blue); font-size: 14px; cursor: pointer; font-weight: 500; }
.hc-more { font-size: 12px; color: var(--c-text-3); }

.hc-action { text-align: center; flex-shrink: 0; }
.btn-apply { font-size: 16px !important; padding: 14px 40px !important; height: auto !important; }
.hc-counts { margin-top: 12px; color: var(--c-text-3); font-size: 13px; }

.desc-card { padding: 4px; }
.section-title { margin: 0 0 14px; font-size: 16px; display: flex; align-items: center; gap: 8px; }
.section-title::before { content: ''; width: 4px; height: 18px; border-radius: 2px; background: var(--c-accent); display: inline-block; }
.desc { white-space: pre-wrap; line-height: 1.9; color: var(--c-text); }

.cd-meta { color: var(--c-text-2); font-size: 13px; margin: 0 0 12px; }
.cd-desc { line-height: 1.8; color: var(--c-text); white-space: pre-wrap; }
.cd-views { color: var(--c-text-3); font-size: 12px; }
</style>