<template>
  <div class="job-form-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>{{ isEdit ? '编辑职位' : '发布新职位' }}</h1>
      </div>
      
      <div class="card">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="120px"
          style="max-width: 800px"
        >
          <el-form-item label="职位名称" prop="title">
            <el-input v-model="form.title" placeholder="请输入职位名称" />
          </el-form-item>
          
          <el-form-item label="工作地点" prop="location">
            <el-input v-model="form.location" placeholder="请输入工作地点" />
          </el-form-item>
          
          <el-form-item label="工作类型" prop="jobType">
            <el-select v-model="form.jobType" placeholder="请选择" style="width: 100%">
              <el-option label="全职" value="全职" />
              <el-option label="兼职" value="兼职" />
              <el-option label="实习" value="实习" />
              <el-option label="远程" value="远程" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="经验要求">
            <el-select v-model="form.experienceLevel" placeholder="请选择" style="width: 100%">
              <el-option label="不限" value="不限" />
              <el-option label="应届生" value="应届生" />
              <el-option label="1-3年" value="1-3年" />
              <el-option label="3-5年" value="3-5年" />
              <el-option label="5-10年" value="5-10年" />
              <el-option label="10年以上" value="10年以上" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="薪资范围">
            <div style="display: flex; gap: 12px; align-items: center">
              <el-input-number v-model="form.minSalary" :min="0" placeholder="最低" />
              <span>-</span>
              <el-input-number v-model="form.maxSalary" :min="0" placeholder="最高" />
              <span>元/月</span>
            </div>
          </el-form-item>
          
          <el-form-item label="职位类别">
            <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="技能要求">
            <el-select
              v-model="form.skillIds"
              multiple
              filterable
              placeholder="请选择技能要求"
              style="width: 100%"
            >
              <el-option
                v-for="skill in skills"
                :key="skill.id"
                :label="skill.name"
                :value="skill.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="招聘人数">
            <el-input-number v-model="form.vacancies" :min="1" />
          </el-form-item>
          
          <el-form-item label="申请截止">
            <el-date-picker
              v-model="form.applicationDeadline"
              type="date"
              placeholder="选择日期"
            />
          </el-form-item>
          
          <el-form-item label="职位描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="6"
              placeholder="请详细描述职位内容..."
            />
          </el-form-item>
          
          <el-form-item label="任职要求">
            <el-input
              v-model="form.requirements"
              type="textarea"
              :rows="4"
              placeholder="请描述任职要求..."
            />
          </el-form-item>
          
          <el-form-item label="工作职责">
            <el-input
              v-model="form.responsibilities"
              type="textarea"
              :rows="4"
              placeholder="请描述工作职责..."
            />
          </el-form-item>
          
          <el-form-item label="其他设置">
            <el-checkbox v-model="form.isFeatured">设为推荐职位</el-checkbox>
            <el-checkbox v-model="form.isUrgent">设为急聘职位</el-checkbox>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="submitForm" :loading="loading">
              {{ isEdit ? '保存修改' : '发布职位' }}
            </el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { jobApi, commonApi, companyApi } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const formRef = ref()
const loading = ref(false)
const categories = ref([])
const skills = ref([])
const companyId = ref(null)

const form = reactive({
  title: '',
  location: '',
  jobType: '',
  experienceLevel: '',
  minSalary: null,
  maxSalary: null,
  categoryId: null,
  skillIds: [],
  vacancies: 1,
  applicationDeadline: null,
  description: '',
  requirements: '',
  responsibilities: '',
  isFeatured: false,
  isUrgent: false
})

const rules = {
  title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入工作地点', trigger: 'blur' }],
  jobType: [{ required: true, message: '请选择工作类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入职位描述', trigger: 'blur' }]
}

const loadOptions = async () => {
  try {
    const [catRes, skillRes, companyRes] = await Promise.all([
      commonApi.getAllCategories(),
      commonApi.getAllSkills(),
      companyApi.getMyCompany()
    ])
    
    categories.value = catRes.data || []
    skills.value = skillRes.data || []
    companyId.value = companyRes.data?.id
    
    if (!companyId.value && !isEdit.value) {
      ElMessage.warning('请先创建公司信息后再发布职位')
      router.push('/employer/company')
      return false
    }
    return true
  } catch (error) {
    console.error('Load options failed:', error)
    ElMessage.error('加载数据失败')
    return false
  }
}

const loadJob = async () => {
  if (!isEdit.value) return
  
  try {
    const res = await jobApi.getById(route.params.id)
    const job = res.data
    
    Object.assign(form, {
      title: job.title,
      location: job.location,
      jobType: job.jobType,
      experienceLevel: job.experienceLevel,
      minSalary: job.minSalary,
      maxSalary: job.maxSalary,
      categoryId: job.category?.id,
      skillIds: job.skills?.map(s => s.id) || [],
      vacancies: job.vacancies,
      applicationDeadline: job.applicationDeadline,
      description: job.description,
      requirements: job.requirements,
      responsibilities: job.responsibilities,
      isFeatured: job.isFeatured,
      isUrgent: job.isUrgent
    })
  } catch (error) {
    ElMessage.error('加载职位失败')
    router.back()
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  
  if (!companyId.value) {
    ElMessage.error('请先创建公司信息')
    router.push('/employer/company')
    return
  }
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      const data = {
        ...form,
        companyId: companyId.value,
        salaryRange: form.minSalary && form.maxSalary 
          ? `${form.minSalary}-${form.maxSalary}K` 
          : null
      }
      
      if (isEdit.value) {
        await jobApi.update(route.params.id, data)
        ElMessage.success('修改成功')
      } else {
        await jobApi.create(data)
        ElMessage.success('发布成功')
      }
      
      router.push('/employer/jobs')
    } catch (error) {
      console.error('Submit failed:', error)
    } finally {
      loading.value = false
    }
  })
}

onMounted(async () => {
  await loadOptions()
  if (isEdit.value) {
    await loadJob()
  }
})
</script>

<style lang="scss" scoped>
.job-form-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
}
</style>
