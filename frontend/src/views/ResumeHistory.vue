<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const list = ref([])
const loading = ref(false)

const statusMap = {
  UPLOADED: { label: '待分析', type: 'info' },
  ANALYZING: { label: '分析中', type: 'warning' },
  DONE: { label: '已完成', type: 'success' },
  FAILED: { label: '失败', type: 'danger' }
}

onMounted(async () => {
  loading.value = true
  try {
    list.value = await request.get('/api/resume/reports')
  } finally {
    loading.value = false
  }
})

function fmt(t) {
  return t ? t.replace('T', ' ').slice(0, 16) : ''
}
</script>

<template>
  <el-card>
    <div class="head">
      <h3>历史分析记录</h3>
      <el-button type="primary" @click="router.push('/resume/upload')">上传新简历</el-button>
    </div>

    <el-table :data="list" v-loading="loading" empty-text="暂无分析记录">
      <el-table-column prop="targetPosition" label="目标岗位" min-width="160">
        <template #default="{ row }">{{ row.targetPosition || '（未填写）' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
            {{ statusMap[row.status]?.label || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="scoreTotal" label="综合评分" width="100">
        <template #default="{ row }">
          <b v-if="row.scoreTotal != null" class="score">{{ row.scoreTotal }}</b>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="完整/专业/匹配/排版" width="180">
        <template #default="{ row }">
          <span v-if="row.scoreCompleteness != null" class="scores">
            {{ row.scoreCompleteness }} / {{ row.scoreProfessional }} /
            {{ row.scoreMatch }} / {{ row.scoreLayout }}
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="上传时间" width="150">
        <template #default="{ row }">{{ fmt(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/resume/report/${row.id}`)">
            {{ row.status === 'DONE' ? '查看报告' : '进入' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.head h3 { margin: 0; }
.score { color: #409eff; font-size: 16px; }
.scores { color: #606266; font-size: 13px; }
</style>
