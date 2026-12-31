import request from '@/utils/request'

export function getBannerList() {
    return request({
        url: '/banner/list',
        method: 'get'
    })
}

export function getBannerPage(params) {
    return request({
        url: '/banner/admin/page',
        method: 'get',
        params
    })
}

export function createBanner(data) {
    return request({
        url: '/banner/admin',
        method: 'post',
        data
    })
}

export function getBannerById(id) {
    return request({
        url: `/banner/admin/${id}`,
        method: 'get'
    })
}
