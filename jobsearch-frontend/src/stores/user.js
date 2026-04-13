import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const userInfo = computed(() => user.value)
  const userRole = computed(() => user.value?.role || '')
  const isJobSeeker = computed(() => user.value?.role === 'JOB_SEEKER')
  const isEmployer = computed(() => user.value?.role === 'EMPLOYER')
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  // Actions
  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (userData) => {
    user.value = userData
    localStorage.setItem('user', JSON.stringify(userData))
  }

  const login = async (credentials) => {
    const response = await loginApi(credentials)
    const { token: newToken, user: userData } = response.data
    setToken(newToken)
    setUser(userData)
    return response
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const fetchUserInfo = async () => {
    try {
      const response = await getCurrentUser()
      setUser(response.data)
      return response.data
    } catch (error) {
      logout()
      throw error
    }
  }

  return {
    token,
    user,
    isLoggedIn,
    userInfo,
    userRole,
    isJobSeeker,
    isEmployer,
    isAdmin,
    login,
    logout,
    setToken,
    setUser,
    fetchUserInfo
  }
})
