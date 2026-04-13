import api from './axios'

export default {
  getAll(params) {
    return api.get('/jobs', { params })
  },
  search(params) {
    return api.get('/jobs/search', { params })
  },
  getById(id) {
    return api.get(`/jobs/${id}`)
  },
  create(data) {
    return api.post('/jobs', data)
  },
  update(id, data) {
    return api.put(`/jobs/${id}`, data)
  },
  delete(id) {
    return api.delete(`/jobs/${id}`)
  },
  getByCompanyId(companyId) {
    return api.get(`/jobs/company/${companyId}`)
  },
  getIndustries() {
    return api.get('/jobs/filters/industries')
  },
  getLocations() {
    return api.get('/jobs/filters/locations')
  }
}
