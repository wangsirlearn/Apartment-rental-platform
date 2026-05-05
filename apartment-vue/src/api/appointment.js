import request from './index'

export function getMyAppointments() {
  return request.get('/appointments')
}

export function createAppointment(data) {
  return request.post('/appointments', data)
}

export function cancelAppointment(id) {
  return request.delete(`/appointments/${id}`)
}

export function getAppointments(params) {
  return request.get('/admin/appointments', { params })
}

export function confirmAppointment(id) {
  return request.put(`/admin/appointments/${id}/confirm`)
}

export function completeAppointment(id) {
  return request.put(`/admin/appointments/${id}/complete`)
}

export function rejectAppointment(id) {
  return request.put(`/admin/appointments/${id}/reject`)
}