<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const filters = reactive({ keyword: '', city: '', education: '' })
const educationOptions = ['不限', '大专', '本科', '硕士', '博士']
const cityOptions = ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京', '西安', '苏州']
const hotTags = ['Java开发', '前端', '产品经理', 'AI/算法', 'Python', '测试', '设计', '数据分析', '运维', '实习生', '全栈', 'C++']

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
    <!-- 热门分类 -->
    <div class="hot-bar">
      <span class="hot-label">热门：</span>
      <span v-for="t in hotTags" :key="t" class="hot-tag" :class="{ on: filters.keyword === t }" @click="filters.keyword === t ? (filters.keyword = '') : (filters.keyword = t); search()">{{ t }}</span>
    </div>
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

    <!-- 职位网格 -->
    <div v-loading="loading" class="job-grid">
      <el-row :gutter="16">
        <el-col v-for="p in list" :key="p.id" :xs="24" :sm="12" :md="8" class="col">
          <div class="job-card" @click="router.push(`/jobs/${p.id}`)">
            <!-- 公司区 -->
            <div class="jc-company">
              <el-avatar :size="40" shape="square" class="jc-avatar">{{ (p.companyName || '?').charAt(0) }}</el-avatar>
              <span class="jc-cname">{{ p.companyName || '未知公司' }}</span>
            </div>
            <!-- 职位名 -->
            <h3 class="jc-title">{{ p.title }}</h3>
            <!-- 薪资 -->
            <div class="jc-salary">{{ p.salary || '面议' }}</div>
            <!-- 标签 -->
            <div class="jc-tags">
              <span v-if="p.city" class="jc-tag">📍 {{ p.city }}</span>
              <span v-if="p.experience" class="jc-tag">⏱ {{ p.experience }}</span>
              <span v-if="p.education" class="jc-tag">🎓 {{ p.education }}</span>
            </div>
            <!-- 统计 -->
            <div class="jc-foot">
              <span>👁 {{ p.views ?? 0 }}</span>
              <span>📨 {{ p.applyCount ?? 0 }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!loading && list.length === 0" description="没有找到符合条件的职位" :image-size="100" />
    </div>

    <div class="pager">
      <el-pagination v-if="total > 0" layout="total, prev, pager, next"
        :total="total" :page-size="pageSize" :current-page="pageNum"
        @current-change="onPage" background />
    </div>
  </div>
</template>

<style scoped>
/* ===== 热门标签 ===== */
.hot-bar {
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap;
  margin-bottom: 16px;
}
.hot-label { color: var(--c-text-2); font-size: 13px; font-weight: 500; white-space: nowrap; }
.hot-tag {
  font-size: 13px; padding: 5px 14px; border-radius: 20px; cursor: pointer; font-weight: 500;
  background: var(--c-surface); border: 1px solid var(--c-border); color: var(--c-text-2);
  transition: all .18s ease;
}
.hot-tag:hover { border-color: var(--c-accent); color: var(--c-accent); }
.hot-tag.on { background: var(--c-accent); color: #fff; border-color: var(--c-accent); }

/* ===== 筛选栏 ===== */
.filter-bar {
  display: flex; gap: 10px; flex-wrap: wrap; align-items: center;
  background: var(--c-surface); padding: 16px 20px; border-radius: var(--radius);
  border: 1px solid var(--c-border); margin-bottom: 20px;
}
.kw { width: 260px; }
.city { width: 150px; }
.edu { width: 120px; }

/* ===== 网格 ===== */
.job-grid { min-height: 200px; }
.col { margin-bottom: 16px; }
.job-card {
  background: var(--c-surface); border: 1px solid var(--c-border);
  border-radius: var(--radius); padding: 20px; cursor: pointer;
  transition: all .22s ease; position: relative; height: 100%;
}
.job-card::before {
  content: ''; position: absolute; left: 0; top: 0; bottom: 0; width: 3px;
  border-radius: 3px 0 0 3px; background: transparent; transition: background .2s;
}
.job-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-lg); border-color: transparent;
}
.job-card:hover::before { background: var(--c-accent); }

.jc-company { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.jc-avatar { background: linear-gradient(135deg, #6366f1, #8b5cf6) !important; color: #fff; font-weight: 700; border-radius: 8px !important; }
.jc-cname { font-size: 13px; color: var(--c-text-2); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.jc-title { margin: 0 0 10px; font-size: 16px; font-weight: 700; color: var(--c-text); line-height: 1.4; }
.jc-salary {
  font-family: var(--font-en); font-size: 20px; font-weight: 800;
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text; margin-bottom: 10px;
}
.jc-tags { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 14px; }
.jc-tag {
  font-size: 12px; padding: 2px 8px; border-radius: 5px;
  background: #f1f5f9; color: var(--c-text-2); font-weight: 500;
}
.jc-foot { display: flex; gap: 20px; color: var(--c-text-3); font-size: 12px; }

.pager { display: flex; justify-content: center; margin-top: 24px; }
</style>