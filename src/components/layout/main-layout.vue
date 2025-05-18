<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { watch, ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import Sidebar from './sidebar.vue'
import Header from './header.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const isPageLoading = ref(false)

// 检查当前路由权限
async function checkRoutePermission(to = route.value) {
  // 先检查to和to.meta是否存在
  if (!to || !to.meta) {
    return
  }
  
  if (to.meta.requiresAuth) {
    isPageLoading.value = true
    try {
      // 确保用户信息已获取
      await authStore.getUserInfo()
      
      // 检查权限，先确保permission存在
      if (to.meta.permission && !authStore.hasPermission(to.meta.permission as string)) {
        ElMessage.error('您没有权限访问该页面')
        router.push('/403')
      }
    } catch (error) {
      console.error('权限检查失败:', error)
    } finally {
      isPageLoading.value = false
    }
  }
}

// 监听路由变化，使用nextTick延迟检查，确保路由已完全更新
watch(() => route.path, (newPath) => {
  nextTick(() => {
    if (route.value) {
      checkRoutePermission(route.value)
    }
  })
}, { immediate: true })

onMounted(() => {
  // 在组件挂载后，使用nextTick延迟执行权限检查
  nextTick(() => {
    if (route.value) {
      checkRoutePermission()
    }
  })
})
</script>

<template>
  <el-container class="main-container">
    <Sidebar />
    <el-container class="content-container">
      <el-header class="main-header no-radius no-margin fixed-header">
        <Header />
      </el-header>
      <el-main class="main-content">
        <!-- 路由加载中显示加载状态 -->
        <div v-if="isPageLoading" class="page-loading">
          <el-loading :fullscreen="false" />
        </div>
        
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.main-container {
  min-height: 100vh;
}

.content-container {
  margin-left: 200px; /* 与侧边栏宽度相同 */
}

.fixed-header {
  position: fixed;
  top: 0;
  left: 200px; /* 与侧边栏宽度相同 */
  right: 0;
  z-index: 999;
  width: calc(100% - 200px); /* 宽度为100%减去侧边栏宽度 */
}

.main-content {
  background: #f5f6fa;
  padding: 24px;
  position: relative;
  margin-top: 60px; /* 与header高度相同 */
}

.page-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  backdrop-filter: blur(2px);
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style> 