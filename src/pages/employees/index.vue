<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface Employee {
  id: number
  name: string
  username: string
  phone: string
  sex: string
  status: number
  role: string
  entryDate?: string
  email?: string
}

const employees = ref<Employee[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增员工')
const isEdit = ref(false)
const formData = reactive<Omit<Employee, 'id'> & { id?: number }>({
  name: '',
  username: '',
  phone: '',
  sex: '男',
  status: 1,
  role: '员工',
  entryDate: '',
  email: ''
})

// 搜索条件
const searchName = ref('')
const searchUserName = ref('')
const searchStatus = ref('')

// 角色选项
const roleOptions = [
  { label: '管理员', value: '管理员' },
  { label: '员工', value: '员工' },
  { label: '审核员', value: '审核员' }
]

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.name = ''
  formData.username = ''
  formData.phone = ''
  formData.sex = '男'
  formData.status = 1
  formData.role = '员工'
  formData.entryDate = ''
  formData.email = ''
}

// 打开新增对话框
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增员工'
  isEdit.value = false
  dialogVisible.value = true
}

// 打开编辑对话框
function handleEdit(row: Employee) {
  dialogTitle.value = '编辑员工'
  isEdit.value = true
  formData.id = row.id
  formData.name = row.name
  formData.username = row.username
  formData.phone = row.phone
  formData.sex = row.sex
  formData.status = row.status
  formData.role = row.role
  formData.entryDate = row.entryDate || ''
  formData.email = row.email || ''
  dialogVisible.value = true
}

// 删除员工
function handleDelete(id: number) {
  ElMessageBox.confirm('确认删除该员工?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    employees.value = employees.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  }).catch(() => {})
}

// 切换员工状态
function toggleStatus(row: Employee) {
  row.status = row.status === 1 ? 0 : 1
  ElMessage.success(`已${row.status === 1 ? '启用' : '禁用'}该员工账号`)
}

// 提交表单
function submitForm() {
  if (!formData.name) {
    ElMessage.warning('姓名不能为空')
    return
  }
  
  if (!formData.username) {
    ElMessage.warning('用户名不能为空')
    return
  }
  
  if (!formData.phone) {
    ElMessage.warning('手机号不能为空')
    return
  }

  if (isEdit.value) {
    // 编辑模式
    const index = employees.value.findIndex(item => item.id === formData.id)
    if (index !== -1) {
      employees.value[index] = {
        id: formData.id!,
        name: formData.name,
        username: formData.username,
        phone: formData.phone,
        sex: formData.sex,
        status: formData.status,
        role: formData.role,
        entryDate: formData.entryDate,
        email: formData.email
      }
      ElMessage.success('编辑成功')
    }
  } else {
    // 新增模式
    const newId = Math.max(...employees.value.map(item => item.id), 0) + 1
    employees.value.push({
      id: newId,
      name: formData.name,
      username: formData.username,
      phone: formData.phone,
      sex: formData.sex,
      status: formData.status,
      role: formData.role,
      entryDate: formData.entryDate,
      email: formData.email
    })
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
}

// 搜索功能
function handleSearch() {
  fetchEmployees()
}

// 重置搜索
function resetSearch() {
  searchName.value = ''
  searchUserName.value = ''
  searchStatus.value = ''
  fetchEmployees()
}

// 获取员工列表
function fetchEmployees() {
  isLoading.value = true
  setTimeout(() => {
    const mockData = [
      { id: 1, name: '张三', username: 'zhangsan', phone: '13800000000', sex: '男', status: 1, role: '管理员', entryDate: '2023-01-15', email: 'zhangsan@example.com' },
      { id: 2, name: '李四', username: 'lisi', phone: '13900000000', sex: '女', status: 1, role: '员工', entryDate: '2023-02-20', email: 'lisi@example.com' },
      { id: 3, name: '王五', username: 'wangwu', phone: '13700000000', sex: '男', status: 0, role: '员工', entryDate: '2023-03-10', email: 'wangwu@example.com' },
      { id: 4, name: '赵六', username: 'zhaoliu', phone: '13600000000', sex: '男', status: 1, role: '审核员', entryDate: '2023-04-05', email: 'zhaoliu@example.com' },
      { id: 5, name: '钱七', username: 'qianqi', phone: '13500000000', sex: '女', status: 1, role: '员工', entryDate: '2023-05-12', email: 'qianqi@example.com' }
    ]
    
    // 根据搜索条件过滤
    employees.value = mockData.filter(item => {
      const hasNameSearch = searchName.value.trim() !== ''
      const hasUsernameSearch = searchUserName.value.trim() !== ''
      if (hasNameSearch && hasUsernameSearch) {
        return item.name.includes(searchName.value) && 
               item.username.includes(searchUserName.value)
      }else if (hasNameSearch) {
        return item.name.includes(searchName.value)
      }else if (hasUsernameSearch) {
        return item.username.includes(searchUserName.value)
      }
      return true
    }).filter(item => {
      return searchStatus.value === '' || String(item.status) === searchStatus.value
    })
    
    isLoading.value = false
  }, 800)
}

onMounted(fetchEmployees)
</script>

<template>
  <div class="employee-container">
    <el-card>
      <div class="toolbar">
        <div class="search-area">
          <el-input v-model="searchName" placeholder="姓名" clearable style="width: 200px;" />
          <el-input v-model="searchUserName" placeholder="用户名" clearable style="width: 200px;" />
          <el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <el-button type="success" @click="handleAdd">新增员工</el-button>
      </div>
      
      <el-table :data="employees" v-loading="isLoading" style="width: 100%; margin-top: 20px;">
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="sex" label="性别" width="60" />
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <el-table-column prop="entryDate" label="入职日期" width="100" />
        <el-table-column prop="role" label="角色" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              size="small" 
              :type="row.status === 1 ? 'warning' : 'success'" 
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form label-width="100px">
        <el-form-item label="姓名" required>
          <el-input v-model="formData.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="用户名" required>
          <el-input v-model="formData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="formData.sex">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%;">
            <el-option 
              v-for="item in roleOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="入职日期">
          <el-date-picker
            v-model="formData.entryDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.employee-container {
  padding: 0;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}
.search-area {
  display: flex;
  gap: 10px;
}
</style> 