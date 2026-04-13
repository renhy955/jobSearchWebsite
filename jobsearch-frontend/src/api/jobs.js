import request from './request'

export const searchJobs = (params) => {
  return request.get('/jobs/search', { params })
}

export const getJobDetail = (id) => {
  return request.get(`/jobs/${id}`)
}

export const getLatestJobs = (limit = 10) => {
  return request.get('/jobs/latest', { params: { limit } })
}

export const getHotJobs = (limit = 10) => {
  return request.get('/jobs/hot', { params: { limit } })
}

// 雇主接口
export const createJob = (data) => {
  return request.post('/employer/jobs', data)
}

export const updateJob = (id, data) => {
  return request.put(`/employer/jobs/${id}`, data)
}

export const deleteJob = (id) => {
  return request.delete(`/employer/jobs/${id}`)
}

export const getEmployerJobs = (params) => {
  return request.get('/employer/jobs', { params })
}

// 管理员接口
export const getAllJobs = (params) => {
  return request.get('/admin/jobs', { params })
}
