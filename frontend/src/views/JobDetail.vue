<template>
  <div class="job-detail">
    <div class="container">
      <el-button v-if="false" link @click="$router.back()" class="back-btn">
        <el-icon><arrow-left /></el-icon> 返回职位列表
      </el-button>

      <div class="job-header card">
        <h1>{{ job.title }}</h1>
        <div class="job-meta">
          <span class="salary">{{ job.salaryMin }}k - {{ job.salaryMax }}k</span>
          <el-tag type="info">{{ job.industry }}</el-tag>
          <el-tag>{{ job.location }}</el-tag>
          <el-tag type="success">{{ formatJobType(job.jobType) }}</el-tag>
        </div>
        <div class="action-buttons">
          <template v-if="authStore.isAuthenticated && authStore.user.userRole === 'JOB_SEEKER'">
            <el-button v-if="!hasApplied" type="primary" size="large" @click="applyForJob">
              立即申请
            </el-button>
            <el-button v-else type="success" size="large" disabled>已申请</el-button>
          </template>
          <template v-else-if="!authStore.isAuthenticated">
            <el-button type="primary" size="large" @click="$router.push('/login')">
              登录后申请
            </el-button>
          </template>
          <el-button size="large">收藏职位</el-button>
        </div>
      </div>

      <el-row :gutter="30">
        <el-col :span="17">
          <div class="job-section card">
            <h2 class="section-title">职位描述</h2>
            <div class="content" v-html="formatContent(job.description)"></div>
          </div>
          
          <div class="job-section card" v-if="job.requirements">
            <h2 class="section-title">任职要求</h2>
            <div class="content" v-html="formatContent(job.requirements)"></div>
          </div>

          <div class="job-section card" v-if="job.benefits">
            <h2 class="section-title">福利待遇</h2>
            <div class="content" v-html="formatContent(job.benefits)"></div>
          </div>
        </el-col>

        <el-col :span="7">
          <div class="card">
            <h3 class="section-title">职位信息</h3>
            <div class="info-item">
              <span class="label">发布日期</span>
              <span>{{ formatDate(job.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="label">工作地点</span>
              <span>{{ job.location }}</span>
            </div>
            <div class="info-item">
              <span class="label">经验要求</span>
              <span>{{ job.experienceLevel || '不限' }}</span>
            </div>
            <div class="info-item">
              <span class="label">工作类型</span>
              <span>{{ formatJobType(job.jobType) }}</span>
            </div>
            <div class="info-item">
              <span class="label">浏览次数</span>
              <span>{{ job.viewsCount || 0 }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog v-model="applyDialogVisible" title="申请职位" width="500px">
      <el-form :model="applicationForm" label-width="100px">
        <el-form-item label="求职信">
          <el-input
            v-model="applicationForm.coverLetter"
            type="textarea"
            :rows="6"
            placeholder="请介绍一下您自己，以及为什么适合这个职位..."
          />
        </el-form-item>
        <el-form-item label="简历链接">
          <el-input v-model="applicationForm.resumeUrl" placeholder="请输入您的简历链接或上传简历" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApplication">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ArrowLeft } from '@element-plus/icons-vue'
import jobsApi from '@/api/jobs'
import applicationsApi from '@/api/applications'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const job = ref({
  title: '高级前端开发工程师',
  salaryMin: 25,
  salaryMax: 40,
  industry: '互联网',
  location: '北京',
  jobType: 'FULL_TIME',
  experienceLevel: '3-5年',
  viewsCount: 156,
  createdAt: '2024-01-15',
  description: '1. 负责公司Web产品的前端开发工作；\n2. 与产品、设计、后端团队紧密合作，保证产品质量和开发进度；\n3. 优化前端架构，提升开发效率和用户体验。',
  requirements: '1. 本科及以上学历，计算机相关专业；\n2. 3年以上前端开发经验；\n3. 精通JavaScript、HTML、CSS；\n4. 熟悉Vue或React框架；\n5. 有良好的沟通能力和团队协作精神。',
  benefits: '1. 五险一金，补充商业保险；\n2. 弹性工作时间，远程办公机会；\n3. 年度旅游，定期团建；\n4. 丰富的学习资源和培训机会。'
})

const applyDialogVisible = ref(false)
const hasApplied = ref(false)
const applicationForm = ref({
  coverLetter: '',
  resumeUrl: ''
})

const loadJob = async () => {
  try {
    const response = await jobsApi.getById(route.params.id)
    job.value = response.data
  } catch (error) {
    console.error('Failed to load job:', error)
  }
  
  if (authStore.isAuthenticated && authStore.user.userRole === 'JOB_SEEKER') {
    checkAppliedStatus()
  }
}

const checkAppliedStatus = async () => {
  try {
    const response = await applicationsApi.checkApplied(route.params.id, authStore.user.userId)
    hasApplied.value = response.data
  } catch (e) {}
}

const applyForJob = () => {
  applyDialogVisible.value = true
}

const submitApplication = async () => {
  try {
    await applicationsApi.apply({
      jobId: route.params.id,
      userId: authStore.user.userId,
      ...applicationForm.value
    })
    hasApplied.value = true
    applyDialogVisible.value = false
    ElMessage.success('申请提交成功！')
  } catch (error) {
    ElMessage.error('申请提交失败，请重试')
  }
}

const formatJobType = (type) => {
  const types = { FULL_TIME: '全职', PART_TIME: '兼职', CONTRACT: '合同', INTERNSHIP: '实习', REMOTE: '远程' }
  return types[type] || type
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatContent = (text) => {
  if (!text) return ''
  return text.replace(/\n/g, '<br/>')
}

onMounted(() => {
  loadJob()
})
</script>

<style scoped>
.job-detail {
  padding: 40px 0;
}

.back-btn {
  margin-bottom: 20px;
}

.job-header {
  margin-bottom: 30px;
}

.job-header h1 {
  font-size: 28px;
  margin-bottom: 20px;
  color: #303133;
}

.job-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.salary {
  color: #67c23a;
  font-size: 24px;
  font-weight: 700;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.job-section {
  margin-bottom: 20px;
}

.content {
  line-height: 1.8;
  color: #606266;
  white-space: pre-line;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #909399;
}
</style>
