<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'
import { auth } from '../utils/auth'

const loading = ref(false)
const list = ref([])
const company = ref(null)

const dialog = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive({
  id: null,
  title: '',
  salary: '',
  city: '',
  experience: '',
  education: '',
  description: ''
})

async function load() {
  loading.value = true
  try {
    const companies = (await request.get('/company/list')) || []
    company.value = companies.find((c) => c.hrId === auth.userId) || null
    list.value = (await request.get('/position/my')) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  if (!company.value) {
    ElMessage.warning('请先在「我的公司」创建公司，才能发布职位')
    return
  }
  editing.value = false
  Object.assign(form, { id: null, title: '', salary: '', city: '', experience: '', education: '', description: '' })
  dialog.value = true
}

function openEdit(row) {
  editing.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title || '',
    salary: row.salary || '',
    city: row.city || '',
    experience: row.experience || '',
    education: row.education || '',
    description: row.description || ''
  })
  dialog.value = true
}

async function submit() {
  if (!form.title.trim()) {
    ElMessage.warning('请填写职位名称')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await request.put('/position', form)
    } else {
      await request.post('/position', { ...form, companyId: company.value.id })
    }
    ElMessage.success(editing.value ? '修改成功' : '发布成功')
    dialog.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function toggle(row) {
  const next = row.status === 1 ? 0 : 1
  await request.put(`/position/status/${row.id}/${next}`)
  ElMessage.success(next === 1 ? '已上架' : '已下架')
  await load()
}

function remove(row) {
  ElMessageBox.confirm(`确定删除职位「${row.title}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await request.delete(`/position/${row.id}`)
      ElMessage.success('已删除')
      await load()
    })
    .catch(() => {})
}

function fmt(t) {
  return t ? t.replace('T', ' ').slice(0, 16) : ''
}

onMounted(load)
</script>

<template>
  <el-card>
    <div class="head">
      <div>
        <h3>职位管理</h3>
        <span v-if="company" class="sub">所属公司：{{ company.name }}</span>
        <span v-else class="sub warn">尚未创建公司</span>
      </div>
      <el-button type="primary" @click="openCreate">发布职位</el-button>
    </div>

    <el-table :data="list" v-loading="loading" empty-text="还没有发布职位">
      <el-table-column prop="title" label="职位" min-width="150" />
      <el-table-column prop="salary" label="薪资" width="110" />
      <el-table-column prop="city" label="城市" width="90" />
      <el-table-column prop="experience" label="经验" width="100" />
      <el-table-column prop="education" label="学历" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="views" label="浏览" width="70" />
      <el-table-column prop="applyCount" label="投递" width="70" />
      <el-table-column label="发布时间" width="150">
        <template #default="{ row }">{{ fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggle(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="editing ? '编辑职位' : '发布职位'" width="560px">
      <el-form label-width="80px">
        <el-form-item label="职位名称"><el-input v-model="form.title" maxlength="100" /></el-form-item>
        <el-form-item label="薪资"><el-input v-model="form.salary" placeholder="如：15-25K / 200-300元/天" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="经验要求"><el-input v-model="form.experience" placeholder="如：在校/应届、1-3年" /></el-form-item>
        <el-form-item label="学历要求">
          <el-select v-model="form.education" placeholder="选择学历" clearable class="full">
            <el-option v-for="e in ['不限','大专','本科','硕士','博士']" :key="e" :label="e" :value="e" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位描述">
          <el-input v-model="form.description" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.head h3 { margin: 0 0 4px; }
.sub { color: #909399; font-size: 13px; }
.sub.warn { color: #e6a23c; }
.full { width: 100%; }
</style>
