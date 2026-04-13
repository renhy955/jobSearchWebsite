<template>
  <div class="my-applications-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>我的申请</h1>
      </div>
      
      <div class="applications-list" v-loading="loading">
        <div
          v-for="app in applications"
          :key="app.id"
          class="application-card card"
        >
          <div class="app-header">
            <div class="job-info" @click="goToJob(app.job?.id)">
              <h3>{{ app.job?.title }}</h3>
              <div class="company" v-if="app.job?.company">
                {{ app.job.company.name }}
              </div>
            </div>
            <el-tag :type="getStatusType(app.status)">
              {{ getStatusText(app.status) }}
            </el-tag>
          </div>
          
          <div class="app-details">
            <span v-if="app.expectedSalary">
              期望薪资: ¥{{ app.expectedSalary }}
            </span>
            <span>申请时间: {{ formatTime(app.appliedAt) }}</span>
          </div>
          
          <div class="app-actions">
            <el-button
              v-if="app.status === 'PENDING'"
              type="danger"
              text
              @click="withdraw(app.id)"
            >
              撤回申请
            </el-button>
            <el-button text @click="goToJob(app.job?.id)">
              查看职位
            </el-button>
          </div>
        </div>
        
        <el-empty v-if="!loading && !applications.length" description="暂无申请记录" />
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            :total="total"
            :page-size="pageSize"
            layout="prev, pager, next"
            @current-change="loadApplications"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { applicationApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const applications = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const loadApplications = async () => {
  loading.value = true
  try {
    const res = await applicationApi.getMyApplications({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    applications.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load applications failed:', error)
  } finally {
    loading.value = false
  }
}

const withdraw = async (id) => {
  try {
    await ElMessageBox.confirm('确定要撤回该申请吗？', '提示', {
      type: 'warning'
    })
    
    await applicationApi.withdraw(id)
    ElMessage.success('申请已撤回')
    loadApplications()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Withdraw failed:', error)
    }
  }
}

const goToJob = (jobId) => {
  if (jobId) {
    router.push(`/jobs/${jobId}`)
  }
}

const getStatusType = (status) => {
  const types = {
    PENDING: 'info',
    REVIEWING: 'warning',
    INTERVIEWED: 'primary',
    ACCEPTED: 'success',
    REJECTED: 'danger',
    WITHDRAWN: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待处理',
    REVIEWING: '审核中',
    INTERVIEWED: '已面试',
    ACCEPTED: '已录用',
    REJECTED: '已拒绝',
    WITHDRAWN: '已撤回'
  }
  return texts[status] || status
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''
}

onMounted(() => {
  loadApplications()
})
</script>

<style lang="scss" scoped>
.my-applications-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .application-card {
    margin-bottom: 16px;
    
    .app-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12px;
      
      .job-info {
        cursor: pointer;
        
        &:hover h3 {
          color: var(--primary-color);
        }
        
        h3 {
          font-size: 16px;
          margin-bottom: 4px;
          transition: color 0.3s;
        }
        
        .company {
          color: var(--text-secondary);
          font-size: 14px;
        }
      }
    }
    
    .app-details {
      display: flex;
      gap: 24px;
      color: var(--text-secondary);
      font-size: 13px;
      margin-bottom: 12px;
    }
    
    .app-actions {
      display: flex;
      gap: 12px;
    }
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
