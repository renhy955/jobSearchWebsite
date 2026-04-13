import api from './axios'

export default {
  apply(data) {
    return api.post('/applications', data)
  },
  getUserApplications(userId, params) {
    return api.get(`/applications/user/${userId}`, { params })
  },
  getJobApplications(jobId) {
    return api.get(`/applications/job/${jobId}`)
  },
  getById(id) {
    return api.get(`/applications/${id}`)
  },
  updateStatus(id, status) {
    return api.patch(`/applications/${id}/status?status=${status}`)
  },
  checkApplied(jobId, userId) {
    return api.get(`/applications/check/${jobId}/${userId}`)
  }
}
