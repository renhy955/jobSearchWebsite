<template>
  <div class="employer-dashboard">
    <div class="container page-container">
      <div class="page-header">
        <h1>雇主中心</h1>
      </div>
      
      <el-alert
        v-if="!companyId"
        title="请先创建公司信息"
        type="warning"
        description="创建公司信息后才能发布职位和管理招聘"
        :closable="false"
        show-icon
        style="margin-bottom: 24px"
      >
        <el-button type="primary" size="small" @click="$router.push('/employer/company')">
          立即创建
        </el-button>
      </el-alert>
      
      <div class="stats-grid">
        <div class="stat-card card">
          <div class="stat-icon" style="background: #409eff">
            <el-icon size="24"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.jobCount }}</div>
            <div class="stat-label">发布职位</div>
          </div>
        </div>
        
        <div class="stat-card card">
          <div class="stat-icon" style="background: #67c23a">
            <el-icon size="24"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.applicationCount }}</div>
            <div class="stat-label">收到申请</div>
          </div>
        </div>
        
        <div class="stat-card card">
          <div class="stat-icon" style="background: #e6a23c">
            <el-icon size="24"><View /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.viewCount }}</div>
            <div class="stat-label">职位浏览</div>
          </div>
        </div>
      </div>
      
      <div class="quick-actions card">
        <h3>快捷操作</h3>
        <div class="actions-grid">
          <el-button type="primary" @click="handleCreateJob" :disabled="!companyId">
            <el-icon><Plus /></el-icon>发布新职位
          </el-button>
          <el-button @click="$router.push('/employer/jobs')" :disabled="!companyId">
            <el-icon><Document /></el-icon>管理职位
          </el-button>
          <el-button @click="$router.push('/employer/applications')" :disabled="!companyId">
            <el-icon><User /></el-icon>查看申请
          </el-button>
          <el-button @click="$router.push('/employer/company')">
            <el-icon><OfficeBuilding /></el-icon>公司信息
          </el-button>
        </div>
      </div>
      
      <div class="recent-applications card">
        <div class="section-header">
          <h3>最新申请</h3>
          <el-button text @click="$router.push('/employer/applications')" :disabled="!companyId">
            查看全部
          </el-button>
        </div>
        
        <el-table :data="recentApplications" v-if="recentApplications.length">
          <el-table-column prop="applicant.username" label="申请人" />
          <el-table-column prop="job.title" label="申请职位" />
          <el-table-column prop="status" label="状态">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="appliedAt" label="申请时间">
            <template #default="{ row }">
              {{ formatTime(row.appliedAt) }}
            </template>
          </el-table-column>
        </el-table>
        
        <el-empty v-else description="暂无申请" :image-size="80" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { companyApi, jobApi, applicationApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const stats = reactive({
  jobCount: 0,
  applicationCount: 0,
  viewCount: 0
})

const recentApplications = ref([])
const companyId = ref(null)

const loadDashboard = async () => {
  try {
    const companyRes = await companyApi.getMyCompany()
    companyId.value = companyRes.data?.id
    
    if (companyId.value) {
      const [jobsRes, appsRes] = await Promise.all([
        jobApi.getByCompany(companyId.value, { page: 0, size: 1 }),
        applicationApi.getByCompany(companyId.value, { page: 0, size: 5 })
      ])
      
      stats.jobCount = jobsRes.data?.totalElements || 0
      stats.applicationCount = appsRes.data?.totalElements || 0
      recentApplications.value = appsRes.data?.content || []
    }
  } catch (error) {
    if (error.response?.status !== 404) {
      console.error('Load dashboard failed:', error)
    }
  }
}

const handleCreateJob = () => {
  if (!companyId.value) {
    ElMessage.warning('请先创建公司信息后再发布职位')
    router.push('/employer/company')
    return
  }
  router.push('/employer/jobs/create')
}

const getStatusType = (status) => {
  const types = {
    PENDING: 'info',
    REVIEWING: 'warning',
    INTERVIEWED: '',
    ACCEPTED: 'success',
    REJECTED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待处理',
    REVIEWING: '审核中',
    INTERVIEWED: '已面试',
    ACCEPTED: '已录用',
    REJECTED: '已拒绝'
  }
  return texts[status] || status
}

const formatTime = (time) => {
  return time ? dayjs(time).format('MM-DD HH:mm') : ''
}

onMounted(() => {
  loadDashboard()
})
</script>

<style lang="scss" scoped>
.employer-dashboard {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    margin-bottom: 24px;
    
    .stat-card {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
      
      .stat-info {
        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: var(--text-primary);
        }
        
        .stat-label {
          color: var(--text-secondary);
          font-size: 14px;
        }
      }
    }
  }
  
  .quick-actions {
    margin-bottom: 24px;
    
    h3 {
      margin-bottom: 16px;
    }
    
    .actions-grid {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
    }
  }
  
  .recent-applications {
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      h3 {
        margin: 0;
      }
    }
  }
}

@media (max-width: 768px) {
  .employer-dashboard .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
