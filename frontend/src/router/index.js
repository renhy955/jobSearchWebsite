import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'jobs',
        name: 'JobList',
        component: () => import('@/views/jobs/JobList.vue'),
        meta: { title: '职位列表' }
      },
      {
        path: 'jobs/:id',
        name: 'JobDetail',
        component: () => import('@/views/jobs/JobDetail.vue'),
        meta: { title: '职位详情' }
      },
      {
        path: 'companies',
        name: 'CompanyList',
        component: () => import('@/views/companies/CompanyList.vue'),
        meta: { title: '公司列表' }
      },
      {
        path: 'companies/:id',
        name: 'CompanyDetail',
        component: () => import('@/views/companies/CompanyDetail.vue'),
        meta: { title: '公司详情' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('@/views/user/MyApplications.vue'),
        meta: { title: '我的申请', requiresAuth: true }
      },
      {
        path: 'saved-jobs',
        name: 'SavedJobs',
        component: () => import('@/views/user/SavedJobs.vue'),
        meta: { title: '收藏职位', requiresAuth: true }
      },
      {
        path: 'employer/dashboard',
        name: 'EmployerDashboard',
        component: () => import('@/views/employer/Dashboard.vue'),
        meta: { title: '雇主中心', requiresAuth: true, roles: ['EMPLOYER'] }
      },
      {
        path: 'employer/jobs',
        name: 'EmployerJobs',
        component: () => import('@/views/employer/JobManage.vue'),
        meta: { title: '职位管理', requiresAuth: true, roles: ['EMPLOYER'] }
      },
      {
        path: 'employer/jobs/create',
        name: 'CreateJob',
        component: () => import('@/views/employer/JobForm.vue'),
        meta: { title: '发布职位', requiresAuth: true, roles: ['EMPLOYER'] }
      },
      {
        path: 'employer/jobs/:id/edit',
        name: 'EditJob',
        component: () => import('@/views/employer/JobForm.vue'),
        meta: { title: '编辑职位', requiresAuth: true, roles: ['EMPLOYER'] }
      },
      {
        path: 'employer/applications',
        name: 'EmployerApplications',
        component: () => import('@/views/employer/Applications.vue'),
        meta: { title: '申请管理', requiresAuth: true, roles: ['EMPLOYER'] }
      },
      {
        path: 'employer/company',
        name: 'CompanyManage',
        component: () => import('@/views/employer/CompanyManage.vue'),
        meta: { title: '公司管理', requiresAuth: true, roles: ['EMPLOYER'] }
      },
      {
        path: 'admin',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '管理后台', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'admin/jobs',
        name: 'AdminJobs',
        component: () => import('@/views/admin/Jobs.vue'),
        meta: { title: '职位管理', requiresAuth: true, roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 求职网站` : '求职网站'
  
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.roles && !to.meta.roles.includes(userStore.user?.role)) {
    next({ name: 'Home' })
    return
  }
  
  next()
})

export default router
