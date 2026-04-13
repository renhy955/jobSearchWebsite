<template>
  <div class="admin-dashboard">
    <div class="container page-container">
      <div class="page-header">
        <h1>管理后台</h1>
      </div>
      
      <div class="stats-grid">
        <div class="stat-card card">
          <div class="stat-icon" style="background: #409eff">
            <el-icon size="24"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount }}</div>
            <div class="stat-label">注册用户</div>
          </div>
        </div>
        
        <div class="stat-card card">
          <div class="stat-icon" style="background: #67c23a">
            <el-icon size="24"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.jobCount }}</div>
            <div class="stat-label">职位数量</div>
          </div>
        </div>
        
        <div class="stat-card card">
          <div class="stat-icon" style="background: #e6a23c">
            <el-icon size="24"><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.companyCount }}</div>
            <div class="stat-label">入驻企业</div>
          </div>
        </div>
        
        <div class="stat-card card">
          <div class="stat-icon" style="background: #f56c6c">
            <el-icon size="24"><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.applicationCount }}</div>
            <div class="stat-label">职位申请</div>
          </div>
        </div>
      </div>
      
      <div class="quick-actions card">
        <h3>快捷操作</h3>
        <div class="actions-grid">
          <el-button @click="$router.push('/admin/users')">
            <el-icon><User /></el-icon>用户管理
          </el-button>
          <el-button @click="$router.push('/admin/jobs')">
            <el-icon><Document /></el-icon>职位管理
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'

const stats = reactive({
  userCount: 0,
  jobCount: 0,
  companyCount: 0,
  applicationCount: 0
})
</script>

<style lang="scss" scoped>
.admin-dashboard {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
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
    h3 {
      margin-bottom: 16px;
    }
    
    .actions-grid {
      display: flex;
      gap: 12px;
    }
  }
}

@media (max-width: 992px) {
  .admin-dashboard .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
