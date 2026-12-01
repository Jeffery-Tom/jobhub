<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()
const fileList = ref([])
const target = ref('')
const uploading = ref(false)

function onChange(_file, files) {
  fileList.value = files.slice(-1) // 只保留最后一份
}

async function submit() {
  const file = fileList.value[0]?.raw
  if (!file) {
    ElMessage.warning('请先选择 PDF 简历')
    return
  }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    fd.append('targetPosition', target.value)
    const { id } = await request.post('/api/resume/upload', fd)
    router.push(`/resume/report/${id}`)
  } catch {
    /* 拦截器已提示 */
  } finally {
    uploading.value = false
  }
}
</script>

<template>
  <el-card>
    <div class="head">
      <span class="emoji">📄</span>
      <h2>简历智能分析</h2>
      <p class="sub">基于 7 个 AI Agent 协作，从完整性、专业性、匹配度、排版四维度评分</p>
    </div>

    <el-upload
      v-model:file-list="fileList"
      drag
      :auto-upload="false"
      :limit="1"
      accept=".pdf"
      :on-change="onChange"
      :on-exceed="(_f, files) => (fileList = files.slice(-1))"
      class="uploader"
    >
      <el-icon class="icon"><UploadFilled /></el-icon>
      <div class="el-upload__text">拖拽 PDF 到此处，或 <em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip">仅支持文字型 PDF（扫描版无法解析），文件不超过 5MB</div>
      </template>
    </el-upload>

    <div class="target">
      <span>目标岗位：</span>
      <el-input
        v-model="target"
        placeholder="如：Java后端开发实习生（可不填，按通用岗位分析）"
        maxlength="200"
        clearable
      />
    </div>

    <el-button type="primary" size="large" class="start" :loading="uploading" @click="submit">
      开始分析
    </el-button>
    <p class="hint">分析耗时约 20-40 秒，页面会实时显示分析进度</p>
  </el-card>
</template>

<style scoped>
.head { text-align: center; margin-bottom: 8px; }
.emoji { font-size: 40px; }
h2 { margin: 8px 0 4px; }
.sub { color: #909399; font-size: 13px; margin: 0; }
.uploader { margin: 24px 0 8px; }
.icon { font-size: 48px; color: #c0c4cc; }
.target { display: flex; align-items: center; gap: 8px; margin: 16px 0 24px; }
.target span { white-space: nowrap; color: #606266; }
.start { width: 100%; }
.hint { text-align: center; color: #909399; font-size: 12px; }
</style>
