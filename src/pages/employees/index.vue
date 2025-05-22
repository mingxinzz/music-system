<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getEmployeeList,
  createEmployee,
  getEmployeeDetail,
  updateEmployee,
  deleteEmployee,
  toggleEmployeeStatus
} from '../../api/modules/employees'

interface Employee {
  id: number
  name: string
  username: string
  phone: string
  sex: string
  status: number
  role: string
  idNumber: string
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
  idNumber: ''
  // entryDate: '',
  // email: ''
})

// 搜索条件
const searchName = ref('')
const searchUserName = ref('')
const searchStatus = ref('')
const searchRole = ref('')

// 角色选项
const roleOptions = [
  { label: '管理员', value: '管理员' },
  { label: '员工（编辑）', value: '员工' },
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
  formData.idNumber = ''
  // formData.entryDate = ''
  // formData.email = ''
}

// 打开新增对话框
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增员工'
  isEdit.value = false
  dialogVisible.value = true
}

// 打开编辑对话框
async function handleEdit(row: Employee) {
  dialogTitle.value = '编辑员工'
  isEdit.value = true
  const res = await getEmployeeDetail(row.id)
  formData.id = res.id
  formData.name = res.name
  formData.username = res.username
  formData.idNumber = res.idNumber
  formData.phone = res.phone
  formData.sex = (res.sex === 1)? '男' : '女'
  formData.status = res.status
  formData.role = (res.identity === 0)? '管理员' : (res.identity === 1)? '员工' : '审核员'
  dialogVisible.value = true
}

// 删除员工
// function handleDelete(id: number) {
//   ElMessageBox.confirm('确认删除该员工?', '提示', {
//     confirmButtonText: '确认',
//     cancelButtonText: '取消',
//     type: 'warning'
//   }).then(() => {
//     employees.value = employees.value.filter(item => item.id !== id)
//     ElMessage.success('删除成功')
//   }).catch(() => {})
// }

// 切换员工状态
// function toggleStatus(row: Employee) {
//   row.status = row.status === 1 ? 0 : 1
//   ElMessage.success(`已${row.status === 1 ? '启用' : '禁用'}该员工账号`)
// }

// 提交表单
async function submitForm() {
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
  try {
    let data = {
      id: formData.id,
      name: formData.name,
      username: formData.username,
      idNumber: formData.idNumber,
      phone: formData.phone,
      sex: formData.sex === '男'? 1 : 0,
      identity: (formData.role == '管理员') ? 0 : (formData.role == '员工') ? 1 : 2,
    }
    if (isEdit.value) {
      // 编辑模式
      await updateEmployee(data)
      ElMessage.success('编辑成功')
    } else {
      // 新增模式
      await createEmployee(data)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchEmployees()
  } catch (error) {
    ElMessage.error(isEdit.value ? '编辑失败' : '添加失败')
  }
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
async function fetchEmployees() {
  isLoading.value = true
  try {
    const params = {
      name: searchName.value,
      username: searchUserName.value,
      status: searchStatus.value,
      identity: (searchRole.value == '管理员') ? 0 : (searchRole.value == '员工') ? 1 : (searchRole.value == '审核员') ? 2 : '',
      pageSize: 100,
      page:1
    }
    const res = await getEmployeeList(params)
    employees.value = res.records || []
    //转换性别字段
    employees.value.forEach(item => {
      item.sex = item.sex === 1? '男' : '女'
    })
    //转换角色字段
    employees.value.forEach(item => {
      item.role = (item.identity == 0)? '管理员' : (item.identity == 1)? '员工' : '审核员'
    })
    console.log(res)
  } catch (error) {
    ElMessage.error('获取员工列表失败')
  } finally {
    isLoading.value = false
  }
}

// 删除员工
async function handleDelete(id: number) {
  ElMessageBox.confirm('确认删除该员工信息?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteEmployee(id)
      ElMessage.success('删除成功')
      fetchEmployees()
    } catch {
      ElMessage.error('删除失败')
    }
  })
}

// 启用/禁用员工
async function toggleStatus(row: Employee) {
  try {
    console.log(row.status)
    await toggleEmployeeStatus(row.id, row.status === 1 ? 0 : 1)
    ElMessage.success(row.status === 1 ? '禁用成功' : '启用成功')
    fetchEmployees()
  } catch {
    ElMessage.error('操作失败')
  }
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
           <el-select v-model="searchRole" placeholder="角色" clearable style="width: 120px;">
            <el-option 
              v-for="item in roleOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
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
        <el-table-column prop="name" label="姓名" width="180" />
        <el-table-column prop="username" label="用户名" width="220" />
        <el-table-column prop="phone" label="手机号" width="250" />
        <el-table-column prop="sex" label="性别" width="120" />
        <!-- <el-table-column prop="email" label="邮箱" show-overflow-tooltip /> -->
        <!-- <el-table-column prop="entryDate" label="入职日期" width="100" /> -->
        <el-table-column prop="role" label="角色" width="150" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              size="small" 
              :type="row.status === 1 ? 'warning' : 'success'" 
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <!-- <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button> -->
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
        <el-form-item label="身份证号" required>
          <el-input v-model="formData.idNumber" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <!-- <el-form-item label="邮箱">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item> -->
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
        <!-- <el-form-item label="入职日期">
          <el-date-picker
            v-model="formData.entryDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item> -->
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