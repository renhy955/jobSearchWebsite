<template>
  <div class="edit-job">
    <div class="page-header">
      <h1 class="page-title">编辑职位</h1>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="job-form"
      v-loading="loading"
    >
      <el-card class="form-card">
        <template #header>
          <span>基本信息</span>
        </template>
        
        <el-form-item label="职位名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入职位名称" />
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

        <el-form-item label="职位状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio-button label="ACTIVE">招聘中</el-radio-button>
            <el-radio-button label="PAUSED">已暂停</el-radio-button>
            <el-radio-button label="CLOSED">已结束</el-radio-button>
          </el-radio-group>
        </el-form-item>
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
          保存修改
        </el-button>
        <el-button size="large" @click="$router.back()">取消</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getJobDetail, updateJob } from '@/api/jobs'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

const form = reactive({
  title: '',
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
  benefits: '',
  status: 'ACTIVE'
})

const rules = {
  title: [
    { required: true, message: '请输入职位名称', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' }
  ]
}

const fetchJobDetail = async () => {
  loading.value = true
  try {
    const response = await getJobDetail(route.params.id)
    const job = response.data
    Object.keys(form).forEach(key => {
      if (job[key] !== undefined) {
        form[key] = job[key]
      }
    })
  } catch (error) {
    ElMessage.error('获取职位信息失败')
    router.back()
  } finally {
    loading.value = false
  }
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await updateJob(route.params.id, form)
        ElMessage.success('保存成功')
        router.push('/employer/jobs')
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchJobDetail()
})
</script>

<style scoped>
.edit-job {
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
