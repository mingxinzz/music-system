<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryList, createCategory, updateCategory, deleteCategory } from '../../api/modules/categories'

interface Category {
  id: number
  categoryName: string
  introduction?: string
  updateTime?: string
  // sortOrder?: number
}

const categories = ref<Category[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const isEdit = ref(false)
const formData = reactive<Omit<Category, 'id'> & { id?: number }>({
  categoryName: '',
  introduction: '',
  // sortOrder: 0
})

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.categoryName = ''
  formData.introduction = ''
  // formData.sortOrder = 0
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
  formData.introduction = row.introduction || ''
  // formData.sortOrder = row.sortOrder || 0
  dialogVisible.value = true
}

// 获取分类列表
async function fetchCategories() {
  isLoading.value = true
  try {
    const params:any = {}
    params.page = 1
    params.pageSize = 100
    const res = await getCategoryList(params)
    console.log(res.records)
    categories.value = res.records || []
  } catch (error) {
    ElMessage.error('获取分类列表失败')
    categories.value = []
  } finally {
    isLoading.value = false
  }
}

// 删除分类
async function handleDelete(id: number) {
  ElMessageBox.confirm('确认删除该分类信息?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCategory(id)
      ElMessage.success('删除成功')
      fetchCategories()
    } catch {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 提交表单
async function submitForm() {
  if (!formData.categoryName) {
    ElMessage.warning('分类名称不能为空')
    return
  }

  try {
    if (isEdit.value) {
      await updateCategory(formData)
      ElMessage.success('编辑成功')
    } else {
      await createCategory(formData)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchCategories()
  } catch {
    ElMessage.error(isEdit.value ? '编辑失败' : '添加失败')
  }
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
        <el-table-column prop="introduction" label="描述" show-overflow-tooltip/>
        <el-table-column prop="updateTime" label="更新时间" width="200" />
        <!-- <el-table-column prop="sortOrder" label="排序" width="80" /> -->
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
            v-model="formData.introduction"
            type="textarea"
            rows="3"
            placeholder="请输入分类描述"
          />
        </el-form-item>
        <!-- <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item> -->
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