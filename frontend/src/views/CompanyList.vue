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
  try { list.value = (await request.get('/company/list')) || [] } finally { loading.value = false }
}
function reset() { filters.city = ''; filters.industry = ''; filters.keyword = '' }
async function open(c) {
  detail.value = null; dialog.value = true
  try { detail.value = await request.get(`/company/detail/${c.id}`) } catch { dialog.value = false }
}
onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <!-- 筛选 -->
    <div class="filter-bar">
      <el-input v-model="filters.keyword" placeholder="公司名称关键词" clearable size="large" class="kw" />
      <el-select v-model="filters.city" placeholder="城市" clearable filterable size="large" class="sel">
        <el-option v-for="c in cityOptions" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="filters.industry" placeholder="行业" clearable filterable size="large" class="sel">
        <el-option v-for="i in industryOptions" :key="i" :label="i" :value="i" />
      </el-select>
      <el-button size="large" @click="reset">重置</el-button>
    </div>

    <!-- 卡片网格 -->
    <el-row :gutter="20">
      <el-col v-for="c in filtered" :key="c.id" :xs="24" :sm="12" :md="8" class="col">
        <el-card shadow="hover" class="c-card" @click="open(c)">
          <div class="cc-head">
            <el-avatar :size="52" :src="c.logo || undefined" shape="square" class="cc-avatar">
              {{ (c.name || '?').charAt(0) }}
            </el-avatar>
            <div class="cc-names">
              <div class="cc-name">{{ c.name }}</div>
              <div class="cc-sub">{{ [c.city, c.industry, c.scale].filter(Boolean).join(' · ') || '暂无信息' }}</div>
            </div>
          </div>
          <p class="cc-desc">{{ c.description || '这家公司还没有简介' }}</p>
          <div class="cc-foot">
            <span class="cc-views">🔥 {{ c.views ?? 0 }} 热度</span>
            <span class="cc-more">查看详情 →</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && filtered.length === 0" description="没有符合条件的公司" :image-size="100" />

    <!-- 弹窗 -->
    <el-dialog v-model="dialog" :title="detail?.name || '公司详情'" width="540px">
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
.filter-bar {
  display: flex; gap: 10px; flex-wrap: wrap; align-items: center;
  background: var(--c-surface); padding: 16px 20px; border-radius: var(--radius);
  border: 1px solid var(--c-border); margin-bottom: 20px;
}
.kw { width: 220px; }
.sel { width: 150px; }

.col { margin-bottom: 20px; }
.c-card {
  cursor: pointer; transition: all .2s ease;
  border: 1px solid var(--c-border) !important;
}
.c-card:hover { transform: translateY(-3px); box-shadow: var(--shadow-lg) !important; }
.cc-head { display: flex; gap: 14px; align-items: center; }
.cc-avatar { border-radius: var(--radius-sm) !important; }
.cc-names { min-width: 0; }
.cc-name { font-size: 16px; font-weight: 700; color: var(--c-text); }
.cc-sub { color: var(--c-text-2); font-size: 12px; margin-top: 4px; }
.cc-desc {
  color: var(--c-text-2); font-size: 13px; line-height: 1.7; margin: 14px 0 12px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.cc-foot { display: flex; justify-content: space-between; align-items: center; }
.cc-views { color: var(--c-text-3); font-size: 12px; }
.cc-more { color: var(--c-blue); font-size: 12px; font-weight: 500; opacity: 0; transition: opacity .2s; }
.c-card:hover .cc-more { opacity: 1; }

.d-meta { color: var(--c-text-2); font-size: 13px; margin: 0 0 14px; }
.d-desc { line-height: 1.9; color: var(--c-text); white-space: pre-wrap; }
.d-views { color: var(--c-text-3); font-size: 12px; }
</style>