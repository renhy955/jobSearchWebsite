import request from './request'

export const getCompanyList = (params) => {
  return request.get('/jobs/companies', { params })
}

export const getCompanyDetail = (id) => {
  return request.get(`/jobs/companies/${id}`)
}

// 雇主接口
export const getEmployerProfile = () => {
  return request.get('/employer/profile')
}

export const updateEmployerProfile = (data) => {
  return request.put('/employer/profile', data)
}
