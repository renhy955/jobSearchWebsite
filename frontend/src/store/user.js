import { defineStore } from 'pinia'
import { authApi, userApi } from '@/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || null,
    user: JSON.parse(localStorage.getItem('user') || 'null')
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    isJobSeeker: (state) => state.user?.role === 'JOB_SEEKER',
    isEmployer: (state) => state.user?.role === 'EMPLOYER',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    userInitials: (state) => {
      if (!state.user) return '?'
      const first = state.user.firstName?.[0] || ''
      const last = state.user.lastName?.[0] || ''
      return (first + last).toUpperCase() || state.user.username?.[0]?.toUpperCase() || '?'
    }
  },
  
  actions: {
    async login(credentials) {
      const res = await authApi.login(credentials)
      this.setAuth(res.data)
      return res
    },
    
    async register(userData) {
      const res = await authApi.register(userData)
      this.setAuth(res.data)
      return res
    },
    
    async fetchCurrentUser() {
      if (!this.token) return null
      try {
        const res = await authApi.getCurrentUser()
        this.user = res.data
        localStorage.setItem('user', JSON.stringify(res.data))
        return res.data
      } catch (error) {
        this.logout()
        throw error
      }
    },
    
    async updateProfile(data) {
      const res = await userApi.updateProfile(data)
      this.user = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
      return res
    },
    
    setAuth(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
    },
    
    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})
