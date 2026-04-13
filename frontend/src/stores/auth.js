import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import authApi from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isAuthenticated = computed(() => !!token.value)

  const login = async (credentials) => {
    const response = await authApi.login(credentials)
    token.value = response.data.token
    user.value = {
      userId: response.data.userId,
      email: response.data.email,
      firstName: response.data.firstName,
      lastName: response.data.lastName,
      userRole: response.data.userRole
    }
    localStorage.setItem('token', response.data.token)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  const register = async (userData) => {
    const response = await authApi.register(userData)
    token.value = response.data.token
    user.value = {
      userId: response.data.userId,
      email: response.data.email,
      firstName: response.data.firstName,
      lastName: response.data.lastName,
      userRole: response.data.userRole
    }
    localStorage.setItem('token', response.data.token)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token,
    user,
    isAuthenticated,
    login,
    register,
    logout
  }
})
