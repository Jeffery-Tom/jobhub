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
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: filters.keyword || undefined,
        city: filters.city || undefined,
        education: filters.education === '不限' ? undefined : filters.education || undefined
      }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  pageNum.value = 1
  load()
}
function reset() {
  filters.keyword = ''
  filters.city = ''
  filters.education = ''
  pageNum.value = 1
  load()
}
function onPage(p) {
  pageNum.value = p
  load()
}

onMounted(load)
</script>

<template>
  <div>
    <el-card class="filter-card">
      <div class="filters">
        <el-input v-model="filters.keyword" placeholder="职位 / 公司关键词" clearable class="kw" @keyup.enter="search" />
        <el-select v-model="filters.city" placeholder="城市" clearable filterable allow-create class="city">
          <el-option v-for="c in cityOptions" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="filters.education" placeholder="学历" clearable class="edu">
          <el-option v-for="e in educationOptions" :key="e" :label="e" :value="e" />
        </el-select>
        <el-button type="primary" @click="search">搜索</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </el-card>

    <div v-loading="loading" class="job-list">
      <el-card
        v-for="p in list"
        :key="p.id"
        shadow="hover"
        class="job-card"
        @click="router.push(`/jobs/${p.id}`)"
      >
        <div class="job-head">
          <span class="title">{{ p.title }}</span>
          <span class="salary">{{ p.salary || '面议' }}</span>
        </div>
        <div class="company">{{ p.companyName || '未知公司' }}</div>
        <div class="tags">
          <el-tag v-if="p.city" size="small" type="info">{{ p.city }}</el-tag>
          <el-tag v-if="p.experience" size="small" type="info">{{ p.experience }}</el-tag>
          <el-tag v-if="p.education" size="small" type="info">{{ p.education }}</el-tag>
        </div>
        <div class="foot">
          <span>浏览 {{ p.views ?? 0 }}</span>
          <span>投递 {{ p.applyCount ?? 0 }}</span>
        </div>
      </el-card>

      <el-empty v-if="!loading && list.length === 0" description="没有找到符合条件的职位" />
    </div>

    <div class="pager">
      <el-pagination
        v-if="total > 0"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        @current-change="onPage"
      />
    </div>
  </div>
</template>

<style scoped>
.filter-card { margin-bottom: 16px; }
.filters { display: flex; gap: 10px; flex-wrap: wrap; align-items: center; }
.kw { width: 240px; }
.city { width: 160px; }
.edu { width: 120px; }

.job-list { min-height: 120px; }
.job-card { margin-bottom: 12px; cursor: pointer; transition: transform .12s; }
.job-card:hover { transform: translateY(-2px); }
.job-head { display: flex; justify-content: space-between; align-items: baseline; }
.title { font-size: 16px; font-weight: 600; color: #303133; }
.salary { color: #f56c6c; font-weight: 600; }
.company { color: #606266; font-size: 13px; margin: 6px 0 10px; }
.tags { display: flex; gap: 8px; }
.foot { display: flex; gap: 20px; color: #909399; font-size: 12px; margin-top: 12px; }
.pager { display: flex; justify-content: center; margin-top: 16px; }
</style>
