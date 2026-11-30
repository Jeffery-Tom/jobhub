<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { auth } from '../utils/auth'

const isSeeker = computed(() => auth.role === 'SEEKER')
const roleLabel = computed(() => (auth.role === 'HR' ? '招聘者' : '求职者'))
const loading = ref(false)
const saving = ref(false)
const avatarPreview = ref('')

const form = reactive({
  name: '',
  sex: '',
  age: 0,
  phone: '',
  email: '',
  avatar: '',
  education: '',
  school: '',
  experience: '',
  expectSalary: '',
  introduce: '',
  resumeFile: ''
})

async function load() {
  loading.value = true
  try {
    const d = await request.get('/user/me')
    Object.assign(form, {
      name: d.name || '',
      sex: d.sex || '',
      age: d.age || 0,
      phone: d.phone || '',
      email: d.email || '',
      avatar: d.avatar || '',
      education: d.education || '',
      school: d.school || '',
      experience: d.experience || '',
      expectSalary: d.expectSalary || '',
      introduce: d.introduce || '',
      resumeFile: d.resumeFile || ''
    })
    avatarPreview.value = d.avatar || ''
  } finally {
    loading.value = false
  }
}

async function uploadFile(option, field) {
  const fd = new FormData()
  fd.append('file', option.file)
  try {
    const url = await request.post('/upload', fd)
    form[field] = url
    if (field === 'avatar') avatarPreview.value = url
    option.onSuccess({ data: url })
    ElMessage.success('上传成功')
  } catch (e) {
    option.onError(e)
  }
}

async function save() {
  saving.value = true
  try {
    await request.put('/user/profile', form)
    ElMessage.success('保存成功')
    auth.avatar = form.avatar
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<template>
  <el-card v-loading="loading">
    <div class="head">
      <h3>个人资料</h3>
      <span class="who">账号：{{ auth.username }} · {{ roleLabel }}</span>
    </div>

    <el-form label-width="90px" class="form">
      <el-form-item label="头像">
        <div class="avatar-row">
          <img v-if="avatarPreview || form.avatar" :src="avatarPreview || form.avatar" class="avatar-img" />
          <el-avatar v-else :size="64">{{ (form.name || auth.username || '?').charAt(0) }}</el-avatar>
          <el-upload :show-file-list="false" accept="image/*" :http-request="(o) => uploadFile(o, 'avatar')">
            <el-button size="small">{{ (avatarPreview || form.avatar) ? '更换头像' : '上传头像' }}</el-button>
          </el-upload>
        </div>
      </el-form-item>

      <el-form-item label="姓名">
        <el-input v-model="form.name" placeholder="真实姓名" />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="form.sex">
          <el-radio value="男">男</el-radio>
          <el-radio value="女">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="年龄">
        <el-input-number v-model="form.age" :min="0" :max="100" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" placeholder="联系电话" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" placeholder="example@mail.com" />
      </el-form-item>

      <template v-if="isSeeker">
        <el-divider content-position="left">求职信息</el-divider>
        <el-form-item label="学历">
          <el-input v-model="form.education" placeholder="如：本科" />
        </el-form-item>
        <el-form-item label="学校">
          <el-input v-model="form.school" placeholder="毕业院校" />
        </el-form-item>
        <el-form-item label="工作经验">
          <el-input v-model="form.experience" placeholder="如：应届 / 1 年" />
        </el-form-item>
        <el-form-item label="期望薪资">
          <el-input v-model="form.expectSalary" placeholder="如：8-12K" />
        </el-form-item>
        <el-form-item label="自我介绍">
          <el-input v-model="form.introduce" type="textarea" :rows="4" placeholder="一句话介绍自己" />
        </el-form-item>
        <el-form-item label="简历附件">
          <div class="resume-row">
            <a v-if="form.resumeFile" :href="form.resumeFile" target="_blank" class="link">查看已上传简历</a>
            <el-upload :show-file-list="false" accept=".pdf,.doc,.docx" :http-request="(o) => uploadFile(o, 'resumeFile')">
              <el-button size="small">{{ form.resumeFile ? '重新上传' : '上传简历' }}</el-button>
            </el-upload>
          </div>
        </el-form-item>
      </template>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 16px; }
.head h3 { margin: 0; }
.who { color: #909399; font-size: 13px; }
.form { max-width: 560px; }
.avatar-row, .resume-row { display: flex; align-items: center; gap: 12px; }
.avatar-img {
  width: 64px; height: 64px; border-radius: 8px; object-fit: cover;
  border: 2px solid var(--c-border);
}
.link { color: #409eff; font-size: 13px; }
</style>
