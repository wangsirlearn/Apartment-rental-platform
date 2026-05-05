import request from './index'

export function getMyHistory(params) {
  return request.get('/history', { params })
}

export function addHistory(roomId) {
  return request.post(`/history/${roomId}`)
}

export function clearHistory() {
  return request.delete('/history/clear')
}

export function removeHistory(roomId) {
  return request.delete(`/history/${roomId}`)
}