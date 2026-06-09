import request from './request'

/**
 * 用户登录
 * @param {Object} data - { username, password }
 */
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'POST',
    data
  })
}

/**
 * 用户注册
 * @param {Object} data - { username, password, realName, email, phone }
 */
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'POST',
    data
  })
}
