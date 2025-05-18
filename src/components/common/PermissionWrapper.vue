<script setup lang="ts">
import { useAuthStore } from '../../stores/auth'
import { computed } from 'vue'

const props = defineProps<{
  // 所需权限，可以是单个权限字符串或多个权限组成的数组
  permission: string | string[]
  // 权限检查类型: 'every' 表示需要满足所有权限, 'some' 表示满足任一权限即可
  type?: 'every' | 'some'
  // 是否显示占位符
  showPlaceholder?: boolean
  // 无权限时的提示信息
  noPermissionText?: string
}>()

const authStore = useAuthStore()

// 权限检查类型，默认为 'some'
const checkType = computed(() => props.type || 'some')

// 检查用户是否有权限
const hasPermission = computed(() => {
  // 如果是单个权限
  if (typeof props.permission === 'string') {
    return authStore.hasPermission(props.permission)
  }
  
  // 如果是多个权限
  if (Array.isArray(props.permission)) {
    // 满足所有权限
    if (checkType.value === 'every') {
      return props.permission.every(p => authStore.hasPermission(p))
    }
    
    // 满足任一权限
    return props.permission.some(p => authStore.hasPermission(p))
  }
  
  return false
})
</script>

<template>
  <template v-if="hasPermission">
    <!-- 有权限时，渲染插槽内容 -->
    <slot></slot>
  </template>
  <template v-else-if="showPlaceholder">
    <!-- 无权限但需要显示占位符 -->
    <div class="permission-placeholder">
      <el-empty :description="noPermissionText || '您没有权限查看此内容'" />
    </div>
  </template>
</template>

<style scoped>
.permission-placeholder {
  padding: 20px;
  text-align: center;
  color: #909399;
}
</style> 