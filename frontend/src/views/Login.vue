<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <span class="logo-icon">🐾</span>
        <h2>宠物领养管理系统</h2>
        <p>{{ isLoginStatus ? '欢迎登录系统' : '新用户注册账号' }}</p>
      </div>

      <el-form :model="authForm" :rules="rules" ref="authFormRef" size="large">
        <el-form-item prop="username">
          <el-input v-model="authForm.username" placeholder="请输入用户名/账号" prefix-icon="User" clearable />
        </el-form-item>

        <el-form-item v-if="!isLoginStatus" prop="phone">
          <el-input v-model="authForm.phone" placeholder="请输入手机号" prefix-icon="Phone" clearable />
        </el-form-item>

        <el-form-item v-if="!isLoginStatus" prop="email">
          <el-input v-model="authForm.email" placeholder="请输入邮箱" prefix-icon="Message" clearable />
        </el-form-item>

        <el-form-item v-if="!isLoginStatus" prop="sex">
          <el-select v-model="authForm.sex" placeholder="请选择性别" style="width: 100%;">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="0" />
            <el-option label="保密" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="!isLoginStatus" prop="birthday">
          <el-date-picker
            v-model="authForm.birthday"
            type="date"
            placeholder="请选择生日"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="authForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>

        <el-form-item v-if="!isLoginStatus" prop="confirmPassword">
          <el-input v-model="authForm.confirmPassword" type="password" placeholder="请再次输入新密码" prefix-icon="CircleCheck"
            show-password />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleSubmit">
            {{ isLoginStatus ? '登 录' : '注 册 账 号' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="switch-tip">
        <span v-if="isLoginStatus">
          还没有账号？<a href="javascript:;" @click="switchStatus(false)">立即注册</a>
        </span>
        <span v-else>
          已有账号？<a href="javascript:;" @click="switchStatus(true)">返回登录</a>
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { login, register } from '@/api/user'

const authFormRef = ref(null)
const loading = ref(false)
const isLoginStatus = ref(true) // true为登录，false为注册
const router = useRouter()
const route = useRoute()
const redirectPath = computed(() => {
  return route.query.redirect ? String(route.query.redirect) : '/front/home'
})

// 表单响应式绑定
const authForm = reactive({
  username: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 校验注册时两次输入的密码是否绝对相同
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码以确保无误！'))
  } else if (value !== authForm.password) {
    callback(new Error('两次输入的密码不一致，请仔细检查！'))
  } else {
    callback()
  }
}

// 校验手机号格式
const validatePhone = (rule, value, callback) => {
  if (!isLoginStatus.value) {
    if (!value) {
      callback(new Error('请输入手机号'))
    } else if (!/^1[3-9]\d{9}$/.test(value)) {
      callback(new Error('请输入正确的手机号'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

// 校验邮箱格式
const validateEmail = (rule, value, callback) => {
  if (!isLoginStatus.value) {
    if (!value) {
      callback(new Error('请输入邮箱'))
    } else if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(value)) {
      callback(new Error('请输入正确的邮箱格式'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

// 表单基础防呆校验
const rules = {
  username: [
    { required: true, message: '请输入账号名称', trigger: 'blur' },
    { min: 3, max: 15, message: '账号长度需在 3 到 15 个字符之间', trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ],
  sex: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  birthday: [
    { required: true, message: '请选择生日', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 切换登录/注册状态
const switchStatus = (status) => {
  isLoginStatus.value = status
  if (authFormRef.value) {
    authFormRef.value.resetFields()
  }
}

// 点击按钮提交
const handleSubmit = () => {
  if (!authFormRef.value) return

  authFormRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning('表单填写有误，请检查红字提示！')
      return false
    }

    loading.value = true

    try {
      if (isLoginStatus.value) {
        // 登录分支 - 调用后端接口
        const res = await login({
          username: authForm.username,
          password: authForm.password
        })

        if (res.code === 200) {
          ElMessage.success('登录成功，欢迎进入系统！')
          localStorage.setItem('token', res.data.token)
          localStorage.setItem('userId', res.data.userId)
          localStorage.setItem('nickname', res.data.nickname)
          router.push(redirectPath.value)
        } else {
          ElMessage.error(res.message || '登录失败')
        }
      } else {
        // 注册分支 - 调用后端接口
        const res = await register({
          username: authForm.username,
          phone: authForm.phone,
          email: authForm.email,
          sex: authForm.sex,
          birthday: authForm.birthday,
          password: authForm.password,
          nickname: authForm.username
        })

        if (res.code === 200) {
          ElMessage.success('账号注册成功！已为您自动切换至登录界面~')
          switchStatus(true)
        } else {
          ElMessage.error(res.message || '注册失败')
        }
      }
    } catch (error) {
      console.error('请求出错：', error)
      ElMessage.error(error.message || '请求失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* 样式表：已补齐所有缺失分号，修复背景渐变语法 */
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e0eafc 0%, #cfdef3 100%);
}

.login-box {
  width: 380px;
  padding: 40px 35px 30px 35px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo-icon {
  font-size: 45px;
  display: inline-block;
  margin-bottom: 5px;
}

.login-header h2 {
  margin: 5px 0;
  color: #2c3e50;
  font-size: 24px;
  letter-spacing: 1px;
}

.login-header p {
  margin: 0;
  color: #7f8c8d;
  font-size: 14px;
}

.login-btn {
  width: 100%;
  margin-top: 10px;
  height: 45px;
  font-size: 16px;
  background-color: #409eff;
  border: none;
  border-radius: 8px;
  font-weight: bold;
}

.login-btn:hover {
  background-color: #66b1ff;
}

.switch-tip {
  margin-top: 25px;
  text-align: center;
  font-size: 14px;
  color: #606266;
}

.switch-tip a {
  color: #409eff;
  text-decoration: none;
  font-weight: bold;
  margin-left: 4px;
}

.switch-tip a:hover {
  color: #66b1ff;
  text-decoration: underline;
}
</style>
