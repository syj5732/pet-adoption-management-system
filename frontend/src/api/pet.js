import request from '@/utils/request'

/**
 * 获取宠物分页列表（前台/后台）
 */
export function getPetPage(params) {
    return request({
        url: '/pet/page',
        method: 'get',
        params
    })
}

/**
 * 新增宠物
 */
export function addPet(data) {
    return request({
        url: '/pet/add',
        method: 'post',
        data
    })
}

/**
 * 更新宠物
 */
export function updatePet(data) {
    return request({
        url: '/pet/update',
        method: 'put',
        data
    })
}

/**
 * 删除宠物
 */
export function deletePet(petId) {
    return request({
        url: `/pet/delete/${petId}`,
        method: 'delete'
    })
}
