import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import router from '../router'

export interface UserInfo {
  id: number
  username: string
  name: string
  avatar?: string
  role: string
  permissions: string[]
}

// 角色对应的权限列表
export const rolePermissions = {
  'admin': [
    'dashboard', 'artists', 'albums', 'music', 'categories', 'employees', 'review', 'analytics'
  ],
  'manager': [
    'dashboard', 'artists', 'albums', 'music', 'categories', 'review', 'analytics'
  ],
  'reviewer': [
    'dashboard', 'review'
  ],
  'editor': [
    'dashboard', 'artists', 'albums', 'music', 'categories'
  ]
}

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref<string | null>(localStorage.getItem('token'))
  const userInfo = ref<UserInfo | null>(null)
  const isLoading = ref(false)

  const setUserInfo = (newUserInfo: UserInfo | null) => {
    userInfo.value = newUserInfo;
  };

  // 获取模拟用户数据
  const mockUsers = [
    {
      id: 1,
      username: 'admin',
      password: '123456',
      name: '管理员',
      avatar: '',
      role: 'admin',
      permissions: rolePermissions.admin
    },
    {
      id: 2,
      username: 'manager',
      password: '123456',
      name: '经理',
      avatar: '',
      role: 'manager',
      permissions: rolePermissions.manager
    },
    {
      id: 3,
      username: 'reviewer',
      password: '123456',
      name: '审核员',
      avatar: '',
      role: 'reviewer',
      permissions: rolePermissions.reviewer
    },
    {
      id: 4,
      username: 'editor',
      password: '123456',
      name: '编辑',
      avatar: '',
      role: 'editor',
      permissions: rolePermissions.editor
    }
  ]

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)

  // 判断是否有某个权限
  const hasPermission = (permission: string) => {
    if (!userInfo.value) return false
    return userInfo.value.permissions.includes(permission)
  }

  // 登录
  // const login = async (username: string, password: string) => {
  //   isLoading.value = true
  //   try {
  //     // 模拟API调用
  //     const user = mockUsers.find(u => u.username === username && u.password === password)

  //     if (!user) {
  //       throw new Error('用户名或密码错误')
  //     }

  //     // 模拟获取 token 和用户信息
  //     const mockToken = `token_${Date.now()}_${user.id}`
  //     localStorage.setItem('token', mockToken)
  //     token.value = mockToken

  //     // 存储用户信息，去除密码等敏感信息
  //     const { password: _, ...safeUserInfo } = user
  //     userInfo.value = safeUserInfo as UserInfo

  //     return true
  //   } catch (error) {
  //     console.error('登录失败:', error)
  //     return false
  //   } finally {
  //     isLoading.value = false
  //   }
  // }

  // 注销
  // const logout = () => {
  //   localStorage.removeItem('token')
  //   token.value = null
  //   userInfo.value = null
  //   router.push('/login')
  // }

  // 获取用户信息
  const getUserInfo = async () => {
    if (!token.value) return null

    if (userInfo.value) return userInfo.value

    isLoading.value = true
    // try {
    //   // 模拟API调用，通过token获取用户信息
    //   // 在实际项目中，这里应该调用后端API
    //   const tokenParts = token.value.split('_')
    //   const userId = parseInt(tokenParts[2])

    //   const user = mockUsers.find(u => u.id === userId)
    //   if (!user) {
    //     throw new Error('无效的token')
    //   }

    //   // 存储用户信息，去除密码等敏感信息
    //   const { password: _, ...safeUserInfo } = user
    //   userInfo.value = safeUserInfo as UserInfo

    //   return userInfo.value
    // } catch (error) {
    //   console.error('获取用户信息失败:', error)
    //   // logout() // 如果获取用户信息失败，注销
    //   return null
    // } finally {
    //   isLoading.value = false
    // }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isLoading,
    rolePermissions,
    // login,
    // logout,
    getUserInfo,
    setUserInfo,
    hasPermission
  }
}) 