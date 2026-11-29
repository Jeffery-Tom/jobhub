<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const loading = ref(false)
const list = ref([])

const dialog = ref(false)
const resume = ref(null)
const resumeLoading = ref(false)

const statusMap = {
  0: { label: '待处理', type: 'info' },
  1: { label: '已查看', type: 'warning' },
  2: { label: '邀约面试', type: 'success' },
  3: { label: '不合适', type: 'danger' }
}

// 状态机：当前状态 → 可执行的下一步（与后端 ALLOWED 一致）
const actions = {
  0: [{ to: 1, label: '标记已查看', type: 'primary' }, { to: 3, label: '不合适', type: 'danger' }],
  1: [{ to: 2, label: '邀约面试', type: 'success' }, { to: 3, label: '不合适', type: 'danger' }],
  2: [],
  3: []
}

async function load() {
  loading.value = true
  try {
    list.value = (await request.get('/application/received')) || []
  } finally {
    loading.value = false
  }
}

async function openResume(row) {
  dialog.value = true
  resume.value = null
  resumeLoading.value = true
  try {
    resume.value = await request.get(`/user/resume/${row.userId}`)
  } catch {
    dialog.value = false
  } finally {
    resumeLoading.value = false
  }
}

async function changeStatus(row, to) {
  await request.put(`/application/status/${row.id}/${to}`)
  ElMessage.success('处理成功')
  await load()
}

function fmt(t) {
  return t ? t.replace('T', ' ').slice(0, 16) : ''
}

onMounted(load)
</script>

<template>
  <el-card>
    <div class="head">
      <h3>收到的投递</h3>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table :data="list" v-loading="loading" empty-text="还没有收到投递">
      <el-table-column label="求职者" min-width="120">
        <template #default="{ row }">{{ row.userName || ('求职者#' + row.userId) }}</template>
      </el-table-column>
      <el-table-column prop="positionTitle" label="投递职位" min-width="150">
        <template #default="{ row }">{{ row.positionTitle || '-' }}</template>
      </el-table-column>
      <el-table-column prop="companyName" label="公司" min-width="120">
        <template #default="{ row }">{{ row.companyName || '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type || 'info'" size="small">
            {{ statusMap[row.status]?.label || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="投递时间" width="150">
        <template #default="{ row }">{{ fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openResume(row)">查看简历</el-button>
          <el-button
            v-for="a in actions[row.status] || []"
            :key="a.to"
            link
            :type="a.type"
            @click="changeStatus(row, a.to)"
          >{{ a.label }}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" title="求职者简历" width="600px">
      <div v-if="resumeLoading" v-loading="true" class="loading-box"></div>
      <div v-else-if="resume" class="resume">
        <div class="r-head">
          <el-avatar :size="56" :src="resume.avatar || undefined">{{ (resume.name || '?').charAt(0) }}</el-avatar>
          <div>
            <div class="r-name">{{ resume.name || '未填写姓名' }}</div>
            <div class="r-sub">{{ [resume.sex, resume.age ? resume.age + '岁' : '', resume.education, resume.school].filter(Boolean).join(' · ') || '暂无资料' }}</div>
          </div>
        </div>
        <el-descriptions :column="1" border class="r-desc">
          <el-descriptions-item label="手机号">{{ resume.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ resume.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="工作经验">{{ resume.experience || '-' }}</el-descriptions-item>
          <el-descriptions-item label="期望薪资">{{ resume.expectSalary || '-' }}</el-descriptions-item>
          <el-descriptions-item label="自我介绍">{{ resume.introduce || '-' }}</el-descriptions-item>
          <el-descriptions-item label="简历附件">
            <a v-if="resume.resumeFile" :href="resume.resumeFile" target="_blank" class="link">查看附件</a>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.head h3 { margin: 0; }
.loading-box { height: 120px; }
.r-head { display: flex; align-items: center; gap: 14px; margin-bottom: 16px; }
.r-name { font-size: 16px; font-weight: 600; }
.r-sub { color: #909399; font-size: 13px; margin-top: 4px; }
.r-desc { margin-top: 8px; }
.link { color: #409eff; }
</style>
