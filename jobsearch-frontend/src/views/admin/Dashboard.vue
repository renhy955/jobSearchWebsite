<template>
  <div class="admin-dashboard">
    <h1 class="page-title">管理概览</h1>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalJobs }}</div>
            <div class="stat-label">职位总数</div>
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
            <div class="stat-label">申请总数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon purple">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingVerifications }}</div>
            <div class="stat-label">待审核企业</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 今日数据 -->
    <el-row :gutter="20" class="today-row">
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>今日新增</span>
          </template>
          <div class="today-stats">
            <div class="today-item">
              <span class="today-label">新注册用户</span>
              <span class="today-value">{{ stats.todayNewUsers }}</span>
            </div>
            <div class="today-item">
              <span class="today-label">新发布职位</span>
              <span class="today-value">{{ stats.todayNewJobs }}</span>
            </div>
            <div class="today-item">
              <span class="today-label">新申请</span>
              <span class="today-value">{{ stats.todayNewApplications }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>用户分布</span>
          </template>
          <div class="user-distribution">
            <div class="dist-item">
              <span class="dist-label">求职者</span>
              <el-progress :percentage="stats.jobSeekerPercent" color="#409EFF" />
            </div>
            <div class="dist-item">
              <span class="dist-label">雇主</span>
              <el-progress :percentage="stats.employerPercent" color="#67C23A" />
            </div>
            <div class="dist-item">
              <span class="dist-label">管理员</span>
              <el-progress :percentage="stats.adminPercent" color="#E6A23C" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <div class="quick-actions">
      <h2 class="section-title">快捷入口</h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="action in quickActions" :key="action.path">
          <div class="action-card" @click="$router.push(action.path)">
            <el-icon size="32" :color="action.color">
              <component :is="action.icon" />
            </el-icon>
            <h3>{{ action.title }}</h3>
            <p>{{ action.desc }}</p>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminStats } from '@/api/admin'

const stats = ref({
  totalUsers: 0,
  totalJobs: 0,
  totalApplications: 0,
  pendingVerifications: 0,
  todayNewUsers: 0,
  todayNewJobs: 0,
  todayNewApplications: 0,
  jobSeekerPercent: 0,
  employerPercent: 0,
  adminPercent: 0
})

const quickActions = [
  { title: '用户管理', desc: '查看和管理所有用户', path: '/admin/users', icon: 'User', color: '#409EFF' },
  { title: '职位管理', desc: '审核和管理职位信息', path: '/admin/jobs', icon: 'Document', color: '#67C23A' },
  { title: '企业审核', desc: '审核企业认证申请', path: '/admin/companies', icon: 'OfficeBuilding', color: '#E6A23C' },
  { title: '系统设置', desc: '配置系统参数', path: '/admin/settings', icon: 'Setting', color: '#F56C6C' }
]

const fetchStats = async () => {
  try {
    const response = await getAdminStats()
    stats.value = response.data
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.admin-dashboard {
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
  margin-bottom: 25px;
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

.today-row {
  margin-bottom: 25px;
}

.today-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.today-item {
  text-align: center;
}

.today-label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 10px;
}

.today-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}

.user-distribution {
  padding: 10px 0;
}

.dist-item {
  margin-bottom: 20px;
}

.dist-item:last-child {
  margin-bottom: 0;
}

.dist-label {
  display: block;
  color: #606266;
  font-size: 14px;
  margin-bottom: 8px;
}

.section-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 20px;
}

.action-card {
  background: #fff;
  border-radius: 8px;
  padding: 25px;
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
</style>
