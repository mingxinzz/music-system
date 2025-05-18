<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()
const userInfo = computed(() => authStore.userInfo)

// 用户资料
const userProfile = reactive({
  name: userInfo.value?.name || '',
  username: userInfo.value?.username || '',
  role: userInfo.value?.role || '',
  avatar: userInfo.value?.avatar || '',
  phone: '',
  email: '',
  sex: '男'
})

// 修改密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const isEditing = ref(false)
const isChangingPassword = ref(false)
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: Function) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 更新用户资料
function saveProfile() {
  // 模拟API调用，保存用户信息
  setTimeout(() => {
    ElMessage.success('个人资料更新成功')
    isEditing.value = false
  }, 500)
}

// 修改密码
function changePassword() {
  if (!passwordForm.oldPassword) {
    ElMessage.warning('请输入原密码')
    return
  }
  
  if (!passwordForm.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('密码长度不能少于6位')
    return
  }
  
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  // 模拟API调用，修改密码
  setTimeout(() => {
    ElMessage.success('密码修改成功')
    isChangingPassword.value = false
    // 清空表单
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  }, 500)
}
</script>

<template>
  <div class="profile-container">
    <!-- 个人资料卡片 -->
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人资料</span>
          <el-button v-if="!isEditing" type="primary" @click="isEditing = true">编辑资料</el-button>
          <div v-else>
            <el-button type="primary" @click="saveProfile">保存</el-button>
            <el-button @click="isEditing = false">取消</el-button>
          </div>
        </div>
      </template>
      
      <div class="profile-content">
        <!-- 用户头像 -->
        <div class="avatar-section">
          <el-avatar :size="120" :src="userProfile.avatar">
            {{ userProfile.name?.charAt(0) }}
          </el-avatar>
          <div class="user-role">{{ userProfile.role }}</div>
        </div>
        
        <!-- 用户信息表单 -->
        <div class="user-info-section">
          <el-form v-if="isEditing" :model="userProfile" label-width="100px">
            <el-form-item label="姓名">
              <el-input v-model="userProfile.name" />
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="userProfile.username" disabled />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userProfile.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userProfile.email" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="userProfile.sex">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>
          
          <el-descriptions v-else :column="1" border>
            <el-descriptions-item label="姓名">{{ userProfile.name }}</el-descriptions-item>
            <el-descriptions-item label="用户名">{{ userProfile.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userProfile.phone || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userProfile.email || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ userProfile.sex }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-card>
    
    <!-- 修改密码卡片 -->
    <el-card class="password-card">
      <template #header>
        <div class="card-header">
          <span>修改密码</span>
          <el-button v-if="!isChangingPassword" type="primary" @click="isChangingPassword = true">修改密码</el-button>
        </div>
      </template>
      
      <div v-if="isChangingPassword" class="password-form">
        <el-form :model="passwordForm" :rules="passwordRules" label-width="100px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input 
              v-model="passwordForm.oldPassword" 
              type="password" 
              show-password 
              placeholder="请输入原密码"
            />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input 
              v-model="passwordForm.newPassword" 
              type="password" 
              show-password 
              placeholder="请输入新密码"
            />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input 
              v-model="passwordForm.confirmPassword" 
              type="password" 
              show-password 
              placeholder="请再次输入新密码"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="changePassword">确认修改</el-button>
            <el-button @click="isChangingPassword = false">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div v-else class="password-info">
        <el-empty description="您可以修改您的登录密码" />
      </div>
    </el-card>
    
    <!-- 账号安全卡片 -->
    <el-card class="security-card">
      <template #header>
        <div class="card-header">
          <span>账号安全</span>
        </div>
      </template>
      
      <div class="security-list">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="登录保护">
            <el-tag type="success">已开启</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="上次登录时间">
            {{ new Date().toLocaleString() }}
          </el-descriptions-item>
          <el-descriptions-item label="上次登录IP">
            192.168.1.1
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.profile-container {
  padding: 20px;
  display: grid;
  grid-template-columns: 2fr 1fr;
  grid-gap: 20px;
}

.profile-card {
  grid-column: 1;
  grid-row: 1 / span 2;
}

.password-card {
  grid-column: 2;
  grid-row: 1;
}

.security-card {
  grid-column: 2;
  grid-row: 2;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-content {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.user-role {
  margin-top: 10px;
  background-color: #f0f9eb;
  color: #67c23a;
  padding: 2px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.user-info-section {
  flex: 1;
  min-width: 300px;
}

.password-info {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100px;
}

@media (max-width: 768px) {
  .profile-container {
    grid-template-columns: 1fr;
  }
  
  .profile-card, .password-card, .security-card {
    grid-column: 1;
  }
  
  .profile-card {
    grid-row: 1;
  }
  
  .password-card {
    grid-row: 2;
  }
  
  .security-card {
    grid-row: 3;
  }
}
</style> 