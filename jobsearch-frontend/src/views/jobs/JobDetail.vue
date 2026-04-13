<template>
  <div class="job-detail-page">
    <NavBar />
    
    <div class="page-container" v-if="job">
      <!-- 职位头部信息 -->
      <div class="job-header">
        <div class="job-header-content">
          <div class="job-title-section">
            <h1 class="job-title">{{ job.title }}</h1>
            <div class="job-salary">{{ job.salaryRange || '薪资面议' }}</div>
          </div>
          <div class="job-tags">
            <el-tag size="large">{{ job.location }}</el-tag>
            <el-tag size="large">{{ job.jobType }}</el-tag>
            <el-tag size="large">{{ job.experienceRequired }}</el-tag>
            <el-tag size="large">{{ job.educationRequired }}</el-tag>
          </div>
          <div class="job-actions" v-if="userStore.isJobSeeker">
            <el-button type="primary" size="large" @click="showApplyDialog">
              立即申请
            </el-button>
            <el-button size="large" @click="$router.push(`/companies/${job.employerId}`)">
              查看公司
            </el-button>
          </div>
        </div>
      </div>

      <div class="job-content">
        <el-row :gutter="30">
          <!-- 左侧主要内容 -->
          <el-col :xs="24" :md="16">
            <div class="content-card">
              <h2 class="section-title">职位描述</h2>
              <div class="section-content" v-html="formatContent(job.description)"></div>
            </div>

            <div class="content-card" v-if="job.requirements">
              <h2 class="section-title">任职要求</h2>
              <div class="section-content" v-html="formatContent(job.requirements)"></div>
            </div>

            <div class="content-card" v-if="job.benefits">
              <h2 class="section-title">福利待遇</h2>
              <div class="section-content" v-html="formatContent(job.benefits)"></div>
            </div>
          </el-col>

          <!-- 右侧公司信息 -->
          <el-col :xs="24" :md="8">
            <div class="company-card">
              <h3 class="company-name">{{ job.companyName }}</h3>
              <div class="company-info">
                <div class="info-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ job.location }}</span>
                </div>
                <div class="info-item" v-if="job.address">
                  <el-icon><OfficeBuilding /></el-icon>
                  <span>{{ job.address }}</span>
                </div>
              </div>
            </div>

            <div class="stats-card">
              <div class="stat-item">
                <span class="stat-value">{{ job.viewCount || 0 }}</span>
                <span class="stat-label">浏览次数</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ job.applyCount || 0 }}</span>
                <span class="stat-label">申请人数</span>
              </div>
            </div>

            <div class="time-card">
              <div class="time-item">
                <span class="time-label">发布时间：</span>
                <span>{{ formatDate(job.createdAt) }}</span>
              </div>
              <div class="time-item" v-if="job.deadline">
                <span class="time-label">截止日期：</span>
                <span>{{ formatDate(job.deadline) }}</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 申请对话框 -->
    <el-dialog
      v-model="applyDialogVisible"
      title="申请职位"
      width="500px"
    >
      <el-form :model="applyForm" label-width="80px">
        <el-form-item label="简历">
          <el-upload
            action="/api/upload"
            :on-success="handleUploadSuccess"
            :limit="1"
          >
            <el-button type="primary">上传简历</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="求职信">
          <el-input
            v-model="applyForm.coverLetter"
            type="textarea"
            :rows="4"
            placeholder="介绍一下自己，让雇主更好地了解你..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApplication" :loading="applying">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import { getJobDetail } from '@/api/jobs'
import { applyJob } from '@/api/applications'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const job = ref(null)
const loading = ref(false)
const applyDialogVisible = ref(false)
const applying = ref(false)
const applyForm = ref({
  resumeUrl: '',
  coverLetter: ''
})

const fetchJobDetail = async () => {
  loading.value = true
  try {
    const response = await getJobDetail(route.params.id)
    job.value = response.data
  } catch (error) {
    ElMessage.error('获取职位详情失败')
    router.push('/jobs')
  } finally {
    loading.value = false
  }
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const showApplyDialog = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  applyDialogVisible.value = true
}

const handleUploadSuccess = (response) => {
  applyForm.value.resumeUrl = response.data
  ElMessage.success('简历上传成功')
}

const submitApplication = async () => {
  applying.value = true
  try {
    await applyJob({
      jobId: job.value.id,
      resumeUrl: applyForm.value.resumeUrl,
      coverLetter: applyForm.value.coverLetter
    })
    ElMessage.success('申请提交成功')
    applyDialogVisible.value = false
    applyForm.value = { resumeUrl: '', coverLetter: '' }
  } catch (error) {
    console.error('申请失败:', error)
  } finally {
    applying.value = false
  }
}

onMounted(() => {
  fetchJobDetail()
})
</script>

<style scoped>
.job-detail-page {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.job-header {
  background: linear-gradient(135deg, #409EFF 0%, #36cfc9 100%);
  border-radius: 8px;
  padding: 40px;
  color: #fff;
  margin-bottom: 30px;
}

.job-title-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.job-title {
  font-size: 32px;
  margin: 0;
}

.job-salary {
  font-size: 24px;
  font-weight: bold;
}

.job-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
}

.job-tags :deep(.el-tag) {
  background: rgba(255,255,255,0.2);
  border-color: rgba(255,255,255,0.3);
  color: #fff;
}

.job-actions {
  display: flex;
  gap: 15px;
}

.job-content {
  margin-bottom: 30px;
}

.content-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #409EFF;
}

.section-content {
  color: #606266;
  line-height: 1.8;
  font-size: 15px;
}

.company-card,
.stats-card,
.time-card {
  background: #fff;
  border-radius: 8px;
  padding: 25px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.company-name {
  font-size: 18px;
  color: #303133;
  margin-bottom: 15px;
}

.company-info .info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  margin-bottom: 10px;
}

.stats-card {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.stat-label {
  color: #909399;
  font-size: 13px;
}

.time-card .time-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  color: #606266;
}

.time-label {
  color: #909399;
}

@media (max-width: 768px) {
  .job-header {
    padding: 25px;
  }
  
  .job-title-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .job-title {
    font-size: 24px;
  }
  
  .job-actions {
    flex-direction: column;
  }
}
</style>