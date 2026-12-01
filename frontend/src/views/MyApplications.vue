<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const list = ref([])
const loading = ref(false)

const statusMap = {
  0: { label: '待处理', type: 'info' },
  1: { label: '已查看', type: 'warning' },
  2: { label: '邀约面试', type: 'success' },
  3: { label: '不合适', type: 'danger' }
}

async function load() {
  loading.value = true
  try {
    list.value = (await request.get('/application/my')) || []
  } finally {
    loading.value = false
  }
}

function fmt(t) {
  return t ? t.replace('T', ' ').slice(0, 16) : ''
}

onMounted(load)
</script>

<template>
  <el-card>
    <div class="head">
      <h3>我的投递</h3>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" empty-text="还没有投递记录">
      <el-table-column prop="positionTitle" label="职位" min-width="180">
        <template #default="{ row }">{{ row.positionTitle || '（职位已删除）' }}</template>
      </el-table-column>
      <el-table-column prop="companyName" label="公司" min-width="140">
        <template #default="{ row }">{{ row.companyName || '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
            {{ statusMap[row.status]?.label || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="投递时间" width="160">
        <template #default="{ row }">{{ fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="更新时间" width="160">
        <template #default="{ row }">{{ fmt(row.updateTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/jobs/${row.positionId}`)">查看职位</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 16px; }
.head h3 { margin: 0; font-size: 18px; font-weight: 700; }
</style>
