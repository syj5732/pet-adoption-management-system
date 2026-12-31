<template>
  <div class="user-dashboard-container">
    <div class="user-profile-card">
      <el-avatar :size="60" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
      <div class="user-welcome">
        <h2>欢迎回来，{{ userInfo.nickname || '爱心领养人' }} ✨</h2>
        <p>在这里可以实时追踪您的领养申请进度与历史存单。</p>
      </div>
      <el-button type="primary" icon="Edit" @click="openEditDialog">编辑资料</el-button>
    </div>

    <div class="record-section">
      <h3 class="section-title">📋 我的领养申请记录</h3>

      <div v-loading="loading" class="records-list">
        <el-empty v-if="applyRecords.length === 0" description="您还没有提交过领养申请~" />

        <el-card v-for="record in applyRecords" :key="record.applyId" class="record-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="adopt-id">申请单号：{{ record.applyId }}</span>
              <el-tag :type="getStatusType(record.applyStatus)" effect="light">
                {{ getStatusText(record.applyStatus) }}
              </el-tag>
            </div>
          </template>

          <div class="card-body">
            <div class="info-grid">
              <p><span>意向宠物ID：</span>{{ record.petId }}</p>
              <p><span>目标宠物名称：</span><strong style="color: #409eff;">🐾 {{ record.petName }}</strong></p>
              <p><span>申请人真实姓名：</span>{{ record.realName }}</p>
              <p><span>单据提交时间：</span>{{ record.applyTime }}</p>
            </div>

            <div v-if="record.applyStatus === 1" class="alert-box success-box">
              <el-icon>
                <CircleCheck />
              </el-icon>
              <div class="alert-content">
                <strong>审核通过批注：</strong>
                <span>{{ record.auditOpinion || '准予通过' }}</span>
              </div>
            </div>

            <div v-if="record.applyStatus === 2" class="alert-box error-box">
              <el-icon>
                <Warning />
              </el-icon>
              <div class="alert-content">
                <strong>审核拒绝批注：</strong>
                <span>{{ record.auditOpinion || '已被驳回，请联系管理员。' }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyApplyList } from '@/api/adopt'
import { getUserInfo, updateSelfInfo } from '@/api/user'

const loading = ref(false)
const applyRecords = ref([])

// 🌟 用户信息
const userInfo = reactive({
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

// 🌟 获取当前用户信息
const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      Object.assign(userInfo, res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败：', error)
  }
}

// 🌟 打开编辑对话框
const openEditDialog = () => {
  // 复制当前用户信息到表单
  editForm.nickname = userInfo.nickname || ''
  editForm.phone = userInfo.phone || ''
  editForm.email = userInfo.email || ''
  editForm.sex = userInfo.sex ?? 2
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

const fetchMyRecords = async () => {
  loading.value = true
  try {
    const res = await getMyApplyList({ pageNum: 1, pageSize: 50 })
    if (res.code === 200) {
      applyRecords.value = res.data.records || []
    } else {
      console.error('获取我的申请失败：', res.message)
    }
  } catch (error) {
    console.error('获取我的申请出错：', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchMyRecords()
})

const getStatusType = (status) => {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'warning'
}

const getStatusText = (status) => {
  if (status === 1) return '初审通过 (准予通过)'
  if (status === 2) return '审批驳回'
  return '审核中'
}
</script>

<style scoped>
.user-dashboard-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px 10px;
}

.user-profile-card {
  background: #fff;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 25px;
  border: 1px solid #f0f0f0;
}

.user-welcome {
  text-align: left;
}

.user-welcome h2 {
  margin: 0 0 5px 0;
  color: #303133;
  font-size: 22px;
}

.user-welcome p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.record-section {
  text-align: left;
}

.section-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 15px;
  font-weight: bold;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.record-card {
  border-radius: 10px;
  border: 1px solid #f0f0f0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.adopt-id {
  font-size: 14px;
  color: #909399;
  font-family: monospace;
}

.card-body {
  padding: 5px 0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 5px;
}

.info-grid p {
  margin: 0;
  font-size: 14px;
  color: #606266;
}

.info-grid p span {
  color: #909399;
}

.alert-box {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 15px;
  border-radius: 6px;
  font-size: 13px;
  line-height: 1.5;
  margin-top: 15px;
}

.alert-box .el-icon {
  font-size: 18px;
  margin-top: 2px;
}

.alert-content {
  display: flex;
  flex-direction: column;
}

.error-box {
  background-color: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fde2e2;
}

.success-box {
  background-color: #f0f9eb;
  color: #67c23a;
  border: 1px solid #e1f3d8;
}
</style>
