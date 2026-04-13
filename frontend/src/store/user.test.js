import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/store/user'

vi.mock('@/api', () => ({
  authApi: {
    login: vi.fn(),
    register: vi.fn(),
    getCurrentUser: vi.fn()
  },
  userApi: {
    updateProfile: vi.fn()
  }
}))

describe('User Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('initializes with default values', () => {
    const store = useUserStore()
    
    expect(store.user).toBeNull()
    expect(store.token).toBeNull()
    expect(store.isLoggedIn).toBe(false)
  })

  it('sets auth data correctly', () => {
    const store = useUserStore()
    const mockData = {
      token: 'test-jwt-token',
      user: {
        id: 1,
        username: 'testuser',
        email: 'test@example.com',
        role: 'JOB_SEEKER'
      }
    }
    
    store.setAuth(mockData)
    
    expect(store.user).toEqual(mockData.user)
    expect(store.token).toBe(mockData.token)
    expect(store.isLoggedIn).toBe(true)
    expect(localStorage.getItem('token')).toBe(mockData.token)
  })

  it('clears user data on logout', () => {
    const store = useUserStore()
    
    store.setAuth({
      token: 'test-token',
      user: { id: 1, username: 'testuser' }
    })
    
    store.logout()
    
    expect(store.user).toBeNull()
    expect(store.token).toBeNull()
    expect(store.isLoggedIn).toBe(false)
    expect(localStorage.getItem('token')).toBeNull()
  })

  it('checks if user is employer', () => {
    const store = useUserStore()
    
    store.setAuth({ token: 't', user: { id: 1, role: 'EMPLOYER' } })
    expect(store.isEmployer).toBe(true)
    
    store.setAuth({ token: 't', user: { id: 2, role: 'JOB_SEEKER' } })
    expect(store.isEmployer).toBe(false)
  })

  it('checks if user is admin', () => {
    const store = useUserStore()
    
    store.setAuth({ token: 't', user: { id: 1, role: 'ADMIN' } })
    expect(store.isAdmin).toBe(true)
    
    store.setAuth({ token: 't', user: { id: 2, role: 'JOB_SEEKER' } })
    expect(store.isAdmin).toBe(false)
  })

  it('computes user initials correctly', () => {
    const store = useUserStore()
    
    store.setAuth({ token: 't', user: { firstName: 'John', lastName: 'Doe' } })
    expect(store.userInitials).toBe('JD')
    
    store.setAuth({ token: 't', user: { username: 'testuser' } })
    expect(store.userInitials).toBe('T')
    
    store.logout()
    expect(store.userInitials).toBe('?')
  })

  it('initializes from localStorage', () => {
    localStorage.setItem('token', 'saved-token')
    localStorage.setItem('user', JSON.stringify({ id: 1, username: 'saved' }))
    
    const store = useUserStore()
    
    expect(store.token).toBe('saved-token')
    expect(store.user.username).toBe('saved')
  })
})
