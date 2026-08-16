<template>
  <div class="login-page">
    <!-- 背景光斑装饰 -->
    <div class="bg-decor">
      <div class="blob blob-1"></div>
      <div class="blob blob-2"></div>
      <div class="blob blob-3"></div>
    </div>

    <!-- 磨砂玻璃登录卡片 -->
    <div class="login-card">
      <div class="brand">
        <div class="brand-logo">销</div>
        <h1>商品销售管理系统</h1>
        <p>高效 · 简洁 · 一站式进销存管理</p>
      </div>

      <el-form :model="formData" :rules="formRules" ref="formRef" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="formData.rememberMe">记住我</el-checkbox>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { User, Lock } from '@element-plus/icons-vue'
import request from '../utils/request'

const formData = reactive({
  username: '',
  password: '',
  rememberMe: false
})

const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const handleLogin = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      request.post('/login', formData).then(res => {
        const { token, username, role } = res.data
        sessionStorage.setItem('token', token)
        sessionStorage.setItem('username', username)
        sessionStorage.setItem('role', role)

        if (formData.rememberMe) {
          localStorage.setItem('username', username)
          localStorage.setItem('password', formData.password)
        } else {
          localStorage.removeItem('username')
          localStorage.removeItem('password')
        }

        alert('登录成功')
        window.location.href = '/'
      }).catch(err => {
        console.error('登录失败:', err)
        alert('登录失败: ' + (err.message || '未知错误'))
      })
    }
  })
}

const initForm = () => {
  const savedUsername = localStorage.getItem('username')
  const savedPassword = localStorage.getItem('password')
  if (savedUsername && savedPassword) {
    formData.username = savedUsername
    formData.password = savedPassword
    formData.rememberMe = true
  }
}

initForm()
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #4F46E5 0%, #7C3AED 40%, #A855F7 70%, #EC4899 100%);
  overflow: hidden;
}

.bg-decor {
  position: absolute;
  inset: 0;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.5;
}

.blob-1 {
  width: 400px;
  height: 400px;
  background: #F472B6;
  top: -100px;
  left: -80px;
  animation: float 9s ease-in-out infinite;
}

.blob-2 {
  width: 340px;
  height: 340px;
  background: #38BDF8;
  bottom: -80px;
  right: -60px;
  animation: float 11s ease-in-out infinite reverse;
}

.blob-3 {
  width: 240px;
  height: 240px;
  background: #FBBF24;
  top: 45%;
  left: 58%;
  opacity: 0.35;
  animation: float 13s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -30px) scale(1.08); }
}

.login-card {
  width: 400px;
  padding: 40px 36px 30px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 20px 60px rgba(31, 27, 82, 0.35);
  position: relative;
  z-index: 1;
}

.brand {
  text-align: center;
  margin-bottom: 28px;
}

.brand-logo {
  width: 56px;
  height: 56px;
  margin: 0 auto 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, #F59E0B, #EC4899);
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(236, 72, 153, 0.45);
}

.brand h1 {
  color: #fff;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 1px;
}

.brand p {
  color: rgba(255, 255, 255, 0.72);
  font-size: 13px;
  margin-top: 8px;
  letter-spacing: 2px;
}

/* 玻璃拟态输入框 */
.login-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.14);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.35) inset;
  border-radius: 12px;
  padding: 4px 14px;
}

.login-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px #fff inset !important;
  background: rgba(255, 255, 255, 0.2);
}

.login-card :deep(.el-input__inner) {
  color: #fff;
  height: 40px;
}

.login-card :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.6);
}

.login-card :deep(.el-input__prefix) {
  color: rgba(255, 255, 255, 0.75);
}

.login-card :deep(.el-input__suffix) {
  color: rgba(255, 255, 255, 0.7);
}

.login-card :deep(.el-checkbox__label) {
  color: rgba(255, 255, 255, 0.85);
}

.login-card :deep(.el-form-item) {
  margin-bottom: 22px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 8px;
  border-radius: 12px;
  background: linear-gradient(135deg, #F59E0B 0%, #EC4899 100%);
  box-shadow: 0 8px 20px rgba(236, 72, 153, 0.45);
}

.login-btn:hover {
  background: linear-gradient(135deg, #FBBF24 0%, #F472B6 100%);
}
</style>
