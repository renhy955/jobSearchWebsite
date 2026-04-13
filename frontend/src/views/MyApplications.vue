<template>
  <div class="applications-page">
    <div class="container">
      <h1 class="page-title">我的申请</h1>
      
      <div v-if="applications.length === 0" class="empty-state card text-center">
        <el-empty description="您还没有申请任何职位">
          <el-button type="primary" @click="$router.push('/jobs')">浏览职位</el-button>
        </el-empty>
      </div>
      
      <div v-else class="applications-list">
        <div v-for="app in applications" :key="app.id" class="application-item card">
          <div class="application-header flex-between">
            <h3>{{ app.job?.title || '高级前端开发工程师' }}</h3>
            <el-tag :type="getStatusType(app.status)">{{ formatStatus(app.status) }}</el-tag>
          </div>
          <div class="application-info">
            <span class="info-item">
              <el-icon><Location /></el-icon> {{ app.job?.location || '北京' }}
            </span>
            <span class="info-item">
              <el-icon><Clock /></el-icon> 申请时间：{{ formatDate(app.appliedAt) }}
            </span>
          </div>
          <div v-if="app.coverLetter" class="cover-letter">
            <strong>求职信：</strong>
            <p>{{ app.coverLetter }}</p>
          </div>
          <div class="application-actions">
            <el-button type="primary" link @click="viewJob(app.jobId)">查看职位</el-button>
            <el-button link>取消申请</el-button>
          </div>
        </div>
      </div>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import applicationsApi from '@/api/applications'
import { Location, Clock } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const applications = ref([])
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)

const loadApplications = async () => {
  try {
    const response = await applicationsApi.getUserApplications(authStore.user.userId, {
      page: currentPage.value - 1,
      size: pageSize
    })
    applications.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    applications.value = getMockApplications()
    total.value = 5
  }
}

const getMockApplications = () => [
  {
    id: 1,
    jobId: 1,
    job: { title: '高级前端开发工程师', location: '北京' },
    status: 'PENDING',
    appliedAt: '2024-01-15',
    coverLetter: '我有5年前端开发经验，精通Vue生态系统...'
  },
  {
    id: 2,
    jobId: 2,
    job: { title: 'Java后端开发工程师', location: '上海' },
    status: 'REVIEWING',
    appliedAt: '2024-01-14',
    coverLetter: '熟练掌握Spring Boot和微服务架构...'
  },
  {
    id: 3,
    jobId: 3,
    job: { title: '产品经理', location: '深圳' },
    status: 'SHORTLISTED',
    appliedAt: '2024-01-13',
    coverLetter: '拥有3年互联网产品经验...'
  }
]

const formatStatus = (status) => {
  const statusMap = {
    PENDING: '待处理',
    REVIEWING: '审核中',
    SHORTLISTED: '已入选',
    REJECTED: '已拒绝',
    HIRED: '已录用'
  }
  return statusMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    PENDING: 'warning',
    REVIEWING: 'info',
    SHORTLISTED: 'success',
    REJECTED: 'danger',
    HIRED: 'success'
  }
  return typeMap[status] || ''
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const viewJob = (jobId) => {
  router.push(`/jobs/${jobId}`)
}

onMounted(() => {
  loadApplications()
})
</script>

<style scoped>
.applications-page {
  padding: 40px 0;
}

.application-item {
  margin-bottom: 15px;
}

.application-header {
  margin-bottom: 15px;
}

.application-header h3 {
  font-size: 18px;
  color: #303133;
  margin: 0;
}

.application-info {
  display: flex;
  gap: 30px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.cover-letter {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 15px;
}

.cover-letter p {
  margin: 8px 0 0;
  color: #606266;
}

.application-actions {
  display: flex;
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.empty-state {
  padding: 60px 20px;
}
</style>
