<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface Album {
  id: number
  title: string
  artist: string
  releaseDate: string
  introduction?: string
  coverUrl?: string
}

const albums = ref<Album[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增专辑')
const isEdit = ref(false)
const formData = reactive<Omit<Album, 'id'> & { id?: number }>({
  title: '',
  artist: '',
  releaseDate: '',
  introduction: '',
  coverUrl: ''
})
const searchTitle = ref('')
const searchArtist = ref('')

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.title = ''
  formData.artist = ''
  formData.releaseDate = ''
  formData.introduction = ''
  formData.coverUrl = ''
}

// 打开新增对话框
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增专辑'
  isEdit.value = false
  dialogVisible.value = true
}

// 打开编辑对话框
function handleEdit(row: Album) {
  dialogTitle.value = '编辑专辑'
  isEdit.value = true
  formData.id = row.id
  formData.title = row.title
  formData.artist = row.artist
  formData.releaseDate = row.releaseDate
  formData.introduction = row.introduction || ''
  formData.coverUrl = row.coverUrl || ''
  dialogVisible.value = true
}

// 删除专辑
function handleDelete(id: number) {
  ElMessageBox.confirm('确认删除该专辑信息?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    albums.value = albums.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  }).catch(() => {})
}

// 提交表单
function submitForm() {
  if (!formData.title) {
    ElMessage.warning('专辑名称不能为空')
    return
  }
  
  if (!formData.artist) {
    ElMessage.warning('歌手不能为空')
    return
  }

  if (isEdit.value) {
    // 编辑模式
    const index = albums.value.findIndex(item => item.id === formData.id)
    if (index !== -1) {
      albums.value[index] = {
        id: formData.id!,
        title: formData.title,
        artist: formData.artist,
        releaseDate: formData.releaseDate,
        introduction: formData.introduction,
        coverUrl: formData.coverUrl
      }
      ElMessage.success('编辑成功')
    }
  } else {
    // 新增模式
    const newId = Math.max(...albums.value.map(item => item.id), 0) + 1
    albums.value.push({
      id: newId,
      title: formData.title,
      artist: formData.artist,
      releaseDate: formData.releaseDate,
      introduction: formData.introduction,
      coverUrl: formData.coverUrl
    })
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
}

// 搜索功能
function handleSearch() {
  fetchAlbums()
}

// 重置搜索
function resetSearch() {
  searchTitle.value = ''
  searchArtist.value = ''
  fetchAlbums()
}

// 获取专辑列表
function fetchAlbums() {
  isLoading.value = true
  // 模拟API调用
  setTimeout(() => {
    const mockData = [
      { id: 1, title: '范特西', artist: '周杰伦', releaseDate: '2001-09-20', introduction: '周杰伦第二张专辑', coverUrl: 'https://example.com/cover1.jpg' },
      { id: 2, title: '摩天动物园', artist: '邓紫棋', releaseDate: '2019-12-27', introduction: '邓紫棋第七张专辑', coverUrl: 'https://example.com/cover2.jpg' },
      { id: 3, title: '七里香', artist: '周杰伦', releaseDate: '2004-08-03', introduction: '周杰伦第五张专辑', coverUrl: 'https://example.com/cover3.jpg' },
      { id: 4, title: '18', artist: '陈奕迅', releaseDate: '2003-06-30', introduction: '陈奕迅第八张专辑', coverUrl: 'https://example.com/cover4.jpg' },
      { id: 5, title: '新地球', artist: '林俊杰', releaseDate: '2014-12-26', introduction: '林俊杰第12张专辑', coverUrl: 'https://example.com/cover5.jpg' }
    ]
    
    // 根据搜索条件过滤
    albums.value = mockData.filter(item => {
      const matchTitle = !searchTitle.value || item.title.includes(searchTitle.value)
      const matchArtist = !searchArtist.value || item.artist.includes(searchArtist.value)
      return matchTitle && matchArtist
    })
    
    isLoading.value = false
  }, 800)
}

onMounted(fetchAlbums)
</script>

<template>
  <div class="album-container">
    <el-card>
      <div class="toolbar">
        <div class="search-area">
          <el-input v-model="searchTitle" placeholder="专辑名称" clearable style="width: 200px;" />
          <el-input v-model="searchArtist" placeholder="歌手姓名" clearable style="width: 200px;" />
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <el-button type="success" @click="handleAdd">新增专辑</el-button>
      </div>
      
      <el-table :data="albums" v-loading="isLoading" style="width: 100%; margin-top: 20px;">
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-avatar v-if="row.coverUrl" :src="row.coverUrl" shape="square" :size="50" fit="cover" />
            <el-avatar v-else shape="square" :size="50" fit="cover">无</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="专辑名称" />
        <el-table-column prop="artist" label="歌手" />
        <el-table-column prop="releaseDate" label="发行日期" width="120" />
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
        <el-form-item label="专辑名称" required>
          <el-input v-model="formData.title" placeholder="请输入专辑名称" />
        </el-form-item>
        <el-form-item label="歌手" required>
          <el-input v-model="formData.artist" placeholder="请输入歌手姓名" />
        </el-form-item>
        <el-form-item label="发行日期">
          <el-date-picker
            v-model="formData.releaseDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="formData.coverUrl" placeholder="请输入封面图片URL" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="formData.introduction"
            type="textarea"
            rows="3"
            placeholder="请输入专辑简介"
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
.album-container {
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