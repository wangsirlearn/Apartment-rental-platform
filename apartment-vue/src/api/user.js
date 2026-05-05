import request from './index'

export function sendSmsCode(phone) {
  return request.post('/sms/send', { phone })
}

export function login(phone, code, password) {
  return request.post('/auth/login', { phone, code, password })
}

export function getUserInfo() {
  return request.get('/users/info')
}

export function updateUserInfo(data) {
  return request.put('/users/info', data)
}

export function getUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(userId, status) {
  return request.put(`/admin/users/${userId}/status`, { status })
}