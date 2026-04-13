<template>
  <div class="applications-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>申请管理</h1>
      </div>
      
      <div class="filter-section card">
        <el-form inline>
          <el-form-item label="职位">
            <el-select v-model="filterJobId" placeholder="全部职位" clearable @change="loadApplications">
              <el-option
                v-for="job in jobs"
                :key="job.id"
                :label="job.title"
                :value="job.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filterStatus" placeholder="全部状态" clearable @change="loadApplications">
              <el-option label="待处理" value="PENDING" />
              <el-option label="审核中" value="REVIEWING" />
              <el-option label="已面试" value="INTERVIEWED" />
              <el-option label="已录用" value="ACCEPTED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="applications-list" v-loading="loading">
        <el-table :data="applications" stripe>
          <el-table-column prop="applicant.username" label="申请人" width="120" />
          <el-table-column prop="applicant.email" label="邮箱" width="180" />
          <el-table-column prop="job.title" label="申请职位" min-width="150" />
          <el-table-column prop="expectedSalary" label="期望薪资" width="100">
            <template #default="{ row }">
              {{ row.expectedSalary ? `¥${row.expectedSalary}` : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="appliedAt" label="申请时间" width="120">
            <template #default="{ row }">
              {{ formatDate(row.appliedAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button text type="primary" @click="viewDetail(row)">
                查看
              </el-button>
              <el-dropdown @command="(cmd) => handleStatus(cmd, row)" v-if="row.status === 'PENDING' || row.status === 'REVIEWING'">
                <el-button text>
                  处理<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="REVIEWING">标记审核中</el-dropdown-item>
                    <el-dropdown-item command="INTERVIEWED">安排面试</el-dropdown-item>
                    <el-dropdown-item command="ACCEPTED">录用</el-dropdown-item>
                    <el-dropdown-item command="REJECTED">拒绝</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
        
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
    
    <el-dialog v-model="detailVisible" title="申请详情" width="600px">
      <template v-if="currentApp">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="申请人">{{ currentApp.applicant?.username }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentApp.applicant?.email }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ currentApp.applicant?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请职位">{{ currentApp.job?.title }}</el-descriptions-item>
          <el-descriptions-item label="期望薪资">
            {{ currentApp.expectedSalary ? `¥${currentApp.expectedSalary}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="求职信">
            {{ currentApp.coverLetter || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="简历链接">
            <a v-if="currentApp.resumeUrl" :href="currentApp.resumeUrl" target="_blank">
              查看简历
            </a>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { applicationApi, companyApi, jobApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()

const loading = ref(false)
const applications = ref([])
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const companyId = ref(null)

const filterJobId = ref(route.query.jobId || null)
const filterStatus = ref(null)

const detailVisible = ref(false)
const currentApp = ref(null)

const loadApplications = async () => {
  if (!companyId.value) return
  
  loading.value = true
  try {
    const res = await applicationApi.getByCompany(companyId.value, {
      page: currentPage.value - 1,
      size: pageSize.value
    })
    
    let apps = res.data?.content || []
    
    if (filterJobId.value) {
      apps = apps.filter(a => a.job?.id === filterJobId.value)
    }
    if (filterStatus.value) {
      apps = apps.filter(a => a.status === filterStatus.value)
    }
    
    applications.value = apps
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load applications failed:', error)
  } finally {
    loading.value = false
  }
}

const loadJobs = async () => {
  if (!companyId.value) return
  
  try {
    const res = await jobApi.getByCompany(companyId.value, { page: 0, size: 100 })
    jobs.value = res.data?.content || []
  } catch (error) {
    console.error('Load jobs failed:', error)
  }
}

const viewDetail = (app) => {
  currentApp.value = app
  detailVisible.value = true
}

const handleStatus = async (status, app) => {
  try {
    await applicationApi.updateStatus(app.id, status)
    ElMessage.success('状态已更新')
    loadApplications()
  } catch (error) {
    console.error('Update status failed:', error)
  }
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

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : ''
}

onMounted(async () => {
  try {
    const res = await companyApi.getMyCompany()
    companyId.value = res.data?.id
    await loadJobs()
    await loadApplications()
  } catch (error) {
    console.error('Init failed:', error)
  }
})
</script>

<style lang="scss" scoped>
.applications-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .filter-section {
    margin-bottom: 24px;
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
