/**
 * 房源相关API接口
 * 对应后端接口：/api/rooms
 * 
 * 接口说明：
 * - getRooms - 获取房源列表（支持筛选、排序、分页）
 * - getRoomDetail - 获取房源详情
 * - getRecommendRooms - 获取推荐房源
 * - addFavorite - 添加收藏
 * - removeFavorite - 取消收藏
 * 
 * @author Pas
 * @date 2023-01
 */

import request from './index'

/**
 * 获取房源列表
 * @param {Object} params - 请求参数
 * @param {number} params.apartmentId - 公寓ID（区域筛选）
 * @param {number} params.minRent - 最低租金
 * @param {number} params.maxRent - 最高租金
 * @param {string} params.roomType - 户型筛选
 * @param {string} params.keyword - 关键词搜索
 * @param {string} params.sortField - 排序字段（rent/area）
 * @param {string} params.sortOrder - 排序方式（asc/desc）
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页数量
 * @returns {Promise} 返回分页后的房源列表
 */
export function getRooms(params) {
  return request.get('/rooms', { params })
}

/**
 * 获取房源列表（别名）
 * @see getRooms
 */
export function getRoomList(params) {
  return request.get('/rooms', { params })
}

/**
 * 获取房源详情
 * @param {number} id - 房源ID
 * @returns {Promise} 返回房源详情
 */
export function getRoomDetail(id) {
  return request.get(`/rooms/${id}`)
}

/**
 * 获取推荐房源
 * @param {number} limit - 推荐数量，默认6
 * @returns {Promise} 返回推荐房源列表
 */
export function getRecommendRooms(limit = 6) {
  return request.get('/rooms/recommend', { params: { limit } })
}

/**
 * 添加收藏
 * @param {number} roomId - 房源ID
 * @returns {Promise} 返回操作结果
 */
export function addFavorite(roomId) {
  return request.post(`/rooms/${roomId}/favorite`)
}

/**
 * 取消收藏
 * @param {number} roomId - 房源ID
 * @returns {Promise} 返回操作结果
 */
export function removeFavorite(roomId) {
  return request.delete(`/rooms/${roomId}/favorite`)
}