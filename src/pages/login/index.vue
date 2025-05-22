<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/auth' // 将被替换或移除
import { ElMessage } from 'element-plus'
import { loginApi } from '../../api' // 导入 loginApi

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore() // 将被替换或移除

const loginForm = ref({
  username: '',
  password: ''
})

const isLoading = ref(false)
const loginError = ref('')

// 演示用户列表 (可以移除或注释掉，因为我们将使用 API)

const demoUsers = [
  { username: 'admin', password: '123456', role: '管理员' },
  { username: 'manager', password: '123456', role: '经理' },
  { username: 'reviewer', password: '123456', role: '审核员' },
  { username: 'editor', password: '123456', role: '编辑' }
]


async function handleLogin() {
  if (!loginForm.value.username || !loginForm.value.password) {
    loginError.value = '请输入用户名和密码'
    ElMessage.warning('请输入用户名和密码'); // 使用 ElMessage 提示
    return
  }

  isLoading.value = true
  loginError.value = ''

  try {
    // 调用 loginApi
    const response: any = await loginApi({
      username: loginForm.value.username,
      password: loginForm.value.password
    })

    // 这里的 response 是拦截器处理后返回的 res.data
    console.log('登录响应:', response) // 更清晰的日志信息
    if (response && response.token) {
      localStorage.setItem('token', response.token) // 存储 token

      let userInfo = {
        id: response.id,
        username: response.username,
        name: response.name,
        // avatar: '',
        identity: response.identity,
        role:(response.identity === 0 ? '管理员' : response.identity === 1 ? '员工（编辑）' : response.identity === 2 ? '审核员' : ''),
      }
      let successMessage = '登录成功';
      console.log('response.identity', response.identity) // 更清晰的日志信息
      // 检查是否为管理员 (id === 0)
      if (response.identity === 0) {
        localStorage.setItem('isAdmin', 'true');
        successMessage = '管理员登录成功！';
        userInfo.permissions = authStore.rolePermissions.admin;
        localStorage.setItem('userInfo', JSON.stringify(userInfo));
        authStore.setUserInfo(userInfo)
      } else if (response.identity === 1) { //检查是否为员工 (id === 2)
        localStorage.setItem('isEmployee', 'true');
        successMessage = '员工（编辑）登录成功！';
        userInfo.permissions = authStore.rolePermissions.editor;
        localStorage.setItem('userInfo', JSON.stringify(userInfo));
        authStore.setUserInfo(userInfo);
      } else if (response.identity === 2) { //检查是否为审核员 (id === 2)
        localStorage.setItem('isReviewer', 'true');
        successMessage = '审核员登录成功！';
        userInfo.permissions = authStore.rolePermissions.reviewer;
        localStorage.setItem('userInfo', JSON.stringify(userInfo));
        authStore.setUserInfo(userInfo);
      }

      // 如果后端返回了 userInfo，则存储它
      if (response.userInfo) {
        localStorage.setItem('userInfo', JSON.stringify(response.userInfo));
      }

      ElMessage.success(successMessage);

      // 重定向到来源页面或默认到仪表盘
      const redirectPath = route.query.redirect as string || '/dashboard' // 你可以修改默认跳转路径
      router.push(redirectPath)
      location.reload();
    } else {
      // API 调用成功 (HTTP 200, 且 code 200 from interceptor), 
      // 但业务上登录可能失败 (例如 token 未返回, 或后端通过其他方式指示失败)
      const errorMessage = response?.message || '登录失败：凭证无效或响应数据错误';
      loginError.value = errorMessage;
      ElMessage.error(errorMessage);
    }
  } catch (error: any) {
    // API 请求本身发生的错误（网络错误、服务器错误等）已经在拦截器中处理了 ElMessage.error
    console.error('登录请求失败:', error)
    loginError.value = error.message || '登录失败，请稍后重试' // error.message 可能来自拦截器 reject 的 new Error()
  } finally {
    isLoading.value = false
  }
}

// 快速填充演示用户 (可以移除或注释掉)

function fillDemoUser(user: any) { // 修改类型为 any 或具体类型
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
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" autofocus />
        </el-form-item>

        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password
            @keyup.enter="handleLogin" />
        </el-form-item>

        <div v-if="loginError" class="login-error">
          {{ loginError }}
        </div>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="isLoading" style="width: 100%">
            {{ isLoading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 演示账号部分可以移除或注释掉 -->

      <div class="demo-users">
        <p>演示账号:</p>
        <div class="demo-user-list">
          <el-tag v-for="user in demoUsers" :key="user.username" class="demo-user-tag" @click="fillDemoUser(user)">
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
  text-align: center;
  /* 错误信息居中显示 */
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