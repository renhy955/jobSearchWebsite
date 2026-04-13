<template>
  <div class="create-job">
    <div class="page-header">
      <h1 class="page-title">发布职位</h1>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="job-form"
    >
      <el-card class="form-card">
        <template #header>
          <span>基本信息</span>
        </template>
        
        <el-form-item label="职位名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入职位名称" />
        </el-form-item>

        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司名称" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="工作地点" prop="location">
              <el-input v-model="form.location" placeholder="如：北京市" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="行业领域" prop="industry">
              <el-select v-model="form.industry" placeholder="请选择行业" style="width: 100%">
                <el-option label="互联网" value="互联网" />
                <el-option label="金融" value="金融" />
                <el-option label="教育" value="教育" />
                <el-option label="医疗" value="医疗" />
                <el-option label="制造" value="制造" />
                <el-option label="房地产" value="房地产" />
                <el-option label="零售" value="零售" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="职位类型" prop="jobType">
              <el-select v-model="form.jobType" placeholder="请选择类型" style="width: 100%">
                <el-option label="全职" value="全职" />
                <el-option label="兼职" value="兼职" />
                <el-option label="实习" value="实习" />
                <el-option label="远程" value="远程" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>薪资与要求</span>
        </template>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="最低薪资" prop="salaryMin">
              <el-input v-model="form.salaryMin" placeholder="如：10K">
                <template #append>K</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="最高薪资" prop="salaryMax">
              <el-input v-model="form.salaryMax" placeholder="如：15K">
                <template #append>K</template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="工作经验" prop="experienceRequired">
              <el-select v-model="form.experienceRequired" placeholder="请选择经验要求" style="width: 100%">
                <el-option label="应届生" value="应届生" />
                <el-option label="1年以内" value="1年以内" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5-10年" value="5-10年" />
                <el-option label="10年以上" value="10年以上" />
                <el-option label="不限" value="不限" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="学历要求" prop="educationRequired">
              <el-select v-model="form.educationRequired" placeholder="请选择学历要求" style="width: 100%">
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
                <el-option label="不限" value="不限" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="招聘人数" prop="recruitNumber">
              <el-input-number v-model="form.recruitNumber" :min="1" :max="100" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="截止日期" prop="deadline">
              <el-date-picker
                v-model="form.deadline"
                type="date"
                placeholder="选择截止日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>职位详情</span>
        </template>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述职位的工作内容、职责等..."
          />
        </el-form-item>

        <el-form-item label="任职要求" prop="requirements">
          <el-input
            v-model="form.requirements"
            type="textarea"
            :rows="4"
            placeholder="请描述对应聘者的技能、经验等要求..."
          />
        </el-form-item>

        <el-form-item label="福利待遇" prop="benefits">
          <el-input
            v-model="form.benefits"
            type="textarea"
            :rows="4"
            placeholder="请描述公司提供的福利待遇，如五险一金、带薪年假等..."
          />
        </el-form-item>
      </el-card>

      <div class="form-actions">
        <el-button type="primary" size="large" @click="submitForm" :loading="submitting">
          发布职位
        </el-button>
        <el-button size="large" @click="$router.back()">取消</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createJob } from '@/api/jobs'
import { getEmployerProfile } from '@/api/companies'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  companyName: '',
  location: '',
  address: '',
  industry: '',
  jobType: '',
  salaryMin: '',
  salaryMax: '',
  experienceRequired: '',
  educationRequired: '',
  recruitNumber: 1,
  deadline: '',
  description: '',
  requirements: '',
  benefits: ''
})

const rules = {
  title: [
    { required: true, message: '请输入职位名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在2-100个字符之间', trigger: 'blur' }
  ],
  companyName: [
    { required: true, message: '请输入公司名称', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  industry: [
    { required: true, message: '请选择行业领域', trigger: 'change' }
  ],
  jobType: [
    { required: true, message: '请选择职位类型', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' }
  ]
}

const initCompanyInfo = async () => {
  try {
    const response = await getEmployerProfile()
    if (response.data) {
      form.companyName = response.data.companyName
      form.location = response.data.location
      form.address = response.data.address
      form.industry = response.data.industry
    }
  } catch (error) {
    console.error('获取企业信息失败:', error)
  }
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await createJob(form)
        ElMessage.success('职位发布成功')
        router.push('/employer/jobs')
      } catch (error) {
        console.error('发布失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  initCompanyInfo()
})
</script>

<style scoped>
.create-job {
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 140px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.form-card {
  margin-bottom: 20px;
}

.form-card :deep(.el-card__header) {
  font-weight: bold;
  color: #303133;
}

.job-form :deep(.el-input),
.job-form :deep(.el-select),
.job-form :deep(.el-textarea) {
  width: 100%;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
