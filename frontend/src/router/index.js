import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/jobs',
    name: 'Jobs',
    component: () => import('@/views/Jobs.vue')
  },
  {
    path: '/jobs/:id',
    name: 'JobDetail',
    component: () => import('@/views/JobDetail.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my-applications',
    name: 'MyApplications',
    component: () => import('@/views/MyApplications.vue'),
    meta: { requiresAuth: true, role: 'JOB_SEEKER' }
  },
  {
    path: '/employer/jobs',
    name: 'EmployerJobs',
    component: () => import('@/views/employer/Jobs.vue'),
    meta: { requiresAuth: true, role: 'EMPLOYER' }
  },
  {
    path: '/employer/job/create',
    name: 'CreateJob',
    component: () => import('@/views/employer/CreateJob.vue'),
    meta: { requiresAuth: true, role: 'EMPLOYER' }
  },
  {
    path: '/employer/job/:id/edit',
    name: 'EditJob',
    component: () => import('@/views/employer/EditJob.vue'),
    meta: { requiresAuth: true, role: 'EMPLOYER' }
  },
  {
    path: '/employer/applications/:jobId',
    name: 'JobApplications',
    component: () => import('@/views/employer/Applications.vue'),
    meta: { requiresAuth: true, role: 'EMPLOYER' }
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/admin/Dashboard.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('@/views/admin/Users.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.meta.role && authStore.user && authStore.user.userRole !== to.meta.role) {
    next('/')
  } else if (to.meta.guestOnly && authStore.isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router
