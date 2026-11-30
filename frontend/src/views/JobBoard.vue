<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const filters = reactive({ keyword: '', city: '', education: '' })
const educationOptions = ['不限', '大专', '本科', '硕士', '博士']
const cityOptions = ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京', '西安', '苏州']

async function load() {
  loading.value = true
  try {
    const data = await request.get('/position/list', {
      params: {
        pageNum: pageNum.value, pageSize: pageSize.value,
        keyword: filters.keyword || undefined,
        city: filters.city || undefined,
        education: filters.education === '不限' ? undefined : filters.education || undefined
      }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally { loading.value = false }
}

function search() { pageNum.value = 1; load() }
function reset() { filters.keyword = ''; filters.city = ''; filters.education = ''; pageNum.value = 1; load() }
function onPage(p) { pageNum.value = p; load() }
onMounted(load)
</script>

<template>
  <div>
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-input v-model="filters.keyword" placeholder="职位 / 公司关键词" clearable class="kw" @keyup.enter="search" size="large" />
      <el-select v-model="filters.city" placeholder="城市" clearable filterable allow-create size="large" class="city">
        <el-option v-for="c in cityOptions" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="filters.education" placeholder="学历" clearable size="large" class="edu">
        <el-option v-for="e in educationOptions" :key="e" :label="e" :value="e" />
      </el-select>
      <el-button type="primary" size="large" @click="search">🔍 搜索</el-button>
      <el-button size="large" @click="reset">重置</el-button>
    </div>

    <!-- 职位列表 -->
    <div v-loading="loading" class="list">
      <article
        v-for="p in list" :key="p.id"
        class="job-item"
        @click="router.push(`/jobs/${p.id}`)"
      >
        <div class="ji-left">
          <div class="ji-top">
            <h3 class="ji-title">{{ p.title }}</h3>
            <span class="ji-salary">{{ p.salary || '面议' }}</span>
          </div>
          <div class="ji-company">🏢 {{ p.companyName || '未知公司' }}</div>
          <div class="ji-tags">
            <span v-if="p.city" class="ji-tag">{{ p.city }}</span>
            <span v-if="p.experience" class="ji-tag">{{ p.experience }}</span>
            <span v-if="p.education" class="ji-tag">{{ p.education }}</span>
          </div>
        </div>
        <div class="ji-right">
          <div class="ji-stat">
            <span class="ji-stat-num">{{ p.views ?? 0 }}</span>
            <span class="ji-stat-label">浏览</span>
          </div>
          <div class="ji-stat">
            <span class="ji-stat-num">{{ p.applyCount ?? 0 }}</span>
            <span class="ji-stat-label">投递</span>
          </div>
        </div>
      </article>
      <el-empty v-if="!loading && list.length === 0" description="没有找到符合条件的职位" :image-size="100" />
    </div>

    <div class="pager">
      <el-pagination
        v-if="total > 0"
        layout="total, prev, pager, next"
        :total="total" :page-size="pageSize" :current-page="pageNum"
        @current-change="onPage" background
      />
    </div>
  </div>
</template>

<style scoped>
/* ===== 筛选栏 ===== */
.filter-bar {
  display: flex; gap: 10px; flex-wrap: wrap; align-items: center;
  background: var(--c-surface); padding: 16px 20px; border-radius: var(--radius);
  border: 1px solid var(--c-border); margin-bottom: 20px;
}
.kw { width: 260px; }
.city { width: 150px; }
.edu { width: 120px; }

/* ===== 职位卡片 ===== */
.list { min-height: 160px; }
.job-item {
  display: flex; align-items: center; justify-content: space-between; gap: 24px;
  background: var(--c-surface); border: 1px solid var(--c-border);
  border-radius: var(--radius); padding: 20px 24px; margin-bottom: 12px;
  cursor: pointer; transition: all .2s ease;
  position: relative;
}
.job-item::before {
  content: ''; position: absolute; left: 0; top: 0; bottom: 0; width: 3px;
  border-radius: 3px 0 0 3px; background: transparent; transition: background .2s;
}
.job-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}
.job-item:hover::before { background: var(--c-accent); }

.ji-left { flex: 1; min-width: 0; }
.ji-top { display: flex; align-items: baseline; gap: 14px; margin-bottom: 8px; }
.ji-title { margin: 0; font-size: 17px; font-weight: 700; color: var(--c-text); }
.ji-salary {
  font-family: var(--font-en); font-size: 18px; font-weight: 700;
  background: linear-gradient(135deg, #f59e0b, #d97706);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text; white-space: nowrap;
}
.ji-company { color: var(--c-text-2); font-size: 13px; margin-bottom: 10px; }
.ji-tags { display: flex; gap: 8px; flex-wrap: wrap; }
.ji-tag {
  font-size: 12px; padding: 3px 10px; border-radius: 6px;
  background: #f1f5f9; color: var(--c-text-2); font-weight: 500;
}

.ji-right { display: flex; gap: 24px; flex-shrink: 0; }
.ji-stat { text-align: center; }
.ji-stat-num { display: block; font-family: var(--font-en); font-size: 22px; font-weight: 700; color: var(--c-text); }
.ji-stat-label { font-size: 11px; color: var(--c-text-3); }

.pager { display: flex; justify-content: center; margin-top: 20px; }
</style>