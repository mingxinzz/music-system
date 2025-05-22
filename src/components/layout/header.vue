<script setup lang="ts">
import { computed } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'

const authStore = useAuthStore()
const router = useRouter()

// 获取当前用户信息
const userInfo = computed(() => authStore.userInfo)

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    authStore.logout()
  }).catch(() => {})
}

// 跳转到个人资料页面
const goToProfile = () => {
  router.push('/profile')
}
</script>

<template>
  <div class="header-content">
    <div class="system-title">表工匠 - 音乐管理系统</div>
    <div class="user-actions">
      <el-dropdown trigger="click">
        <div class="user-info">
          <el-avatar :size="32" :src="userInfo?.avatar">
            {{ userInfo?.name?.charAt(0) }}
          </el-avatar>
          <span class="user-name">{{ userInfo?.name }}</span>
          <span class="user-role">({{ userInfo?.role }})</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <!-- <el-dropdown-item @click="goToProfile">
              <el-icon><User /></el-icon>
              <span>个人资料</span>
            </el-dropdown-item> -->
            <el-dropdown-item divided @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<style scoped>
.header-content {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
}

.system-title {
  font-size: 18px;
  font-weight: bold;
}

.user-actions {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 2px 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: rgba(0, 0, 0, 0.1);
}

.user-name {
  margin: 0 8px;
  font-weight: 500;
}

.user-role {
  color: #666;
  font-size: 12px;
}
</style> 