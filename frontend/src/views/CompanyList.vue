<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import request from '../utils/request'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const detail = ref(null)
const filters = reactive({ city: '', industry: '', keyword: '' })

const cityOptions = computed(() => [...new Set(list.value.map((c) => c.city).filter(Boolean))])
const industryOptions = computed(() => [...new Set(list.value.map((c) => c.industry).filter(Boolean))])

const filtered = computed(() =>
  list.value.filter((c) => {
    if (filters.city && c.city !== filters.city) return false
    if (filters.industry && c.industry !== filters.industry) return false
    if (filters.keyword && !(c.name || '').includes(filters.keyword)) return false
    return true
  })
)

async function load() {
  loading.value = true
  try {
    list.value = (await request.get('/company/list')) || []
  } finally {
    loading.value = false
  }
}

function reset() {
  filters.city = ''
  filters.industry = ''
  filters.keyword = ''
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
    <el-card class="filter-card">
      <div class="filters">
        <el-input v-model="filters.keyword" placeholder="公司名称关键词" clearable class="kw" />
        <el-select v-model="filters.city" placeholder="城市" clearable filterable class="sel">
          <el-option v-for="c in cityOptions" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="filters.industry" placeholder="行业" clearable filterable class="sel">
          <el-option v-for="i in industryOptions" :key="i" :label="i" :value="i" />
        </el-select>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <el-row :gutter="16">
      <el-col v-for="c in filtered" :key="c.id" :xs="24" :sm="12" :md="8">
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

    <el-empty v-if="!loading && filtered.length === 0" description="没有符合条件的公司" />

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
.filter-card { margin-bottom: 16px; }
.filters { display: flex; gap: 10px; flex-wrap: wrap; align-items: center; }
.kw { width: 220px; }
.sel { width: 150px; }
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
