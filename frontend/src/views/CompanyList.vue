<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const detail = ref(null)

async function load() {
  loading.value = true
  try {
    list.value = (await request.get('/company/list')) || []
  } finally {
    loading.value = false
  }
}

async function open(c) {
  detail.value = null
  dialog.value = true
  try {
    detail.value = await request.get(`/company/detail/${c.id}`)
  } catch {
    dialog.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <el-row :gutter="16">
      <el-col v-for="c in list" :key="c.id" :xs="24" :sm="12" :md="8">
        <el-card shadow="hover" class="company-card" @click="open(c)">
          <div class="head">
            <el-avatar :size="44" :src="c.logo || undefined" shape="square">
              {{ (c.name || '?').charAt(0) }}
            </el-avatar>
            <div class="names">
              <div class="name">{{ c.name }}</div>
              <div class="sub">{{ [c.city, c.industry, c.scale].filter(Boolean).join(' · ') || '暂无信息' }}</div>
            </div>
          </div>
          <p class="desc">{{ c.description || '这家公司还没有简介' }}</p>
          <div class="views">热度 {{ c.views ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && list.length === 0" description="暂无公司" />

    <el-dialog v-model="dialog" :title="detail?.name || '公司详情'" width="560px">
      <div v-if="detail">
        <p class="d-meta">{{ [detail.city, detail.industry, detail.scale].filter(Boolean).join(' · ') || '暂无信息' }}</p>
        <p class="d-desc">{{ detail.description || '暂无简介' }}</p>
        <p class="d-views">浏览热度：{{ detail.views ?? 0 }}</p>
      </div>
      <el-skeleton v-else :rows="3" animated />
    </el-dialog>
  </div>
</template>

<style scoped>
.company-card { margin-bottom: 16px; cursor: pointer; }
.head { display: flex; gap: 12px; align-items: center; }
.names { min-width: 0; }
.name { font-weight: 600; font-size: 15px; color: #303133; }
.sub { color: #909399; font-size: 12px; margin-top: 4px; }
.desc {
  color: #606266; font-size: 13px; line-height: 1.7; margin: 12px 0 8px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.views { color: #909399; font-size: 12px; }
.d-meta { color: #909399; font-size: 13px; margin: 0 0 12px; }
.d-desc { line-height: 1.8; color: #303133; white-space: pre-wrap; }
.d-views { color: #909399; font-size: 12px; }
</style>
