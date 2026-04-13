import api from './axios'

export default {
  getById(id) {
    return api.get(`/users/${id}`)
  },
  update(id, data) {
    return api.put(`/users/${id}`, data)
  },
  getAll(params) {
    return api.get('/users', { params })
  },
  delete(id) {
    return api.delete(`/users/${id}`)
  },
  toggleActive(id) {
    return api.patch(`/users/${id}/toggle-active`)
  },
  getCount() {
    return api.get('/users/count')
  }
}
