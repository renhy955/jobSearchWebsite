<template>
  <div class="admin-dashboard">
    <div class="container">
      <h1 class="page-title">管理后台</h1>
      
      <div class="stats-row">
        <div class="stat-card card">
          <div class="stat-icon users">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-content">
            <h3>{{ stats.users }}</h3>
            <p>总用户数</p>
          </div>
        </div>
        <div class="stat-card card">
          <div class="stat-icon jobs">
            <el-icon><Briefcase /></el-icon>
          </div>
          <div class="stat-content">
            <h3>{{ stats.jobs }}</h3>
            <p>活跃职位</p>
          </div>
        </div>
        <div class="stat-card card">
          <div class="stat-icon applications">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <h3>{{ stats.applications }}</h3>
            <p>总申请数</p>
          </div>
        </div>
        <div class="stat-card card">
          <div class="stat-icon companies">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-content">
            <h3>{{ stats.companies }}</h3>
            <p>合作企业</p>
          </div>
        </div>
      </div>
      
      <el-row :gutter="30">
        <el-col :span="12">
          <div class="card">
            <h2 class="section-title">快捷操作</h2>
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="$router.push('/admin/users')">
                用户管理
              </el-button>
              <el-button type="success" size="large">
                职位管理
              </el-button>
              <el-button type="warning" size="large">
                系统设置
              </el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="card">
            <h2 class="section-title">最近活动</h2>
            <div class="activity-list">
              <div v-for="activity in recentActivities" :key="activity.id" class="activity-item">
                <span class="activity-time">{{ activity.time }}</span>
                <span class="activity-text">{{ activity.text }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Briefcase, Document, OfficeBuilding } from '@element-plus/icons-vue'
import adminApi from '@/api/admin'
import { ElMessage } from 'element-plus'

const stats = ref({
  users: 0,
  jobs: 0,
  applications: 0,
  companies: 0
})

const recentActivities = ref([
  { id: 1, time: '系统', text: '管理后台已就绪' },
  { id: 2, time: '提示', text: '数据已连接至后端' },
  { id: 3, time: '状态', text: 'API服务正常运行' }
])

const loading = ref(false)

const loadStats = async () => {
  loading.value = true
  try {
    const response = await adminApi.getStats()
    stats.value = response.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.warning('暂时无法加载统计数据，使用默认值')
    stats.value = {
      users: 0,
      jobs: 0,
      applications: 0,
      companies: 0
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.admin-dashboard {
  padding: 40px 0;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 25px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-icon.users {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.jobs {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.applications {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.companies {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-content h3 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 5px;
}

.stat-content p {
  color: #909399;
  margin: 0;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  gap: 15px;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-time {
  color: #909399;
  font-size: 14px;
  min-width: 50px;
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
