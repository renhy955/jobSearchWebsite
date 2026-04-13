import request from './request'

// 求职者接口
export const applyJob = (data) => {
  return request.post('/job-seeker/applications', data)
}

export const getMyApplications = (params) => {
  return request.get('/job-seeker/applications', { params })
}

export const withdrawApplication = (id) => {
  return request.put(`/job-seeker/applications/${id}/withdraw`)
}

// 雇主接口
export const getReceivedApplications = (params) => {
  return request.get('/employer/applications', { params })
}

export const getJobApplications = (jobId, params) => {
  return request.get(`/employer/jobs/${jobId}/applications`, { params })
}

export const updateApplicationStatus = (id, data) => {
  return request.put(`/employer/applications/${id}/status`, data)
}
