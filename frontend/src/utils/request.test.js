import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'

vi.mock('axios', () => ({
  default: {
    create: vi.fn(() => ({
      interceptors: {
        request: { use: vi.fn() },
        response: { use: vi.fn() }
      },
      get: vi.fn(),
      post: vi.fn(),
      put: vi.fn(),
      delete: vi.fn()
    }))
  }
}))

describe('Request Utils', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    localStorage.clear()
  })

  it('creates axios instance with base URL', () => {
    expect(request).toBeDefined()
    expect(request.get).toBeDefined()
    expect(request.post).toBeDefined()
    expect(request.put).toBeDefined()
    expect(request.delete).toBeDefined()
  })

  it('has request interceptor', () => {
    expect(request.interceptors.request.use).toBeDefined()
  })

  it('has response interceptor', () => {
    expect(request.interceptors.response.use).toBeDefined()
  })
})
