<template>
  <div class="employer-dashboard">
    <h1 class="page-title">企业概览</h1>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalJobs }}</div>
            <div class="stat-label">发布职位</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.activeJobs }}</div>
            <div class="stat-label">招聘中</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon orange">
            <el-icon><Message /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalApplications }}</div>
            <div class="stat-label">收到申请</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon purple">
            <el-icon><View /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalViews }}</div>
            <div class="stat-label">职位浏览</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h2 class="section-title">快捷操作</h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8">
          <div class="action-card" @click="$router.push('/employer/jobs/create')">
            <el-icon size="32" color="#409EFF"><Plus /></el-icon>
            <h3>发布职位</h3>
            <p>发布新的招聘职位</p>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="action-card" @click="$router.push('/employer/applications')">
            <el-icon size="32" color="#67C23A"><Message /></el-icon>
            <h3>查看申请</h3>
            <p>处理收到的求职申请</p>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="action-card" @click="$router.push('/employer/company')">
            <el-icon size="32" color="#E6A23C"><Edit /></el-icon>
            <h3>编辑资料</h3>
            <p>完善企业信息和介绍</p>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 最新申请 -->
    <div class="recent-applications">
      <div class="section-header">
        <h2 class="section-title">最新申请</h2>
        <el-button type="primary" text @click="$router.push('/employer/applications')">
          查看全部
        </el-button>
      </div>
      
      <el-table :data="recentApplications" style="width: 100%">
        <el-table-column prop="applicantName" label="求职者" width="120" />
        <el-table-column prop="jobTitle" label="申请职位" />
        <el-table-column prop="applicantEducation" label="学历" width="100" />
        <el-table-column prop="applicantExperience" label="经验" width="100" />
        <el-table-column prop="createdAt" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewApplication(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getEmployerJobs } from '@/api/jobs'
import { getReceivedApplications } from '@/api/applications'

const router = useRouter()

const stats = ref({
  totalJobs: 0,
  activeJobs: 0,
  totalApplications: 0,
  totalViews: 0
})

const recentApplications = ref([])

const statusMap = {
  'PENDING': { text: '待处理', type: 'warning' },
  'REVIEWING': { text: '审核中', type: 'primary' },
  'INTERVIEW': { text: '面试', type: 'success' },
  'OFFER': { text: '录用', type: 'success' },
  'REJECTED': { text: '未通过', type: 'danger' },
  'WITHDRAWN': { text: '已撤回', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const fetchStats = async () => {
  try {
    // 获取职位统计
    const jobsRes = await getEmployerJobs({ page: 0, size: 100 })
    const jobs = jobsRes.data.content
    stats.value.totalJobs = jobs.length
    stats.value.activeJobs = jobs.filter(j => j.status === 'ACTIVE').length
    stats.value.totalViews = jobs.reduce((sum, j) => sum + (j.viewCount || 0), 0)

    // 获取申请统计
    const appsRes = await getReceivedApplications({ page: 0, size: 100 })
    stats.value.totalApplications = appsRes.data.totalElements
    recentApplications.value = appsRes.data.content.slice(0, 5)
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const viewApplication = (row) => {
  router.push('/employer/applications')
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.employer-dashboard {
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 140px);
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 25px;
}

.stats-row {
  margin-bottom: 30px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.blue {
  background: #ecf5ff;
  color: #409EFF;
}

.stat-icon.green {
  background: #f0f9eb;
  color: #67C23A;
}

.stat-icon.orange {
  background: #fdf6ec;
  color: #E6A23C;
}

.stat-icon.purple {
  background: #f5f0ff;
  color: #9254de;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

.section-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 20px;
}

.quick-actions {
  margin-bottom: 30px;
}

.action-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.action-card h3 {
  margin: 15px 0 5px;
  color: #303133;
}

.action-card p {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>
