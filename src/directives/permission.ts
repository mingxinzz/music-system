import { DirectiveBinding } from 'vue'
import { useAuthStore } from '../stores/auth'

/**
 * 权限指令
 * 
 * 用法1：单个权限
 * v-permission="'artists'"
 * 
 * 用法2：多个权限 (满足任一权限)
 * v-permission="['artists', 'albums']"
 * 
 * 用法3：多个权限 (必须满足所有权限)
 * v-permission.all="['artists', 'albums']"
 */
export const permission = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const authStore = useAuthStore()
    const { value, modifiers } = binding
    
    // 检查指令值是否为有效权限
    if (!value) {
      console.warn('v-permission directive requires a permission value')
      return
    }
    
    // 处理单个权限
    if (typeof value === 'string') {
      if (!authStore.hasPermission(value)) {
        el.parentNode?.removeChild(el)
      }
      return
    }
    
    // 处理多个权限
    if (Array.isArray(value)) {
      // .all 修饰符要求满足所有权限
      if (modifiers.all) {
        const hasAllPermissions = value.every(perm => authStore.hasPermission(perm))
        if (!hasAllPermissions) {
          el.parentNode?.removeChild(el)
        }
      } 
      // 默认只需满足任一权限
      else {
        const hasSomePermission = value.some(perm => authStore.hasPermission(perm))
        if (!hasSomePermission) {
          el.parentNode?.removeChild(el)
        }
      }
      return
    }
    
    // 处理对象形式的高级配置
    if (typeof value === 'object' && !Array.isArray(value)) {
      // 支持 { permission: 'artists', type: 'some|every' } 形式
      const { permission, type } = value as { permission: string | string[], type?: 'some' | 'every' }
      
      if (!permission) {
        console.warn('v-permission directive requires a permission property')
        return
      }
      
      if (typeof permission === 'string') {
        if (!authStore.hasPermission(permission)) {
          el.parentNode?.removeChild(el)
        }
      } else if (Array.isArray(permission)) {
        if (type === 'every') {
          const hasAllPermissions = permission.every(perm => authStore.hasPermission(perm))
          if (!hasAllPermissions) {
            el.parentNode?.removeChild(el)
          }
        } else {
          const hasSomePermission = permission.some(perm => authStore.hasPermission(perm))
          if (!hasSomePermission) {
            el.parentNode?.removeChild(el)
          }
        }
      }
    }
  }
}

// 注册全局自定义指令
export function setupPermissionDirective(app: any) {
  app.directive('permission', permission)
}

export default setupPermissionDirective 