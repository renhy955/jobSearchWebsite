<template>
  <div class="layout">
    <header class="header">
      <div class="container header-content">
        <router-link to="/" class="logo">
          <el-icon size="24"><Briefcase /></el-icon>
          <span>求职网站</span>
        </router-link>
        
        <nav class="nav">
          <router-link to="/jobs" class="nav-link">职位</router-link>
          <router-link to="/companies" class="nav-link">公司</router-link>
        </nav>
        
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-dropdown">
                <el-avatar :size="32" :src="userStore.user?.avatar">
                  {{ userStore.userInitials }}
                </el-avatar>
                <span class="username">{{ userStore.user?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="applications" v-if="userStore.isJobSeeker">
                    <el-icon><Document /></el-icon>我的申请
                  </el-dropdown-item>
                  <el-dropdown-item command="saved" v-if="userStore.isJobSeeker">
                    <el-icon><Star /></el-icon>收藏职位
                  </el-dropdown-item>
                  <el-dropdown-item command="employer" v-if="userStore.isEmployer">
                    <el-icon><OfficeBuilding /></el-icon>雇主中心
                  </el-dropdown-item>
                  <el-dropdown-item command="admin" v-if="userStore.isAdmin">
                    <el-icon><Setting /></el-icon>管理后台
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-link">登录</router-link>
            <router-link to="/register" class="register-btn">
              <el-button type="primary">注册</el-button>
            </router-link>
          </template>
        </div>
      </div>
    </header>
    
    <main class="main">
      <router-view />
    </main>
    
    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-section">
            <h4>关于我们</h4>
            <p>求职网站致力于为求职者和雇主提供最优质的招聘服务</p>
          </div>
          <div class="footer-section">
            <h4>快速链接</h4>
            <router-link to="/jobs">浏览职位</router-link>
            <router-link to="/companies">浏览公司</router-link>
          </div>
          <div class="footer-section">
            <h4>联系方式</h4>
            <p>邮箱: contact@jobsearch.com</p>
            <p>电话: 400-123-4567</p>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; 2024 求职网站. All rights reserved.</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'applications':
      router.push('/my-applications')
      break
    case 'saved':
      router.push('/saved-jobs')
      break
    case 'employer':
      router.push('/employer/dashboard')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
}
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 60px;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: 600;
    color: var(--primary-color);
  }
  
  .nav {
    display: flex;
    gap: 24px;
    
    .nav-link {
      color: var(--text-regular);
      font-size: 15px;
      transition: color 0.3s;
      
      &:hover, &.router-link-active {
        color: var(--primary-color);
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .user-dropdown {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 4px;
      transition: background 0.3s;
      
      &:hover {
        background: #f5f7fa;
      }
      
      .username {
        color: var(--text-primary);
        font-size: 14px;
      }
    }
    
    .register-btn {
      margin-left: 8px;
    }
  }
}

.main {
  flex: 1;
}

.footer {
  background: #2c3e50;
  color: #fff;
  padding: 40px 0 20px;
  margin-top: auto;
  
  .footer-content {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 40px;
    margin-bottom: 30px;
  }
  
  .footer-section {
    h4 {
      font-size: 16px;
      margin-bottom: 16px;
      color: #fff;
    }
    
    p, a {
      color: #bdc3c7;
      font-size: 14px;
      line-height: 1.8;
    }
    
    a {
      display: block;
      transition: color 0.3s;
      
      &:hover {
        color: #fff;
      }
    }
  }
  
  .footer-bottom {
    border-top: 1px solid #34495e;
    padding-top: 20px;
    text-align: center;
    color: #7f8c8d;
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .header .header-content {
    .nav {
      display: none;
    }
  }
  
  .footer .footer-content {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
</style>
