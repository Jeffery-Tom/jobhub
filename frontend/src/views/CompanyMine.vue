<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'
import { auth } from '../utils/auth'

const loading = ref(false)
const saving = ref(false)
const hasCompany = ref(false)

const form = reactive({
  id: null,
  name: '',
  logo: '',
  city: '',
  industry: '',
  scale: '',
  description: ''
})

async function load() {
  loading.value = true
  try {
    const list = (await request.get('/company/list')) || []
    const mine = list.find((c) => c.hrId === auth.userId)
    if (mine) {
      hasCompany.value = true
      Object.assign(form, {
        id: mine.id,
        name: mine.name || '',
        logo: mine.logo || '',
        city: mine.city || '',
        industry: mine.industry || '',
        scale: mine.scale || '',
        description: mine.description || ''
      })
    } else {
      hasCompany.value = false
      Object.assign(form, { id: null, name: '', logo: '', city: '', industry: '', scale: '', description: '' })
    }
  } finally {
    loading.value = false
  }
}

async function uploadLogo(option) {
  const fd = new FormData()
  fd.append('file', option.file)
  try {
    form.logo = await request.post('/upload', fd)
    ElMessage.success('Logo 上传成功')
  } catch {}
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写公司名称')
    return
  }
  saving.value = true
  try {
    if (hasCompany.value) {
      await request.put('/company', form)
    } else {
      await request.post('/company', form)
    }
    ElMessage.success('保存成功')
    await load()
  } finally {
    saving.value = false
  }
}

function remove() {
  ElMessageBox.confirm('删除公司后无法恢复，确定删除吗？', '警告', { type: 'warning' })
    .then(async () => {
      await request.delete(`/company/${form.id}`)
      ElMessage.success('已删除')
      await load()
    })
    .catch(() => {})
}

onMounted(load)
</script>

<template>
  <el-card v-loading="loading">
    <div class="head">
      <h3>{{ hasCompany ? '我的公司' : '创建公司' }}</h3>
      <el-tag v-if="hasCompany" type="success" size="small">已创建</el-tag>
    </div>

    <el-form label-width="90px" class="form">
      <el-form-item label="公司 Logo">
        <div class="logo-row">
          <el-avatar :size="56" shape="square" :src="form.logo || undefined">
            {{ (form.name || '?').charAt(0) }}
          </el-avatar>
          <el-upload :show-file-list="false" accept="image/*" :http-request="uploadLogo">
            <el-button size="small">上传 Logo</el-button>
          </el-upload>
        </div>
      </el-form-item>
      <el-form-item label="公司名称">
        <el-input v-model="form.name" placeholder="公司全称" maxlength="100" />
      </el-form-item>
      <el-form-item label="所在城市">
        <el-input v-model="form.city" placeholder="如：北京" />
      </el-form-item>
      <el-form-item label="所属行业">
        <el-input v-model="form.industry" placeholder="如：互联网" />
      </el-form-item>
      <el-form-item label="公司规模">
        <el-input v-model="form.scale" placeholder="如：100-499人" />
      </el-form-item>
      <el-form-item label="公司简介">
        <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1000" show-word-limit />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">{{ hasCompany ? '保存修改' : '创建公司' }}</el-button>
        <el-button v-if="hasCompany" type="danger" plain @click="remove">删除公司</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<style scoped>
.head { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; }
.head h3 { margin: 0; }
.form { max-width: 560px; }
.logo-row { display: flex; align-items: center; gap: 12px; }
</style>
