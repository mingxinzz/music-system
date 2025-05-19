<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface Artist {
  id: number
  name: string
  gender: string
  birthDate: string
  introduction?: string
}

const artists = ref<Artist[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增歌手')
const isEdit = ref(false)
const formData = reactive<Omit<Artist, 'id'> & { id?: number }>({
  name: '',
  gender: '男',
  birthDate: '',
  introduction: ''
})
const searchName = ref('')
const searchGender = ref('')  // 新增：性别搜索条件
const startBirthDate = ref('')  // 新增：开始日期
const endBirthDate = ref('')  // 新增：截止日期

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.name = ''
  formData.gender = '男'
  formData.birthDate = ''
  formData.introduction = ''
}

// 打开新增对话框
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增歌手'
  isEdit.value = false
  dialogVisible.value = true
}

// 打开编辑对话框
function handleEdit(row: Artist) {
  dialogTitle.value = '编辑歌手'
  isEdit.value = true
  formData.id = row.id
  formData.name = row.name
  formData.gender = row.gender
  formData.birthDate = row.birthDate
  formData.introduction = row.introduction || ''
  dialogVisible.value = true
}

// 删除歌手
function handleDelete(id: number) {
  ElMessageBox.confirm('确认删除该歌手信息?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    artists.value = artists.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  }).catch(() => {})
}

// 提交表单
function submitForm() {
  if (!formData.name) {
    ElMessage.warning('歌手姓名不能为空')
    return
  }

  if (isEdit.value) {
    // 编辑模式
    const index = artists.value.findIndex(item => item.id === formData.id)
    if (index !== -1) {
      artists.value[index] = {
        id: formData.id!,
        name: formData.name,
        gender: formData.gender,
        birthDate: formData.birthDate,
        introduction: formData.introduction
      }
      ElMessage.success('编辑成功')
    }
  } else {
    // 新增模式
    const newId = Math.max(...artists.value.map(item => item.id), 0) + 1
    artists.value.push({
      id: newId,
      name: formData.name,
      gender: formData.gender,
      birthDate: formData.birthDate,
      introduction: formData.introduction
    })
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
}

// 搜索功能
function handleSearch() {
  fetchArtists()
}

// 重置搜索
function resetSearch() {  // 新增重置函数
  searchName.value = ''
  searchGender.value = ''
  startBirthDate.value = ''
  endBirthDate.value = ''
  fetchArtists()
}

// 获取歌手列表
function fetchArtists() {
  isLoading.value = true
  // 模拟API调用
  setTimeout(() => {
    const mockData = [
      { id: 1, name: '周杰伦', gender: '男', birthDate: '1979-01-18', introduction: '中国台湾流行歌手' },
      { id: 2, name: '邓紫棋', gender: '女', birthDate: '1991-08-16', introduction: '中国香港流行女歌手' },
      { id: 3, name: '林俊杰', gender: '男', birthDate: '1981-03-27', introduction: '新加坡华语流行乐男歌手' },
      { id: 4, name: '陈奕迅', gender: '男', birthDate: '1974-07-27', introduction: '香港著名歌手、演员' },
      { id: 5, name: '张惠妹', gender: '女', birthDate: '1972-08-09', introduction: '台湾著名原住民歌手' }
    ]
    
    // 根据搜索条件过滤（新增性别和日期区间过滤）
    artists.value = mockData.filter(item => {
      const nameMatch = searchName.value ? item.name.includes(searchName.value) : true
      const genderMatch = searchGender.value ? item.gender === searchGender.value : true
      const birthDate = new Date(item.birthDate)
      const startMatch = startBirthDate.value ? birthDate >= new Date(startBirthDate.value) : true
      const endMatch = endBirthDate.value ? birthDate <= new Date(endBirthDate.value) : true
      return nameMatch && genderMatch && startMatch && endMatch
    })
    
    isLoading.value = false
  }, 800)
}

onMounted(fetchArtists)
</script>

<template>
  <div class="artist-container">
    <el-card>
      <div class="toolbar">
        <div class="search-area">
          <el-input v-model="searchName" placeholder="歌手姓名" clearable style="width: 200px;" />
          <el-select v-model="searchGender" placeholder="选择性别" style="width: 120px;">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
          <el-date-picker 
            v-model="startBirthDate" 
            type="date" 
            placeholder="开始日期" 
            format="YYYY-MM-DD" 
            value-format="YYYY-MM-DD" 
            style="width: 160px;" 
          />
          <el-date-picker 
            v-model="endBirthDate" 
            type="date" 
            placeholder="截止日期" 
            format="YYYY-MM-DD" 
            value-format="YYYY-MM-DD" 
            style="width: 160px;" 
          />
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>  <!-- 新增重置按钮 -->
        </div>
        <el-button type="success" @click="handleAdd">新增歌手</el-button>
      </div>
      
      <el-table :data="artists" v-loading="isLoading" style="width: 100%; margin-top: 20px;">
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="birthDate" label="出生日期" width="120" />
        <el-table-column prop="introduction" label="简介" show-overflow-tooltip />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form label-width="100px">
        <el-form-item label="歌手姓名">
          <el-input v-model="formData.name" placeholder="请输入歌手姓名" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="formData.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker
            v-model="formData.birthDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="formData.introduction"
            type="textarea"
            rows="3"
            placeholder="请输入歌手简介"
          />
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
.artist-container {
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