<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface Category {
  id: number
  categoryName: string
  description?: string
  createTime?: string
  sortOrder?: number
}

const categories = ref<Category[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const isEdit = ref(false)
const formData = reactive<Omit<Category, 'id'> & { id?: number }>({
  categoryName: '',
  description: '',
  sortOrder: 0
})

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.categoryName = ''
  formData.description = ''
  formData.sortOrder = 0
}

// 打开新增对话框
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增分类'
  isEdit.value = false
  dialogVisible.value = true
}

// 打开编辑对话框
function handleEdit(row: Category) {
  dialogTitle.value = '编辑分类'
  isEdit.value = true
  formData.id = row.id
  formData.categoryName = row.categoryName
  formData.description = row.description || ''
  formData.sortOrder = row.sortOrder || 0
  dialogVisible.value = true
}

// 删除分类
function handleDelete(id: number) {
  ElMessageBox.confirm('确认删除该分类信息?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    categories.value = categories.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  }).catch(() => {})
}

// 提交表单
function submitForm() {
  if (!formData.categoryName) {
    ElMessage.warning('分类名称不能为空')
    return
  }

  if (isEdit.value) {
    // 编辑模式
    const index = categories.value.findIndex(item => item.id === formData.id)
    if (index !== -1) {
      categories.value[index] = {
        id: formData.id!,
        categoryName: formData.categoryName,
        description: formData.description,
        sortOrder: formData.sortOrder,
        createTime: categories.value[index].createTime
      }
      ElMessage.success('编辑成功')
    }
  } else {
    // 新增模式
    const newId = Math.max(...categories.value.map(item => item.id), 0) + 1
    const now = new Date().toISOString().split('T')[0]
    categories.value.push({
      id: newId,
      categoryName: formData.categoryName,
      description: formData.description,
      sortOrder: formData.sortOrder,
      createTime: now
    })
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
}

// 获取分类列表
function fetchCategories() {
  isLoading.value = true
  // 模拟API调用
  setTimeout(() => {
    categories.value = [
      { id: 1, categoryName: '流行', description: '流行音乐', createTime: '2023-01-10', sortOrder: 1 },
      { id: 2, categoryName: '摇滚', description: '摇滚音乐', createTime: '2023-01-11', sortOrder: 2 },
      { id: 3, categoryName: '民谣', description: '民谣音乐', createTime: '2023-01-12', sortOrder: 3 },
      { id: 4, categoryName: '爵士', description: '爵士音乐', createTime: '2023-01-13', sortOrder: 4 },
      { id: 5, categoryName: '古典', description: '古典音乐', createTime: '2023-01-14', sortOrder: 5 }
    ]
    isLoading.value = false
  }, 800)
}

onMounted(fetchCategories)
</script>

<template>
  <div class="category-container">
    <el-card>
      <div class="toolbar">
        <span class="page-title">分类管理</span>
        <el-button type="success" @click="handleAdd">新增分类</el-button>
      </div>
      
      <el-table :data="categories" v-loading="isLoading" style="width: 100%; margin-top: 20px;">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="categoryName" label="分类名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="120" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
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
        <el-form-item label="分类名称" required>
          <el-input v-model="formData.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="formData.description"
            type="textarea"
            rows="3"
            placeholder="请输入分类描述"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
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
.category-container {
  padding: 0;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.page-title {
  font-size: 18px;
  font-weight: bold;
}
</style> 