<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { HomeFilled, UserFilled, CollectionTag, Tickets, List, Avatar, Headset } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'
import { computed } from 'vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const allMenus = [
  { name: '仪表盘', path: '/dashboard', icon: HomeFilled, permission: 'dashboard' },
  { name: '歌手管理', path: '/artists', icon: UserFilled, permission: 'artists' },
  { name: '专辑管理', path: '/albums', icon: CollectionTag, permission: 'albums' },
  { name: '音乐管理', path: '/music', icon: Tickets, permission: 'music' },
  { name: '分类管理', path: '/categories', icon: List, permission: 'categories' },
  { name: '员工管理', path: '/employees', icon: Avatar, permission: 'employees' },
  { name: '审核管理', path: '/review', icon: Tickets, permission: 'review' },
  // { name: '数据分析', path: '/analytics', icon: List, permission: 'analytics' }
]

// 根据用户权限过滤菜单
const menus = computed(() => {
  return allMenus.filter(menu =>
    // 如果没有权限要求，或者用户有对应权限，则显示该菜单
    !menu.permission || authStore.hasPermission(menu.permission)
  )
})
</script>

<template>
  <el-aside width="200px" class="sidebar-no-padding fixed-sidebar">
    <div class="logo-bar">
      表 工 匠
    </div>
    <el-menu :default-active="route.path" class="el-menu-vertical-demo" background-color="#23272e" text-color="#fff"
      active-text-color="#ffd600" router>
      <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
        <component :is="menu.icon" class="sidebar-icon" style="margin-right:8px;" />
        {{ menu.name }}
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<style scoped>
.fixed-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 1000;
  overflow-y: auto;
  height: 100vh;
  box-shadow: 2px 0 6px rgba(0, 0, 0, 0.1);
  width: 200px;
}

.logo-bar {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: bold;
  color: #ffd600;
  letter-spacing: 2px;
  background: #23272e;
  border-bottom: 1px solid #333;
}
</style>