import request from '@/utils/request'

export function applyAdopt(data) {
    return request({
        url: '/adopt/apply',
        method: 'post',
        data
    })
}

export function getMyApplyList(params) {
    return request({
        url: '/adopt/myList',
        method: 'get',
        params
    })
}

export function getAdminApplyPage(params) {
    return request({
        url: '/adopt/admin/page',
        method: 'get',
        params
    })
}

export function auditAdoptApply(params) {
    return request({
        url: '/adopt/audit',
        method: 'put',
        params
    })
}
