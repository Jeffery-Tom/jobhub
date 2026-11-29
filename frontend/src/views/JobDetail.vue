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

async function openCompany() {
  if (!pos.value?.companyId) return
  companyDialog.value = true
  companyDetail.value = null
  try {
    companyDetail.value = await request.get(`/company/detail/${pos.value.companyId}`)
  } catch {
    companyDialog.value = false
  }
}

async function load() {
  loading.value = true
  try {
    pos.value = await request.get(`/position/detail/${id}`)
  } finally {
    loading.value = false
  }
}

async function apply() {
  if (!auth.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (auth.role !== 'SEEKER') {
    ElMessage.warning('只有求职者可以投递简历')
    return
  }
  applying.value = true
  try {
    await request.post(`/application/${id}`)
    ElMessage.success('投递成功，可在「我的投递」查看进度')
  } catch {
    /* 拦截器已提示（如重复投递） */
  } finally {
    applying.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <el-button link type="primary" class="back" @click="router.back()">← 返回</el-button>

    <template v-if="pos">
      <el-card>
        <div class="head">
          <div>
            <h2 class="title">{{ pos.title }}</h2>
            <div class="meta">
              <span class="salary">{{ pos.salary || '面议' }}</span>
              <el-tag v-if="pos.city" size="small" type="info">{{ pos.city }}</el-tag>
              <el-tag v-if="pos.experience" size="small" type="info">{{ pos.experience }}</el-tag>
              <el-tag v-if="pos.education" size="small" type="info">{{ pos.education }}</el-tag>
            </div>
            <div class="company" @click="openCompany">{{ pos.companyName || '未知公司' }} →</div>
          </div>
          <div class="apply-box">
            <el-button type="primary" size="large" :loading="applying" @click="apply">
              {{ !auth.token ? '登录后投递' : auth.role === 'SEEKER' ? '投递简历' : '招聘者不可投递' }}
            </el-button>
            <div class="counts">浏览 {{ pos.views ?? 0 }} · 投递 {{ pos.applyCount ?? 0 }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="desc-card">
        <h4>职位描述</h4>
        <div class="desc">{{ pos.description || '暂无描述' }}</div>
      </el-card>
    </template>

    <el-empty v-else-if="!loading" description="职位不存在或已下架" />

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
.back { margin-bottom: 12px; }
.head { display: flex; justify-content: space-between; gap: 24px; align-items: flex-start; }
.title { margin: 0 0 12px; }
.meta { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
.salary { color: #f56c6c; font-weight: 600; font-size: 16px; }
.company { color: #409eff; font-size: 13px; margin-top: 12px; cursor: pointer; }
.apply-box { text-align: center; flex-shrink: 0; }
.counts { color: #909399; font-size: 12px; margin-top: 8px; }
.desc-card { margin-top: 16px; }
h4 { margin: 0 0 12px; }
.desc { white-space: pre-wrap; line-height: 1.8; color: #303133; }
.cd-meta { color: #909399; font-size: 13px; margin: 0 0 12px; }
.cd-desc { line-height: 1.8; color: #303133; white-space: pre-wrap; }
.cd-views { color: #909399; font-size: 12px; }
</style>
