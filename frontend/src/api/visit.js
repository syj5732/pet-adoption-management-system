import request from '@/utils/request'

export function getTodoVisitList(params) {
    return request({
        url: '/visit/admin/todo',
        method: 'get',
        params
    })
}

export function submitVisitRecord(data) {
    return request({
        url: '/visit/admin',
        method: 'post',
        data
    })
}

export function getVisitPage(params) {
    return request({
        url: '/visit/admin/page',
        method: 'get',
        params
    })
}

// 🌟 新增：解决紧急干预任务
export function resolveEmergencyTask(visitId) {
    return request({
        url: `/visit/admin/resolve-emergency/${visitId}`,
        method: 'post'
    })
}
