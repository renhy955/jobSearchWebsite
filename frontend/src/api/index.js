import api from '@/utils/request'

export const authApi = {
  login(data) {
    return api.post('/auth/login', data)
  },
  
  register(data) {
    return api.post('/auth/register', data)
  },
  
  getCurrentUser() {
    return api.get('/auth/me')
  }
}

export const userApi = {
  getProfile() {
    return api.get('/users/me')
  },
  
  updateProfile(data) {
    return api.put('/users/me', data)
  },
  
  updateSkills(skillIds) {
    return api.put('/users/me/skills', skillIds)
  },
  
  changePassword(data) {
    return api.put('/users/me/password', data)
  },
  
  getUserById(id) {
    return api.get(`/users/${id}`)
  },
  
  getAllUsers(params) {
    return api.get('/users', { params })
  },
  
  updateUserStatus(id, status) {
    return api.put(`/users/${id}/status`, null, { params: { status } })
  }
}

export const jobApi = {
  create(data) {
    return api.post('/jobs', data)
  },
  
  update(id, data) {
    return api.put(`/jobs/${id}`, data)
  },
  
  delete(id) {
    return api.delete(`/jobs/${id}`)
  },
  
  getById(id) {
    return api.get(`/jobs/public/${id}`)
  },
  
  search(data) {
    return api.post('/jobs/public/search', data)
  },
  
  getFeatured() {
    return api.get('/jobs/public/featured')
  },
  
  getUrgent() {
    return api.get('/jobs/public/urgent')
  },
  
  getByCompany(companyId, params) {
    return api.get(`/jobs/company/${companyId}`, { params })
  },
  
  getLocations() {
    return api.get('/jobs/public/locations')
  },
  
  getJobTypes() {
    return api.get('/jobs/public/types')
  },
  
  getExperienceLevels() {
    return api.get('/jobs/public/experience-levels')
  },
  
  updateStatus(id, status) {
    return api.put(`/jobs/${id}/status`, null, { params: { status } })
  }
}

export const companyApi = {
  create(data) {
    return api.post('/companies', data)
  },
  
  update(id, data) {
    return api.put(`/companies/${id}`, data)
  },
  
  getById(id) {
    return api.get(`/companies/public/${id}`)
  },
  
  getMyCompany() {
    return api.get('/companies/me')
  },
  
  getAll(params) {
    return api.get('/companies/public', { params })
  },
  
  search(keyword) {
    return api.get('/companies/public/search', { params: { keyword } })
  },
  
  getIndustries() {
    return api.get('/companies/public/industries')
  },
  
  verify(id) {
    return api.put(`/companies/${id}/verify`)
  }
}

export const applicationApi = {
  apply(data) {
    return api.post('/applications', data)
  },
  
  updateStatus(id, status, notes) {
    return api.put(`/applications/${id}/status`, null, { params: { status, notes } })
  },
  
  withdraw(id) {
    return api.put(`/applications/${id}/withdraw`)
  },
  
  getById(id) {
    return api.get(`/applications/${id}`)
  },
  
  getMyApplications(params) {
    return api.get('/applications/my', { params })
  },
  
  getByJob(jobId, params) {
    return api.get(`/applications/job/${jobId}`, { params })
  },
  
  getByCompany(companyId, params) {
    return api.get(`/applications/company/${companyId}`, { params })
  },
  
  hasApplied(jobId) {
    return api.get(`/applications/check/${jobId}`)
  }
}

export const savedJobApi = {
  save(jobId) {
    return api.post(`/saved-jobs/${jobId}`)
  },
  
  unsave(jobId) {
    return api.delete(`/saved-jobs/${jobId}`)
  },
  
  isSaved(jobId) {
    return api.get(`/saved-jobs/check/${jobId}`)
  },
  
  getSavedJobs(params) {
    return api.get('/saved-jobs', { params })
  }
}

export const commonApi = {
  getAllSkills() {
    return api.get('/skills')
  },
  
  searchSkills(keyword) {
    return api.get('/skills/search', { params: { keyword } })
  },
  
  getSkillCategories() {
    return api.get('/skills/categories')
  },
  
  createSkill(data) {
    return api.post('/skills', data)
  },
  
  getAllCategories() {
    return api.get('/categories')
  },
  
  getRootCategories() {
    return api.get('/categories/root')
  },
  
  getSubCategories(parentId) {
    return api.get(`/categories/${parentId}/children`)
  },
  
  createCategory(data) {
    return api.post('/categories', data)
  }
}
