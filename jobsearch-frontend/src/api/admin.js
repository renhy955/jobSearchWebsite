import request from './request'

// 获取统计数据
export const getAdminStats = () => {
  return request({
    url: '/admin/stats',
    method: 'get'
  })
}

// 用户管理
export const getUsers = (params) => {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export const createUser = (data) => {
  return request({
    url: '/admin/users',
    method: 'post',
    data
  })
}

export const updateUser = (id, data) => {
  return request({
    url: `/admin/users/${id}`,
    method: 'put',
    data
  })
}

export const toggleUserStatus = (id) => {
  return request({
    url: `/admin/users/${id}/toggle-status`,
    method: 'post'
  })
}

// 职位管理
export const getAllJobs = (params) => {
  return request({
    url: '/admin/jobs',
    method: 'get',
    params
  })
}

export const adminDeleteJob = (id) => {
  return request({
    url: `/admin/jobs/${id}`,
    method: 'delete'
  })
}

// 企业管理
export const getCompanies = (params) => {
  return request({
    url: '/admin/companies',
    method: 'get',
    params
  })
}

export const verifyCompany = (id, status) => {
  return request({
    url: `/admin/companies/${id}/verify`,
    method: 'post',
    params: { status }
  })
}

// 申请管理
export const getAllApplications = (params) => {
  return request({
    url: '/admin/applications',
    method: 'get',
    params
  })
}

// 系统设置
export const getSettings = () => {
  return request({
    url: '/admin/settings',
    method: 'get'
  })
}

export const updateSettings = (data) => {
  return request({
    url: '/admin/settings',
    method: 'put',
    data
  })
}
