import request from './index'

export function getMyContracts() {
  return request.get('/contracts')
}

export function createContract(data) {
  return request.post('/contracts', data)
}

export function getContractDetail(id) {
  return request.get(`/contracts/${id}`)
}

export function getContracts(params) {
  return request.get('/admin/contracts', { params })
}

export function confirmContract(id) {
  return request.put(`/admin/contracts/${id}/confirm`)
}

export function terminateContract(id) {
  return request.put(`/admin/contracts/${id}/terminate`)
}