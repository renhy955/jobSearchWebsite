<template>
  <div class="create-job-page">
    <div class="container">
      <h1 class="page-title">发布新职位</h1>
      
      <div class="card">
        <el-form :model="jobForm" label-width="120px" label-position="left">
          <el-form-item label="职位名称" required>
            <el-input v-model="jobForm.title" placeholder="例如：高级前端开发工程师" />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="工作地点" required>
                <el-select v-model="jobForm.location" placeholder="选择城市" style="width: 100%">
                  <el-option label="北京" value="北京" />
                  <el-option label="上海" value="上海" />
                  <el-option label="深圳" value="深圳" />
                  <el-option label="杭州" value="杭州" />
                  <el-option label="广州" value="广州" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="行业" required>
                <el-select v-model="jobForm.industry" placeholder="选择行业" style="width: 100%">
                  <el-option label="互联网" value="互联网" />
                  <el-option label="金融" value="金融" />
                  <el-option label="教育" value="教育" />
                  <el-option label="医疗" value="医疗" />
                  <el-option label="制造业" value="制造业" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="工作类型" required>
                <el-select v-model="jobForm.jobType" placeholder="选择类型" style="width: 100%">
                  <el-option label="全职" value="FULL_TIME" />
                  <el-option label="兼职" value="PART_TIME" />
                  <el-option label="合同" value="CONTRACT" />
                  <el-option label="实习" value="INTERNSHIP" />
                  <el-option label="远程" value="REMOTE" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="经验要求">
                <el-select v-model="jobForm.experienceLevel" placeholder="选择经验" style="width: 100%">
                  <el-option label="不限" value="不限" />
                  <el-option label="1-3年" value="1-3年" />
                  <el-option label="3-5年" value="3-5年" />
                  <el-option label="5-10年" value="5-10年" />
                  <el-option label="10年以上" value="10年以上" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="薪资范围(k)">
                <el-input-number v-model="jobForm.salaryMin" :min="0" placeholder="最低" />
                <span style="margin: 0 10px">-</span>
                <el-input-number v-model="jobForm.salaryMax" :min="0" placeholder="最高" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="职位描述" required>
            <el-input v-model="jobForm.description" type="textarea" :rows="6" placeholder="请详细描述职位职责..." />
          </el-form-item>
          
          <el-form-item label="任职要求">
            <el-input v-model="jobForm.requirements" type="textarea" :rows="5" placeholder="请列出任职要求..." />
          </el-form-item>
          
          <el-form-item label="福利待遇">
            <el-input v-model="jobForm.benefits" type="textarea" :rows="4" placeholder="请描述提供的福利待遇..." />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" size="large" @click="submitJob">发布职位</el-button>
            <el-button size="large" @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import jobsApi from '@/api/jobs'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const jobForm = ref({
  companyId: authStore.user?.userId || 1,
  title: '',
  location: '',
  industry: '',
  jobType: '',
  experienceLevel: '',
  salaryMin: null,
  salaryMax: null,
  description: '',
  requirements: '',
  benefits: '',
  status: 'ACTIVE'
})

const submitJob = async () => {
  if (!jobForm.value.title || !jobForm.value.location || !jobForm.value.jobType || !jobForm.value.description) {
    ElMessage.warning('请填写所有必填项')
    return
  }
  try {
    jobForm.value.companyId = authStore.user?.userId || 1
    await jobsApi.create(jobForm.value)
    ElMessage.success('职位发布成功！')
    router.push('/employer/jobs')
  } catch (error) {
    console.error('发布职位错误:', error)
    ElMessage.error(error.response?.data?.message || '发布失败，请重试')
  }
}
</script>

<style scoped>
.create-job-page {
  padding: 40px 0;
}
</style>
