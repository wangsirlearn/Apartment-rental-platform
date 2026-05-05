import request from './index'

export function getMyFavorites() {
  return request.get('/favorites')
}

export function addFavorite(roomId) {
  return request.post(`/favorites/${roomId}`)
}

export function removeFavorite(roomId) {
  return request.delete(`/favorites/${roomId}`)
}

export function checkFavorite(roomId) {
  return request.get(`/favorites/${roomId}/check`)
}