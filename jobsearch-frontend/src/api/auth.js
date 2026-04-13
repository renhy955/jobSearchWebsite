import request from './request'

export const register = (data) => {
  return request.post('/auth/register', data)
}

export const login = (data) => {
  return request.post('/auth/login', data)
}

export const getCurrentUser = () => {
  return request.get('/users/me')
}

export const updateUser = (data) => {
  return request.put('/users/me', data)
}

export const changePassword = (data) => {
  return request.put('/users/me/password', data)
}
