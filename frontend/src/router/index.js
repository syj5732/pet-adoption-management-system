// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { getUserInfo } from '@/api/user'

const routes = [
  {
    path: '/',
    redirect: '/login' // 默认去登录
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue') // 对应你本地的 Login.vue
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('../views/admin/Layout.vue'), // 对应你刚才发我的老版管综后台
    redirect: '/admin/pet',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'pet',
        name: 'PetManage',
        component: () => import('../views/admin/PetManage.vue')
      },
      {
        path: 'audit',
        name: 'AdoptAudit',
        component: () => import('../views/admin/AdoptAudit.vue')
      },
      {
        path: 'visit',
        name: 'VisitManage',
        component: () => import('../views/admin/VisitManage.vue')
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('../views/admin/UserManage.vue')
      },
      {
        path: 'news',
        name: 'SysNews',
        component: () => import('../views/admin/SysNews.vue')
      },
      {
        path: 'log',
        name: 'SysLog',
        component: () => import('../views/admin/SysLog.vue')
      }
    ]
  },
  {
    path: '/front',
    name: 'FrontLayout',
    component: () => import('../views/front/FrontLayout.vue'), // 🌟 修复组长的引入报错！直接用相对路径指向你的大外壳
    redirect: '/front/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/front/Home.vue')
      },
      {
        path: 'library',
        name: 'PetLibrary',
        component: () => import('../views/front/PetLibrary.vue')
      },
      {
        path: 'news',
        name: 'NewsList',
        component: () => import('../views/front/NewsList.vue')
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('../views/front/About.vue')
      },
      {
        path: 'dashboard',
        name: 'UserDashboard',
        component: () => import('../views/front/UserDashboard.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

let hasCheckedAuth = false
let authValid = false
let currentUserRole = null // 🌟 记录当前用户角色

router.beforeEach(async (to, from) => {
  if (!to.matched.some(record => record.meta.requiresAuth)) {
    return true
  }

  const token = localStorage.getItem('token')
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 🌟 核心修复：如果是后台管理路径，必须校验是否为管理员角色
  if (to.path.startsWith('/admin')) {
    if (!hasCheckedAuth || !authValid) {
      try {
        const res = await getUserInfo()
        authValid = true
        hasCheckedAuth = true
        currentUserRole = res.data.roleKey // 获取角色标识
      } catch (error) {
        localStorage.removeItem('token')
        authValid = false
        hasCheckedAuth = true
        return { path: '/login', query: { redirect: to.fullPath } }
      }
    }

    // 只有 super_admin (1) 或 admin (2) 才能进入后台
    if (currentUserRole !== 'super_admin' && currentUserRole !== 'admin' &&
        currentUserRole !== '1' && currentUserRole !== '2') {
      console.warn(`用户 ${currentUserRole} 尝试非法访问后台管理页面，已拦截`)
      return { path: '/front/home' } // 强制踢回前台首页
    }
  }

  return true
})

export default router
