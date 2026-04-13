import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: () => import('@/views/Home.vue')
    },
    {
      path: '/jobs',
      name: 'JobList',
      component: () => import('@/views/jobs/JobList.vue')
    },
    {
      path: '/jobs/:id',
      name: 'JobDetail',
      component: () => import('@/views/jobs/JobDetail.vue')
    },
    {
      path: '/companies',
      name: 'CompanyList',
      component: () => import('@/views/companies/CompanyList.vue')
    },
    {
      path: '/companies/:id',
      name: 'CompanyDetail',
      component: () => import('@/views/companies/CompanyDetail.vue')
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/auth/Login.vue'),
      meta: { guest: true }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/auth/Register.vue'),
      meta: { guest: true }
    },
    {
      path: '/profile',
      name: 'Profile',
      component: () => import('@/views/profile/Profile.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/my-applications',
      name: 'MyApplications',
      component: () => import('@/views/applications/MyApplications.vue'),
      meta: { requiresAuth: true, role: 'JOB_SEEKER' }
    },
    {
      path: '/employer',
      component: () => import('@/views/employer/Layout.vue'),
      meta: { requiresAuth: true, role: 'EMPLOYER' },
      children: [
        {
          path: '',
          name: 'EmployerDashboard',
          component: () => import('@/views/employer/Dashboard.vue')
        },
        {
          path: 'jobs',
          name: 'EmployerJobs',
          component: () => import('@/views/employer/JobManage.vue')
        },
        {
          path: 'jobs/create',
          name: 'CreateJob',
          component: () => import('@/views/employer/CreateJob.vue')
        },
        {
          path: 'jobs/:id/edit',
          name: 'EditJob',
          component: () => import('@/views/employer/EditJob.vue')
        },
        {
          path: 'applications',
          name: 'EmployerApplications',
          component: () => import('@/views/employer/ApplicationManage.vue')
        },
        {
          path: 'company',
          name: 'CompanyProfile',
          component: () => import('@/views/employer/CompanyProfile.vue')
        }
      ]
    },
    {
      path: '/admin',
      component: () => import('@/views/admin/Layout.vue'),
      meta: { requiresAuth: true, role: 'ADMIN' },
      children: [
        {
          path: '',
          name: 'AdminDashboard',
          component: () => import('@/views/admin/Dashboard.vue')
        },
        {
          path: 'users',
          name: 'AdminUsers',
          component: () => import('@/views/admin/UserManage.vue')
        },
        {
          path: 'jobs',
          name: 'AdminJobs',
          component: () => import('@/views/admin/JobManage.vue')
        },
        {
          path: 'companies',
          name: 'AdminCompanies',
          component: () => import('@/views/admin/CompanyVerify.vue')
        },
        {
          path: 'applications',
          name: 'AdminApplications',
          component: () => import('@/views/admin/ApplicationManage.vue')
        },
        {
          path: 'settings',
          name: 'AdminSettings',
          component: () => import('@/views/admin/SystemSettings.vue')
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn
  const userRole = userStore.userRole

  // 需要登录的页面
  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login')
    return
  }

  // 需要特定角色的页面
  if (to.meta.role && to.meta.role !== userRole) {
    next('/')
    return
  }

  // 游客专属页面（登录后不能访问）
  if (to.meta.guest && isLoggedIn) {
    next('/')
    return
  }

  next()
})

export default router
