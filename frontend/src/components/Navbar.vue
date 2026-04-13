<template>
  <el-header class="navbar">
    <div class="container navbar-content">
      <router-link to="/" class="logo">
        <h1>JobSearch</h1>
      </router-link>
      
      <nav class="nav-links">
        <router-link to="/">首页</router-link>
        <router-link to="/jobs">职位</router-link>
      </nav>

      <div class="auth-section">
        <template v-if="!authStore.isAuthenticated">
          <router-link to="/login" class="btn-login">登录</router-link>
          <router-link to="/register" class="btn-register">注册</router-link>
        </template>
        <template v-else>
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              {{ authStore.user.firstName }} {{ authStore.user.lastName }}
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item v-if="authStore.user.userRole === 'JOB_SEEKER'" command="applications">我的申请</el-dropdown-item>
                <el-dropdown-item v-if="authStore.user.userRole === 'EMPLOYER'" command="employer-jobs">我的职位</el-dropdown-item>
                <el-dropdown-item v-if="authStore.user.userRole === 'ADMIN'" command="admin-dashboard">管理后台</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'applications':
      router.push('/my-applications')
      break
    case 'employer-jobs':
      router.push('/employer/jobs')
      break
    case 'admin-dashboard':
      router.push('/admin/dashboard')
      break
    case 'logout':
      authStore.logout()
      router.push('/')
      break
  }
}
</script>

<style scoped>
.navbar {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: 64px;
  padding: 0;
}

.navbar-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.logo h1 {
  color: #409eff;
  font-size: 24px;
  font-weight: 700;
}

.nav-links {
  margin-left: 40px;
  display: flex;
  gap: 30px;
}

.nav-links a {
  color: #606266;
  text-decoration: none;
  font-size: 15px;
  transition: color 0.3s;
}

.nav-links a:hover,
.nav-links a.router-link-active {
  color: #409eff;
}

.auth-section {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 15px;
}

.btn-login {
  color: #606266;
  text-decoration: none;
  padding: 8px 16px;
}

.btn-register {
  background: #409eff;
  color: white;
  text-decoration: none;
  padding: 8px 20px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.btn-register:hover {
  background: #66b1ff;
}

.user-dropdown {
  cursor: pointer;
  color: #606266;
  display: flex;
  align-items: center;
}
</style>
