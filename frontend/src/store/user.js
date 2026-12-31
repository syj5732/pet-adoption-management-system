import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { logout as apiLogout } from '@/api/user'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  // 1. 初始化状态：安全地从 localStorage 读取
  const getTokenFromStorage = () => localStorage.getItem('token') || ''
  const getUserInfoFromStorage = () => {
    const info = localStorage.getItem('userInfo')
    return info ? JSON.parse(info) : {}
  }

  const token = ref(getTokenFromStorage())
  const userInfo = ref(getUserInfoFromStorage())

  // 2. 计算属性：判断是否已登录
  const isLoggedIn = computed(() => !!token.value)

  // 3. Actions: 设置 Token
  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  // 4. Actions: 设置用户信息
  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  // 5. Actions: 退出登录
  const handleLogout = async () => {
    try {
      await apiLogout() // 调用后端接口
    } catch (error) {
      console.error('退出登录接口调用失败:', error)
    } finally {
      // 无论接口成功与否，都清除本地状态
      setToken('')
      setUserInfo({})
      // 跳转到登录页
      router.push('/login')
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setToken,
    setUserInfo,
    handleLogout
  }
})
