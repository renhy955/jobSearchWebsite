import api from './axios'

export default {
  getStats() {
    return api.get('/admin/stats')
  },
  getUsers() {
    return api.get('/admin/users')
  },
  deleteUser(id) {
    return api.delete(`/admin/users/${id}`)
  }
}