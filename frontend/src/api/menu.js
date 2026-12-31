import request from '@/utils/request'

export function getUserMenus() {
    return request({
        url: '/admin/menu/user',
        method: 'get'
    })
}
