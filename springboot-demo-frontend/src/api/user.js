import request from './request'

/**
 * 分页查询用户列表
 * @param {Object} params - { page, size, keyword }
 */
export function getUserPage(params) {
  return request({
    url: '/users/page',
    method: 'GET',
    params
  })
}

/**
 * 查询所有用户
 */
export function getAllUsers() {
  return request({
    url: '/users',
    method: 'GET'
  })
}

/**
 * 根据 ID 查询用户
 * @param {Number} id
 */
export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'GET'
  })
}

/**
 * 新增用户
 * @param {Object} data
 */
export function addUser(data) {
  return request({
    url: '/users',
    method: 'POST',
    data
  })
}

/**
 * 更新用户
 * @param {Object} data
 */
export function updateUser(data) {
  return request({
    url: '/users',
    method: 'PUT',
    data
  })
}

/**
 * 删除用户
 * @param {Number} id
 */
export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'DELETE'
  })
}

/**
 * 批量删除用户
 * @param {Array} ids
 */
export function deleteUserBatch(ids) {
  return request({
    url: '/users/batch',
    method: 'DELETE',
    data: ids
  })
}
