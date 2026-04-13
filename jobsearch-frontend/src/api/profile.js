import request from './request'

export const getJobSeekerProfile = () => {
  return request.get('/job-seeker/profile')
}

export const updateJobSeekerProfile = (data) => {
  return request.put('/job-seeker/profile', data)
}
