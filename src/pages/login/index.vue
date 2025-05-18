<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const loginForm = ref({
  username: '',
  password: ''
})

const isLoading = ref(false)
const loginError = ref('')

// 演示用户列表
const demoUsers = [
  { username: 'admin', password: '123456', role: '管理员' },
  { username: 'manager', password: '123456', role: '经理' },
  { username: 'reviewer', password: '123456', role: '审核员' },
  { username: 'editor', password: '123456', role: '编辑' }
]

async function handleLogin() {
  if (!loginForm.value.username || !loginForm.value.password) {
    loginError.value = '请输入用户名和密码'
    return
  }
  
  isLoading.value = true
  loginError.value = ''
  
  try {
    const success = await authStore.login(loginForm.value.username, loginForm.value.password)
    
    if (success) {
      ElMessage.success('登录成功')
      
      // 重定向到来源页面或默认到仪表盘
      const redirectPath = route.query.redirect as string || '/dashboard'
      router.push(redirectPath)
    } else {
      loginError.value = '用户名或密码错误'
    }
  } catch (error) {
    console.error('登录失败:', error)
    loginError.value = '登录失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

// 快速填充演示用户
function fillDemoUser(user: typeof demoUsers[0]) {
  loginForm.value.username = user.username
  loginForm.value.password = user.password
}
</script>

<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="login-header">
          <h2>表工匠 - 音乐管理系统</h2>
          <p>请登录以继续使用系统</p>
        </div>
      </template>
      
      <el-form @submit.prevent="handleLogin" label-position="top">
        <el-form-item label="用户名">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名" 
            prefix-icon="User"
            autofocus
          />
        </el-form-item>
        
        <el-form-item label="密码">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <div v-if="loginError" class="login-error">
          {{ loginError }}
        </div>
        
        <el-form-item>
          <el-button 
            type="primary" 
            native-type="submit" 
            :loading="isLoading" 
            style="width: 100%"
          >
            {{ isLoading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="demo-users">
        <p>演示账号:</p>
        <div class="demo-user-list">
          <el-tag 
            v-for="user in demoUsers" 
            :key="user.username"
            class="demo-user-tag"
            @click="fillDemoUser(user)"
          >
            {{ user.role }} ({{ user.username }})
          </el-tag>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
}

.login-card {
  width: 420px;
  border-radius: 8px;
}

.login-header {
  text-align: center;
}

.login-header h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.login-error {
  color: #f56c6c;
  font-size: 14px;
  margin-bottom: 16px;
}

.demo-users {
  margin-top: 24px;
  border-top: 1px solid #ebeef5;
  padding-top: 16px;
}

.demo-users p {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.demo-user-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-user-tag {
  cursor: pointer;
}
</style> 