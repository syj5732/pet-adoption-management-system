<template>
  <div class="admin-layout">
    <div class="sidebar">
      <div class="sidebar-brand">🐾 流浪动物管综后台</div>
      <el-menu :default-active="activeMenu" background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF"
        style="border: none;" @select="handleMenuSelect">
        <template v-for="menu in menuList" :key="menu.menuId">
          <!-- 目录类型 (M) -->
          <el-sub-menu v-if="menu.menuType === 'M'" :index="String(menu.menuId)">
            <template #title>
              <el-icon v-if="menu.icon"><component :is="getIconComponent(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item v-for="child in menu.children" :key="child.menuId" :index="String(child.menuId)">
              <el-icon v-if="child.icon"><component :is="getIconComponent(child.icon)" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <!-- 菜单类型 (C) -->
          <el-menu-item v-else-if="menu.menuType === 'C'" :index="String(menu.menuId)">
            <el-icon v-if="menu.icon"><component :is="getIconComponent(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>

    <div class="main-container">
      <header class="navbar">
        <div class="breadcrumb">当前工作台 / {{ currentMenuTitle }}</div>
        <div class="user-area">
          <span class="user-nickname">欢迎您，{{ currentUserInfo.nickname || '管理员' }}</span>
          <el-button type="primary" size="small" icon="Edit" @click="openEditDialog">编辑资料</el-button>
          <el-button type="danger" size="small" plain icon="SwitchButton" @click="handleLogout">退出登录</el-button>
        </div>
      </header>

      <main class="content-view">
        <component :is="currentComponent" />
      </main>
    </div>

    <!-- 🌟 编辑个人信息对话框 -->
    <el-dialog v-model="editDialogVisible" title="📝 编辑个人资料" width="500px" destroy-on-close>
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.sex">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="0">女</el-radio>
            <el-radio :label="2">保密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-divider />
        <el-form-item label="修改密码">
          <el-checkbox v-model="changePassword">我要修改密码</el-checkbox>
        </el-form-item>
        <el-form-item v-if="changePassword" label="旧密码" required>
          <el-input v-model="editForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
        </el-form-item>
        <el-form-item v-if="changePassword" label="新密码" required>
          <el-input v-model="editForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitEdit" :loading="submitLoading">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { logout as apiLogout, getUserInfo, updateSelfInfo } from '@/api/user'
import { getUserMenus } from '@/api/menu'

// 🌟 导入所有可能的业务组件
import PetManage from './PetManage.vue'
import AdoptAudit from './AdoptAudit.vue'
import VisitManage from './VisitManage.vue'
import UserManage from './UserManage.vue'
import SysNews from './SysNews.vue'
import SysLog from './SysLog.vue'

const activeMenu = ref('')
const currentMenuTitle = ref('工作台')
const router = useRouter()
const menuList = ref([])

// 🌟 当前用户信息
const currentUserInfo = reactive({
  nickname: '',
  phone: '',
  email: '',
  sex: 2
})

// 🌟 编辑对话框
const editDialogVisible = ref(false)
const submitLoading = ref(false)
const changePassword = ref(false) // 🌟 是否修改密码
const editForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  sex: 2,
  oldPassword: '',  // 🌟 旧密码
  newPassword: ''   // 🌟 新密码
})

// 🌟 建立 path 到组件的映射关系
const componentMap = {
  '/admin/pet': PetManage,
  '/admin/adopt': AdoptAudit,
  '/admin/visit': VisitManage,
  '/admin/user': UserManage,
  '/admin/news': SysNews,
  '/admin/log': SysLog
}

// 🌟 根据当前选中的菜单 ID 动态计算要渲染的组件
const currentComponent = computed(() => {
  const menu = findMenuById(menuList.value, activeMenu.value)
  if (menu && menu.path) {
    return componentMap[menu.path] || null
  }
  return null
})

// 🌟 获取菜单数据
const fetchMenus = async () => {
  try {
    const res = await getUserMenus()
    if (res.code === 200) {
      menuList.value = res.data
      // 默认选中第一个菜单
      if (menuList.value.length > 0) {
        const firstMenu = menuList.value[0]
        activeMenu.value = String(firstMenu.menuId)
        currentMenuTitle.value = firstMenu.menuName
      }
    }
  } catch (error) {
    console.error('获取菜单失败：', error)
  }
}

// 🌟 获取当前用户信息
const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      Object.assign(currentUserInfo, res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败：', error)
  }
}

// 🌟 打开编辑对话框
const openEditDialog = () => {
  // 复制当前用户信息到表单
  editForm.nickname = currentUserInfo.nickname || ''
  editForm.phone = currentUserInfo.phone || ''
  editForm.email = currentUserInfo.email || ''
  editForm.sex = currentUserInfo.sex ?? 2
  editForm.oldPassword = ''
  editForm.newPassword = ''
  changePassword.value = false
  editDialogVisible.value = true
}

// 🌟 提交编辑
const submitEdit = async () => {
  // 🌟 验证密码修改
  if (changePassword.value) {
    if (!editForm.oldPassword) {
      ElMessage.warning('请输入旧密码')
      return
    }
    if (!editForm.newPassword) {
      ElMessage.warning('请输入新密码')
      return
    }
    if (editForm.newPassword.length < 6) {
      ElMessage.warning('新密码长度不能少于6位')
      return
    }
  }

  submitLoading.value = true
  try {
    const res = await updateSelfInfo(editForm)
    if (res.code === 200) {
      ElMessage.success('个人信息修改成功！')
      editDialogVisible.value = false
      // 重新获取用户信息
      await fetchUserInfo()
      // 更新 localStorage 中的昵称
      localStorage.setItem('nickname', editForm.nickname)
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (error) {
    console.error('修改个人信息出错：', error)
    ElMessage.error('修改失败，请检查后端服务')
  } finally {
    submitLoading.value = false
  }
}

// 🌟 辅助方法：根据 ID 查找菜单对象
const findMenuById = (menus, id) => {
  for (const menu of menus) {
    if (String(menu.menuId) === id) return menu
    if (menu.children) {
      const found = findMenuById(menu.children, id)
      if (found) return found
    }
  }
  return null
}

// 🌟 辅助方法：获取图标组件
const getIconComponent = (iconName) => {
  // 这里可以根据实际使用的图标库进行映射，例如 Element Plus 的图标
  // 简单起见，如果 iconName 是 'Dog'，则返回对应的组件名
  return iconName || 'Document'
}

const handleMenuSelect = (index) => {
  activeMenu.value = index
  const menu = findMenuById(menuList.value, index)
  if (menu) {
    currentMenuTitle.value = menu.menuName
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchMenus()
})

const handleLogout = () => {
  ElMessageBox.confirm('您确定要安全退出流浪动物领养系统吗？', '提示', {
    confirmButtonText: '退出', cancelButtonText: '取消', type: 'warning'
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

    ElMessage.success('凭证已销毁，成功退出！')
    router.push('/login')
  }).catch(() => { })
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

.sidebar {
  width: 240px;
  background-color: #304156;
  height: 100%;
}

.sidebar-brand {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background-color: #2b3a4d;
  letter-spacing: 1px;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f0f2f5;
  overflow: hidden;
}

.navbar {
  height: 60px;
  background: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, .08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  z-index: 10;
}

.breadcrumb {
  color: #606266;
  font-size: 14px;
}

.user-area {
  display: flex;
  align-items: center;
}

.user-nickname {
  margin-right: 15px;
  font-size: 14px;
  color: #303133;
}

.content-view {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>
