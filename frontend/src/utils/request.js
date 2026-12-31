import axios from 'axios'
import { ElMessage } from 'element-plus'
import JSONbig from 'json-bigint'

// 🌟 核心修复：使用 json-bigint 处理大数字，防止精度丢失
const JSONbigString = JSONbig({ storeAsString: true })

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 基础URL，通过vite代理转发到后端
  timeout: 5000, // 请求超时时间
  transformResponse: [
    function (data) {
      // 🌟 使用 json-bigint 解析响应数据，保持大数字为字符串
      if (typeof data === 'string') {
        try {
          return JSONbigString.parse(data)
        } catch (err) {
          console.warn('JSON 解析失败，使用默认解析:', err)
          return data
        }
      }
      return data
    }
  ]
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在发送请求之前做些什么，比如添加token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 对请求错误做些什么
    console.log(error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 对响应数据做点什么
    const res = response.data

    // 如果返回的状态码不是200，则认为是错误
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      return res
    }
  },
  error => {
    // 对响应错误做点什么
    console.log('err' + error)
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default service
