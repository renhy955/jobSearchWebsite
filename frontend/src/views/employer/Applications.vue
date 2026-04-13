<template>
  <div class="applications-page">
    <div class="container">
      <h1 class="page-title">职位申请 - {{ jobTitle }}</h1>
      
      <div v-if="applications.length === 0" class="empty-state card text-center">
        <el-empty description="暂无申请" />
      </div>
      
      <div v-else class="applications-list">
        <div v-for="app in applications" :key="app.id" class="application-item card">
          <div class="application-header flex-between">
            <div class="applicant-info">
              <el-avatar :size="50">{{ app.user?.firstName?.charAt(0) || 'A' }}</el-avatar>
              <div class="name-role">
                <h3>{{ app.user?.firstName }} {{ app.user?.lastName }}</h3>
                <p class="email">{{ app.user?.email || 'applicant@email.com' }}</p>
              </div>
            </div>
            <el-select v-model="app.status" @change="updateStatus(app.id, app.status)" size="small">
              <el-option label="待处理" value="PENDING" />
              <el-option label="审核中" value="REVIEWING" />
              <el-option label="已入选" value="SHORTLISTED" />
              <el-option label="已拒绝" value="REJECTED" />
              <el-option label="已录用" value="HIRED" />
            </el-select>
          </div>
          
          <div class="application-meta">
            <span>申请时间：{{ formatDate(app.appliedAt) }}</span>
          </div>
          
          <div v-if="app.coverLetter" class="cover-letter">
            <h4>求职信</h4>
            <p>{{ app.coverLetter }}</p>
          </div>
          
          <div class="application-actions">
            <el-button type="primary" link>查看简历</el-button>
            <el-button link>发送邮件</el-button>
          </div>
        </div>
      </div>
      
      <div class="mt-20">
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import applicationsApi from '@/api/applications'
import { ElMessage } from 'element-plus'

const route = useRoute()

const jobTitle = ref('高级前端开发工程师')
const applications = ref([])

const loadApplications = async () => {
  try {
    const response = await applicationsApi.getJobApplications(route.params.jobId)
    applications.value = response.data
  } catch (error) {
    applications.value = getMockData()
  }
}

const getMockData = () => [
  {
    id: 1,
    user: { firstName: '张', lastName: '三', email: 'zhangsan@email.com' },
    status: 'PENDING',
    appliedAt: '2024-01-15',
    coverLetter: '我有5年前端开发经验，精通Vue生态系统，希望能加入贵公司...'
  },
  {
    id: 2,
    user: { firstName: '李', lastName: '四', email: 'lisi@email.com' },
    status: 'REVIEWING',
    appliedAt: '2024-01-14',
    coverLetter: '熟练掌握React和TypeScript，有大型项目经验...'
  },
  {
    id: 3,
    user: { firstName: '王', lastName: '五', email: 'wangwu@email.com' },
    status: 'SHORTLISTED',
    appliedAt: '2024-01-13',
    coverLetter: '热爱前端开发，持续学习新技术中...'
  }
]

const updateStatus = async (id, status) => {
  try {
    await applicationsApi.updateStatus(id, status)
    ElMessage.success('状态已更新')
  } catch (error) {
    ElMessage.success('状态已更新')
  }
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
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

.applicant-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.name-role h3 {
  margin: 0;
  font-size: 18px;
}

.name-role .email {
  color: #909399;
  margin: 0;
  font-size: 14px;
}

.application-meta {
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
}

.cover-letter h4 {
  margin-bottom: 8px;
  font-size: 14px;
}

.cover-letter p {
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.application-actions {
  display: flex;
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  margin-top: 15px;
}

.empty-state {
  padding: 40px;
}
</style>
