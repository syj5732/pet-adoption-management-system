import request from '@/utils/request'

// 🌟 后台管理接口

/**
 * 分页查询资讯公告列表（管理员）
 */
export function getNewsPage(params) {
    return request({
        url: '/news/admin/page',
        method: 'get',
        params
    })
}

/**
 * 新增资讯/公告（管理员）
 */
export function createNews(data) {
    return request({
        url: '/news/admin',
        method: 'post',
        data
    })
}

/**
 * 编辑资讯/公告（管理员）
 */
export function updateNews(data) {
    return request({
        url: '/news/admin',
        method: 'put',
        data
    })
}

/**
 * 逻辑删除资讯/公告（管理员）
 */
export function deleteNews(newsId) {
    return request({
        url: `/news/admin/${newsId}`,
        method: 'delete'
    })
}

/**
 * 根据ID查询资讯详情（管理员）
 */
export function getNewsAdminById(newsId) {
    return request({
        url: `/news/admin/${newsId}`,
        method: 'get'
    })
}

// 🌟 前台公开接口

/**
 * 根据ID查询资讯详情（公开访问）
 */
export function getNewsById(newsId) {
    return request({
        url: `/news/${newsId}`,
        method: 'get'
    })
}
