import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../stores/auth'

export interface RouteMeta {
  requiresAuth: boolean
  permission?: string
  title?: string
}

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../pages/login/index.vue'),
    meta: {
      requiresAuth: false,
      title: '登录'
    }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../pages/dashboard/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'dashboard',
      title: '仪表盘'
    }
  },
  {
    path: '/artists',
    name: 'Artists',
    component: () => import('../pages/artists/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'artists',
      title: '歌手管理'
    }
  },
  {
    path: '/albums',
    name: 'Albums',
    component: () => import('../pages/albums/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'albums',
      title: '专辑管理'
    }
  },
  {
    path: '/music',
    name: 'Music',
    component: () => import('../pages/music/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'music',
      title: '音乐管理'
    }
  },
  {
    path: '/categories',
    name: 'Categories',
    component: () => import('../pages/categories/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'categories',
      title: '分类管理'
    }
  },
  {
    path: '/employees',
    name: 'Employees',
    component: () => import('../pages/employees/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'employees',
      title: '员工管理'
    }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../pages/profile/index.vue'),
    meta: {
      requiresAuth: true,
      title: '个人资料'
    }
  },
  {
    path: '/review',
    name: 'Review',
    component: () => import('../pages/review/index.vue'),
    meta: {
      requiresAuth: true,
      permission: 'review',
      title: '审核管理'
    }
  },
  // {
  //   path: '/analytics',
  //   name: 'Analytics',
  //   component: () => import('../pages/analytics/index.vue'),
  //   meta: {
  //     requiresAuth: true,
  //     permission: 'analytics',
  //     title: '数据分析'
  //   }
  // },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../pages/error/403.vue'),
    meta: {
      requiresAuth: false,
      title: '无权限访问'
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../pages/error/404.vue'),
    meta: {
      requiresAuth: false,
      title: '页面不存在'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 全局路由守卫
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 音乐信息管理系统`
  } else {
    document.title = '音乐信息管理系统'
  }

  const authStore = useAuthStore()
  let userInfo = localStorage.getItem('userInfo')
  if (userInfo !== null) {
    authStore.setUserInfo(JSON.parse(userInfo));
  }
  // 不需要认证的路由，直接放行
  if (!to.meta.requiresAuth) {
    // 如果已登录且访问登录页，重定向到首页
    if (to.path === '/login' && authStore.isLoggedIn) {
      next({ path: '/' })
      // next()
    } else {
      next()
    }
    return
  }

  // 需要认证但未登录，重定向到登录页
  if (!authStore.isLoggedIn) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  // 确保获取用户信息
  // await authStore.getUserInfo()

  // 权限检查
  if (to.meta.permission && !authStore.hasPermission(to.meta.permission as string)) {
    next({ path: '/403' })
    return
  }

  // 通过所有检查，放行
  next()
})

export default router 