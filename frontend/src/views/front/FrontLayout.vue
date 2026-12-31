<template>
  <div class="front-layout">
    <header class="front-navbar">
      <div class="navbar-logo">🐾 流浪动物爱心领养平台</div>

      <div class="navbar-menu">
        <span :class="{ active: currentTab === 'home' }" @click="navigate('home')">平台首页</span>
        <span :class="{ active: currentTab === 'library' }" @click="navigate('library')">领养中心</span>
        <span :class="{ active: currentTab === 'news' }" @click="navigate('news')">通知资讯</span>
        <span :class="{ active: currentTab === 'about' }" @click="navigate('about')">关于我们</span>
        <span :class="{ active: currentTab === 'dashboard' }" @click="navigate('dashboard')" class="menu-dashboard">
          👤 我的申请看板
        </span>

        <el-button type="danger" link icon="SwitchButton" class="logout-btn" @click="handleUserLogout">
          退出登录
        </el-button>
      </div>
    </header>

    <main class="front-main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { logout as apiLogout } from '@/api/user'

import { onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'

const currentTab = ref('home')
const router = useRouter()
const route = useRoute()

const navigate = (tab) => {
  currentTab.value = tab
  router.push(`/front/${tab}`).catch(() => { })
}

onMounted(() => {
  const seg = route.path.split('/').pop()
  if (['home', 'library', 'news', 'about', 'dashboard'].includes(seg)) {
    currentTab.value = seg
  }
})

watch(() => route.path, (p) => {
  const seg = p.split('/').pop()
  if (['home', 'library', 'news', 'about', 'dashboard'].includes(seg)) {
    currentTab.value = seg
  }
})

// 🌟 核心新增：前台用户本地销毁 Token 并退出的完美逻辑
const handleUserLogout = () => {
  ElMessageBox.confirm('您确定要退出当前账号，返回登录主页吗？', '提示', {
    confirmButtonText: '确定退出',
    cancelButtonText: '点错了',
    type: 'warning',
  }).then(async () => {
    try {
      await apiLogout()
    } catch (error) {
      console.error('退出登录接口调用失败:', error)
    }

    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('nickname')
    localStorage.removeItem('userInfo')

    ElMessage.success('已安全退出登录~')
    router.push('/login')
  }).catch(() => {
    // 点击取消则什么都不做
  })
}
</script>

<style scoped>
.front-layout {
  min-height: 100vh;
  background-color: #f7f9fc;
}

.front-navbar {
  height: 65px;
  background-color: #ffffff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.navbar-logo {
  font-size: 18px;
  font-weight: bold;
  color: #ff9800;
  letter-spacing: 0.5px;
}

.navbar-menu {
  display: flex;
  gap: 25px;
  align-items: center;
}

.navbar-menu span {
  font-size: 15px;
  color: #606266;
  cursor: pointer;
  transition: color 0.2s;
  padding: 5px 0;
  font-weight: 500;
}

.navbar-menu span:hover {
  color: #ff9800;
}

.navbar-menu span.active {
  color: #ff9800;
  border-bottom: 2px solid #ff9800;
  font-weight: bold;
}

/* 看板标签的特殊颜色 */
.navbar-menu .menu-dashboard {
  color: #409eff;
}

.navbar-menu .menu-dashboard:hover {
  color: #66b1ff;
}

.navbar-menu .menu-dashboard.active {
  color: #409eff;
  border-bottom: 2px solid #409eff;
}

/* 🌟 退出登录按钮的小样式：加点间距和变大字体 */
.logout-btn {
  margin-left: 20px;
  font-size: 15px;
  font-weight: bold;
}

.front-main-content {
  padding: 30px 20px;
}
</style>
