<template>
  <div class="user-manage-container">
    <div class="search-wrapper">
      <el-form :inline="true" :model="searchForm" size="default">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名模糊查询" clearable style="width: 220px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="action-wrapper" style="margin-bottom: 15px; text-align: left; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <el-button v-if="currentUserRole === 'super_admin' || currentUserRole === '1'" type="primary" icon="Plus" @click="openAddAdminDialog">新增管理员账号</el-button>
        <el-text v-if="currentUserRole !== 'super_admin' && currentUserRole !== '1'" type="info" size="small">仅超级管理员可创建新账号</el-text>
      </div>
    </div>

    <div class="table-wrapper">
      <el-table :data="userTableData" border style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="userId" label="用户ID" width="160" align="center" />
        <el-table-column prop="username" label="用户名" width="120" align="center" />
        <el-table-column prop="nickname" label="昵称/姓名" width="120" align="center" />
        <el-table-column prop="phone" label="联系电话" width="130" align="center" />
        <el-table-column prop="email" label="电子邮箱" min-width="160" show-overflow-tooltip />

        <el-table-column prop="roleKey" label="系统角色" width="110" align="center">
          <template #default="scope">
            <el-tag :type="getRoleTagType(scope.row.roleKey)" size="small">
              {{ getRoleText(scope.row.roleKey) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="注册时间" width="180" align="center" />

        <el-table-column prop="status" label="账号状态" width="100" align="center">
          <template #default="scope">
            <el-badge :is-dot="false">
              <el-tag :type="getStatusTag(scope.row.status)" size="small">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </el-badge>
          </template>
        </el-table-column>

        <el-table-column label="账号操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button v-if="canManageUser(scope.row)" size="small" type="primary" icon="Edit"
              @click="openEditDialog(scope.row)">
              编辑
            </el-button>

            <el-button v-if="canManageUser(scope.row) && scope.row.status === 0" size="small" type="warning" icon="Lock"
              @click="changeUserStatus(scope.row, 1)">
              禁用
            </el-button>

            <el-button v-if="canManageUser(scope.row) && scope.row.status === 1"
              size="small" type="success" icon="Unlock" @click="changeUserStatus(scope.row, 0)">
              解封
            </el-button>

            <span v-if="!canManageUser(scope.row)" style="color: #999; font-size: 12px;">无权限</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrapper">
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" :total="pagination.total"
        @size-change="handleSizeChange" @current-change="handleCurrentChange" />
    </div>

    <!-- 🌟 新增管理员弹窗 -->
    <el-dialog v-model="addAdminVisible" title="新增管理员账号" width="450px" destroy-on-close>
      <el-form :model="adminForm" ref="adminFormRef" label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="adminForm.username" placeholder="请输入登录用户名" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="adminForm.password" type="password" placeholder="请输入初始密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" required>
          <el-input v-model="adminForm.nickname" placeholder="请输入真实姓名或昵称" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="adminForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="adminForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="角色权限" required>
          <el-select v-model="adminForm.roleKey" placeholder="请选择角色" style="width: 100%;">
            <el-option label="普通管理员 (ADMIN)" value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addAdminVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitAddAdmin">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 🌟 编辑用户信息弹窗 -->
    <el-dialog v-model="editUserVisible" title="✏️ 编辑用户信息" width="500px" destroy-on-close>
      <el-form :model="editUserForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="editUserForm.username" placeholder="用户名不可修改" disabled />
        </el-form-item>
        <el-form-item label="昵称" required>
          <el-input v-model="editUserForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editUserForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="editUserForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editUserForm.sex">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="0">女</el-radio>
            <el-radio :label="2">保密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editUserForm.remark" type="textarea" :rows="3" placeholder="管理员备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editUserVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitEditUser" :loading="editLoading">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserPage, updateUserStatus, getUserInfo, createAdmin, updateUserInfo } from '@/api/user'

const loading = ref(false)
const userTableData = ref([])
const currentUserRole = ref(null) // 当前用户的角色
const addAdminVisible = ref(false)

// 🌟 编辑用户相关
const editUserVisible = ref(false)
const editLoading = ref(false)
const editUserForm = reactive({
  userId: '',
  username: '',
  nickname: '',
  phone: '',
  email: '',
  sex: 2,
  remark: ''
})

// 新增管理员表单
const adminForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  email: '',
  roleKey: '2'
})

// 模糊查询所用的参数变量
const searchForm = reactive({
  username: ''
})

// 分页所需控制变量
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 获取当前用户的角色
const fetchCurrentUserRole = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      currentUserRole.value = res.data.roleKey
    }
  } catch (error) {
    console.error('获取当前用户信息失败：', error)
  }
}

// 判断是否能管理该用户
const canManageUser = (targetUser) => {
  const currentUserId = localStorage.getItem('userId')

  // 🌟 核心修复：本人不能操作自己的账号（这个检查必须在最前面！）
  if (String(targetUser.userId) === String(currentUserId)) {
    return false
  }

  // 如果是超级管理员（roleKey='super_admin' 或 '1'），可以管理所有其他用户
  if (currentUserRole.value === 'super_admin' || currentUserRole.value === '1') {
    return true
  }

  // 如果是普通管理员（roleKey='admin' 或 '2'），只能管理普通用户（roleKey='user' 或 '3'）
  if (currentUserRole.value === 'admin' || currentUserRole.value === '2') {
    // 🌟 核心修复：普通管理员绝对不能修改超级管理员
    if (targetUser.roleKey === 'super_admin' || targetUser.roleKey === '1') {
      return false
    }
    return targetUser.roleKey === 'user' || targetUser.roleKey === '3'
  }

  // 其他角色无权限
  return false
}

// 拉取后端用户分页列表数据
const fetchUserList = async () => {
  loading.value = true
  try {
    const res = await getUserPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      username: searchForm.username || undefined
    })

    if (res.code === 200) {
      let records = res.data.records || []
      // 如果是普通管理员，过滤掉其他管理员，只显示普通用户
      if (currentUserRole.value === 'admin' || currentUserRole.value === '2') {
        records = records.filter(user => user.roleKey === 'user' || user.roleKey === '3')
      }

      userTableData.value = records
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表出错：', error)
    ElMessage.error('获取用户列表失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCurrentUserRole()
  fetchUserList()
})

// 状态修改的核心按钮交互逻辑
const changeUserStatus = (row, targetStatus) => {
  // 权限检查
  if (!canManageUser(row)) {
    ElMessage.error('您没有权限管理该用户')
    return
  }

  let actionText = ''
  let confirmType = 'warning'

  if (targetStatus === 0) actionText = '解封'
  if (targetStatus === 1) actionText = '禁用'

  ElMessageBox.confirm(
    `您确定要将用户【${row.nickname}】的账号执行【${actionText}】操作吗？`,
    '账号状态调整确认',
    { confirmButtonText: '确定执行', cancelButtonText: '取消', type: confirmType }
  ).then(async () => {
    // 🌟 调试日志：打印即将发送的 userId
    console.log('🔍 前端 - 原始 row.userId:', row.userId, '类型:', typeof row.userId)
    console.log('🔍 前端 - 转换后 String(row.userId):', String(row.userId))

    try {
      const res = await updateUserStatus({
        userId: String(row.userId), // 🌟 核心修复：确保 userId 是字符串类型
        status: targetStatus
      })

      if (res.code === 200) {
        ElMessage.success(`用户【${row.nickname}】已被成功${actionText}！`)
        fetchUserList()
      } else {
        ElMessage.error(res.message || '状态修改失败')
      }
    } catch (error) {
      console.error('状态修改出错：', error)
      ElMessage.error('状态修改失败，请检查后端服务')
    }
  }).catch(() => { })
}

// 搜索栏和分页器的标准业务逻辑
const handleSearch = () => { pagination.pageNum = 1; fetchUserList(); }
const resetSearch = () => { searchForm.username = ''; pagination.pageNum = 1; fetchUserList(); }
const handleSizeChange = (val) => { pagination.pageSize = val; fetchUserList(); }
const handleCurrentChange = (val) => { pagination.pageNum = val; fetchUserList(); }

// 🌟 打开新增管理员弹窗
const openAddAdminDialog = () => {
  adminForm.username = ''
  adminForm.password = ''
  adminForm.nickname = ''
  adminForm.phone = ''
  adminForm.email = ''
  adminForm.roleKey = '2'
  addAdminVisible.value = true
}

// 🌟 提交新增管理员
const submitAddAdmin = async () => {
  if (!adminForm.username || !adminForm.password || !adminForm.nickname) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const res = await createAdmin(adminForm)
    if (res.code === 200) {
      ElMessage.success('管理员账号创建成功！')
      addAdminVisible.value = false
      fetchUserList()
    } else {
      ElMessage.error(res.message || '创建失败')
    }
  } catch (error) {
    console.error('创建管理员出错：', error)
    ElMessage.error('创建失败，请检查后端服务')
  }
}

// 🌟 打开编辑用户对话框
const openEditDialog = (row) => {
  // 权限检查
  if (!canManageUser(row)) {
    ElMessage.error('您没有权限编辑该用户')
    return
  }

  // 填充表单数据
  editUserForm.userId = row.userId
  editUserForm.username = row.username
  editUserForm.nickname = row.nickname || ''
  editUserForm.phone = row.phone || ''
  editUserForm.email = row.email || ''
  editUserForm.sex = row.sex ?? 2
  editUserForm.remark = row.remark || ''

  editUserVisible.value = true
}

// 🌟 提交编辑用户
const submitEditUser = async () => {
  if (!editUserForm.nickname) {
    ElMessage.warning('昵称不能为空')
    return
  }

  editLoading.value = true
  try {
    const res = await updateUserInfo(editUserForm)
    if (res.code === 200) {
      ElMessage.success('用户信息修改成功！')
      editUserVisible.value = false
      fetchUserList()
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (error) {
    console.error('修改用户信息出错：', error)
    ElMessage.error('修改失败，请检查后端服务')
  } finally {
    editLoading.value = false
  }
}

// 角色映射：获取角色标签颜色
const getRoleTagType = (roleKey) => {
  if (roleKey === '1' || roleKey === 'super_admin') return 'danger'   // 超级管理员-红色
  if (roleKey === '2' || roleKey === 'admin') return 'warning'  // 普通管理员-黄色
  return 'success'                      // 普通用户-绿色
}

// 角色映射：获取角色文字
const getRoleText = (roleKey) => {
  if (roleKey === '1' || roleKey === 'super_admin') return '超级管理员'
  if (roleKey === '2' || roleKey === 'admin') return '普通管理员'
  return '普通用户'
}

// 辅助转换：账号状态对应的颜色标签
const getStatusTag = (status) => {
  if (status === 0) return 'success' // 正常-绿色
  return 'warning' // 禁用-黄色
}

// 辅助转换：账号状态文字
const getStatusText = (status) => {
  if (status === 0) return '正常可用'
  return '封禁停用'
}
</script>

<style scoped>
.user-manage-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  min-height: 100vh;
}

.search-wrapper {
  background-color: #fafafa;
  padding: 18px 18px 0 18px;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
  margin-bottom: 15px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
