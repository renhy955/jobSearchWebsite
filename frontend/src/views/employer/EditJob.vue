<template>
  <div class="edit-job-page">
    <div class="container">
      <h1 class="page-title">编辑职位</h1>
      
      <div class="card">
        <el-form :model="jobForm" label-width="120px" label-position="left">
          <el-form-item label="职位名称" required>
            <el-input v-model="jobForm.title" />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="工作地点" required>
                <el-select v-model="jobForm.location" style="width: 100%">
                  <el-option label="北京" value="北京" />
                  <el-option label="上海" value="上海" />
                  <el-option label="深圳" value="深圳" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="行业" required>
                <el-select v-model="jobForm.industry" style="width: 100%">
                  <el-option label="互联网" value="互联网" />
                  <el-option label="金融" value="金融" />
                  <el-option label="教育" value="教育" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="工作类型" required>
                <el-select v-model="jobForm.jobType" style="width: 100%">
                  <el-option label="全职" value="FULL_TIME" />
                  <el-option label="兼职" value="PART_TIME" />
                  <el-option label="远程" value="REMOTE" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="职位状态">
                <el-select v-model="jobForm.status" style="width: 100%">
                  <el-option label="已发布" value="ACTIVE" />
                  <el-option label="已关闭" value="CLOSED" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="薪资范围(k)">
            <el-input-number v-model="jobForm.salaryMin" :min="0" />
            <span style="margin: 0 10px">-</span>
            <el-input-number v-model="jobForm.salaryMax" :min="0" />
          </el-form-item>
          
          <el-form-item label="职位描述" required>
            <el-input v-model="jobForm.description" type="textarea" :rows="6" />
          </el-form-item>
          
          <el-form-item label="任职要求">
            <el-input v-model="jobForm.requirements" type="textarea" :rows="5" />
          </el-form-item>
          
          <el-form-item label="福利待遇">
            <el-input v-model="jobForm.benefits" type="textarea" :rows="4" />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" size="large" @click="saveJob">保存修改</el-button>
            <el-button size="large" @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import jobsApi from '@/api/jobs'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const jobForm = ref({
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

const loadJob = async () => {
  try {
    const response = await jobsApi.getById(route.params.id)
    Object.assign(jobForm.value, response.data)
  } catch (error) {
    jobForm.value = {
      title: '高级前端开发工程师',
      location: '北京',
      industry: '互联网',
      jobType: 'FULL_TIME',
      salaryMin: 25,
      salaryMax: 40,
      description: '负责公司Web产品的前端开发...',
      requirements: '3年以上前端开发经验...',
      benefits: '五险一金，弹性工作...',
      status: 'ACTIVE'
    }
  }
}

const saveJob = async () => {
  try {
    await jobsApi.update(route.params.id, jobForm.value)
    ElMessage.success('保存成功！')
    router.push('/employer/jobs')
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  }
}

onMounted(() => {
  loadJob()
})
</script>

<style scoped>
.edit-job-page {
  padding: 40px 0;
}
</style>
