import request from '@/utils/request'

/**
 * 用户登录
 * @param {Object} data - 登录信息
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @returns {Promise} 返回 token 和用户基本信息
 */
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

/**
 * 用户注册
 * @param {Object} data - 注册信息
 * @param {string} data.username - 用户名
 * @param {string} data.password - 密码
 * @param {string} data.nickname - 昵称
 * @param {string} data.phone - 手机号（可选）
 * @param {string} data.email - 邮箱（可选）
 * @returns {Promise} 返回注册结果
 */
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

/**
 * 获取当前用户信息
 * @returns {Promise} 返回用户详细信息
 */
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

/**
 * 更新用户信息
 * @param {Object} data - 用户信息
 * @returns {Promise} 返回更新结果
 */
export function updateUserInfo(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data
  })
}

/**
 * 修改当前用户自己的信息（昵称、电话、邮箱等）
 * @param {Object} data - 用户信息
 * @returns {Promise} 返回更新结果
 */
export function updateSelfInfo(data) {
  return request({
    url: '/user/updateSelf',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 * @param {Object} data - 密码信息
 * @param {string} data.oldPassword - 旧密码
 * @param {string} data.newPassword - 新密码
 * @returns {Promise} 返回修改结果
 */
export function changePassword(data) {
  return request({
    url: '/user/changePassword',
    method: 'post',
    data
  })
}

/**
 * 退出登录
 * @returns {Promise} 返回退出结果
 */
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

/**
 * 获取用户分页列表
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页数量
 * @param {string} params.username - 用户名（模糊查询，可选）
 * @returns {Promise} 返回分页用户列表
 */
export function getUserPage(params) {
  return request({
    url: '/user/page',
    method: 'get',
    params
  })
}

/**
 * 修改用户状态
 * @param {Object} params - 状态参数
 * @param {number} params.userId - 用户ID
 * @param {number} params.status - 用户状态（0=正常，1=禁用，2=黑名单）
 * @returns {Promise} 返回修改结果
 */
export function updateUserStatus(params) {
  return request({
    url: '/user/status',
    method: 'put',
    params
  })
}

/**
 * 创建管理员账号（仅限超级管理员）
 * @param {Object} data - 管理员信息
 * @returns {Promise} 返回创建结果
 */
export function createAdmin(data) {
  return request({
    url: '/user/createAdmin',
    method: 'post',
    data
  })
}
