<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getArtistList,
  createArtist,
  updateArtist,
  deleteArtist
} from '../../api/modules/artist' // 引入API函数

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
  }).then(async () => {
    try {
      const id_array:number[] = [id]
      await deleteArtist(id_array) // 调用删除API
      ElMessage.success('删除成功')
      fetchArtists() // 重新获取列表
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => { })
}

// 提交表单
async function submitForm() {
  if (!formData.name) {
    ElMessage.warning('歌手姓名不能为空')
    return
  }

  try {
    if (isEdit.value) {
      // 编辑模式
      formData.gender = genderMapping(formData.gender)  // 转换gende
      await updateArtist({ // 调用更新API
        name: formData.name,
        gender: formData.gender,
        birthDate: formData.birthDate,
        introduction: formData.introduction,
        id: formData.id
      })
      ElMessage.success('编辑成功')
    } else {
      // 新增模式
      await createArtist({ // 调用新增API
        name: formData.name,
        gender: formData.gender,
        birthDate: formData.birthDate,
        introduction: formData.introduction
      })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchArtists() // 重新获取列表
  } catch (error) {
    ElMessage.error(isEdit.value ? '编辑失败' : '添加失败')
  }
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
function genderMapping(gender: any) {
      if(gender == '女'){
        gender = 0
      }else if(gender == '男'){
        gender = 1}
        else if(gender == '组合'){
          gender = 2
        }
      return gender
}
// 获取歌手列表
async function fetchArtists() {
  isLoading.value = true
  try {
    const params: any = {}
    if (searchName.value) {
      params.name = searchName.value
    }
    if (searchGender.value) {
      params.gender = searchGender.value
      params.gender = genderMapping(params.gender)
    }
    // 对于日期范围，需要和后端确认API如何接收参数
    // 假设后端接收 birthDate_gte (大于等于) 和 birthDate_lte (小于等于)
    console.log('startBirthDate.value',typeof(startBirthDate.value))
    if (startBirthDate.value) {
      params.beginTime = startBirthDate.value
    }
    if (endBirthDate.value) {
      params.endTime = endBirthDate.value
    }

    console.log('params',params)
    params.page = 1
    params.pageSize = 10
    const res = await getArtistList(params) // 调用获取列表API
    console.log('res.records',res.records)
    artists.value = res.records

    // 遍历artists，转换gender字段
    artists.value.forEach(item => {
      if (item.gender == 0) {
        item.gender = '女'
      } else if (item.gender == 1) {
        item.gender = '男'
      } else if (item.gender == 2) {
        item.gender = '组合'
      }
    })
  } catch (error) {
    console.error('获取歌手列表失败', error)
    ElMessage.error('获取歌手列表失败')
    artists.value = [] // 出错时清空列表或显示错误提示
  } finally {
    isLoading.value = false
  }
}

onMounted(fetchArtists)
</script>

<template>
  <div class="artist-container">
    <el-card>
      <div class="toolbar">
        <div class="search-area">
          <el-input v-model="searchName" placeholder="歌手姓名" clearable style="width: 200px;" />
          <el-select v-model="searchGender" placeholder="选择类别" style="width: 120px;">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
            <el-option label="组合" value="组合" />
          </el-select>
          <el-date-picker v-model="startBirthDate" type="date" placeholder="出生起始日期" format="YYYY-MM-DD"
            value-format="YYYY-MM-DD" style="width: 160px;" />
          <el-date-picker v-model="endBirthDate" type="date" placeholder="截止日期" format="YYYY-MM-DD"
            value-format="YYYY-MM-DD" style="width: 160px;" />
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button> <!-- 新增重置按钮 -->
        </div>
        <el-button type="success" @click="handleAdd">新增歌手</el-button>
      </div>

      <el-table :data="artists" v-loading="isLoading" style="width: 100%; margin-top: 20px;">
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="gender" label="类别" width="80" />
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
        <el-form-item label="类别">
          <el-radio-group v-model="formData.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
            <el-radio label="组合">组合</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="formData.birthDate" type="date" placeholder="选择日期" format="YYYY-MM-DD"
            value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="formData.introduction" type="textarea" rows="3" placeholder="请输入歌手简介" />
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