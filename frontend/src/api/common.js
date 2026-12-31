import request from '@/utils/request'

/**
 * 文件上传
 * @param {File} file - 要上传的文件对象
 * @returns {Promise} 返回文件名
 */
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/common/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
