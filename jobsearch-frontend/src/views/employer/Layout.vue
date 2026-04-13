<template>
  <div class="employer-layout">
    <NavBar />
    
    <div class="layout-container">
      <!-- 侧边栏 -->
      <aside class="sidebar">
        <div class="sidebar-header">
          <h3>企业中心</h3>
        </div>
        <el-menu
          :default-active="$route.path"
          class="sidebar-menu"
          router
        >
          <el-menu-item index="/employer">
            <el-icon><DataLine /></el-icon>
            <span>概览</span>
          </el-menu-item>
          <el-menu-item index="/employer/jobs">
            <el-icon><Document /></el-icon>
            <span>职位管理</span>
          </el-menu-item>
          <el-menu-item index="/employer/applications">
            <el-icon><Message /></el-icon>
            <span>申请管理</span>
          </el-menu-item>
          <el-menu-item index="/employer/company">
            <el-icon><OfficeBuilding /></el-icon>
            <span>企业资料</span>
          </el-menu-item>
        </el-menu>
      </aside>

      <!-- 主内容区 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import NavBar from '@/components/NavBar.vue'
</script>

<style scoped>
.employer-layout {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.layout-container {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  gap: 20px;
}

.sidebar {
  width: 220px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  flex-shrink: 0;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

.sidebar-header h3 {
  margin: 0;
  color: #303133;
}

.sidebar-menu {
  border: none;
}

.main-content {
  flex: 1;
  min-height: calc(100vh - 100px);
}

@media (max-width: 768px) {
  .layout-container {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
  }
}
</style>
