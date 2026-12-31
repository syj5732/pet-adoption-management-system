import request from '@/utils/request'

export function getLogPage(params) {
    return request({
        url: '/admin/log/page',
        method: 'get',
        params
    })
}

export function deleteSysLog(logId) {
    return request({
        url: `/admin/log/delete/${logId}`,
        method: 'delete'
    })
}

export function getSysLogPage(params) {
    return getLogPage(params)
}
