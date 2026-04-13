<template>
  <div class="profile-page">
    <div class="container">
      <h1 class="page-title">个人资料</h1>
      
      <el-row :gutter="30">
        <el-col :span="8">
          <div class="card">
            <div class="avatar-section text-center">
              <el-avatar :size="100" src="https://picsum.photos/200/200">{{ user?.firstName?.charAt(0) }}</el-avatar>
              <h3>{{ user?.firstName }} {{ user?.lastName }}</h3>
              <p class="role">{{ formatRole(user?.userRole) }}</p>
              <el-button type="primary" link>更换头像</el-button>
            </div>
          </div>
        </el-col>
        
        <el-col :span="16">
          <div class="card">
            <h2 class="section-title">基本信息</h2>
            <el-form :model="profileForm" label-width="100px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="名">
                    <el-input v-model="profileForm.firstName" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="姓">
                    <el-input v-model="profileForm.lastName" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email" disabled />
              </el-form-item>
              <el-form-item label="电话">
                <el-input v-model="profileForm.phone" />
              </el-form-item>
            </el-form>
            
            <div v-if="isJobSeeker" class="mt-20">
              <h2 class="section-title">求职资料</h2>
              <el-form :model="jobSeekerForm" label-width="100px">
                <el-form-item label="求职意向">
                  <el-input v-model="jobSeekerForm.title" placeholder="例如：前端开发工程师" />
                </el-form-item>
                <el-form-item label="工作年限">
                  <el-input v-model.number="jobSeekerForm.experienceYears" type="number" placeholder="年" />
                </el-form-item>
                <el-form-item label="期望地点">
                  <el-input v-model="jobSeekerForm.location" />
                </el-form-item>
                <el-form-item label="期望薪资">
                  <el-row :gutter="10">
                    <el-col :span="11">
                      <el-input v-model.number="jobSeekerForm.expectedSalaryMin" placeholder="最低" />
                    </el-col>
                    <el-col :span="2" class="flex-center">-</el-col>
                    <el-col :span="11">
                      <el-input v-model.number="jobSeekerForm.expectedSalaryMax" placeholder="最高" />
                    </el-col>
                  </el-row>
                </el-form-item>
                <el-form-item label="技能">
                  <el-input v-model="jobSeekerForm.skills" type="textarea" :rows="3" placeholder="例如：Vue, JavaScript, CSS" />
                </el-form-item>
                <el-form-item label="个人简介">
                  <el-input v-model="jobSeekerForm.summary" type="textarea" :rows="4" />
                </el-form-item>
                <el-form-item label="简历链接">
                  <el-input v-model="jobSeekerForm.resumeUrl" placeholder="上传或输入简历链接" />
                </el-form-item>
              </el-form>
            </div>
            
            <div class="text-center mt-20">
              <el-button type="primary" size="large" @click="saveProfile">保存修改</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import usersApi from '@/api/users'

const authStore = useAuthStore()

const user = ref(authStore.user)

const isJobSeeker = computed(() => user.value?.userRole === 'JOB_SEEKER')

const profileForm = ref({
  firstName: user.value?.firstName || '',
  lastName: user.value?.lastName || '',
  email: user.value?.email || '',
  phone: ''
})

const jobSeekerForm = ref({
  title: '',
  experienceYears: null,
  location: '',
  expectedSalaryMin: null,
  expectedSalaryMax: null,
  skills: '',
  summary: '',
  resumeUrl: ''
})

const formatRole = (role) => {
  const roles = { ADMIN: '管理员', EMPLOYER: '雇主', JOB_SEEKER: '求职者' }
  return roles[role] || role
}

const saveProfile = async () => {
  try {
    ElMessage.success('资料保存成功！')
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  }
}

onMounted(async () => {
  try {
    const response = await usersApi.getById(user.value.userId)
    profileForm.value.phone = response.data.phone || ''
  } catch (e) {}
})
</script>

<style scoped>
.profile-page {
  padding: 40px 0;
}

.avatar-section {
  padding: 20px 0;
}

.avatar-section h3 {
  margin: 15px 0 5px;
  font-size: 22px;
}

.role {
  color: #909399;
  margin-bottom: 10px;
}
</style>
