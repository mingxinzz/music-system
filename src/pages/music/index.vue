<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../../stores/auth'

interface Music {
  id: number
  title: string
  artist: string
  album: string
  duration?: string
  releaseDate: string
  status: string
  category?: string
}

const musicList = ref<Music[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增音乐')
const isEdit = ref(false)
const formData = reactive<Omit<Music, 'id'> & { id?: number }>({
  title: '',
  artist: '',
  album: '',
  duration: '',
  releaseDate: '',
  status: '待审核',
  category: ''
})

const searchTitle = ref('')
const searchArtist = ref('')
const searchStatus = ref('')
const searchAlbum = ref('') // 新增专辑搜索
const searchCategory = ref('') // 新增分类搜索
const startReleaseDate = ref('') // 新增开始日期
const endReleaseDate = ref('') // 新增截止日期

const statusOptions = [
  { value: '待审核', label: '待审核' },
  { value: '已通过', label: '已通过' },
  { value: '已拒绝', label: '已拒绝' }
]

const categoryOptions = [
  { value: '流行', label: '流行' },
  { value: '摇滚', label: '摇滚' },
  { value: '民谣', label: '民谣' },
  { value: '爵士', label: '爵士' },
  { value: '古典', label: '古典' }
]

// 获取权限信息
const authStore = useAuthStore()
const canReview = computed(() => authStore.hasPermission('review'))
const canEdit = computed(() => authStore.hasPermission('music'))

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.title = ''
  formData.artist = ''
  formData.album = ''
  formData.duration = ''
  formData.releaseDate = ''
  formData.status = '待审核'
  formData.category = ''
}

// 打开新增对话框
function handleAdd() {
  if (!canEdit.value) {
    ElMessage.warning('您没有编辑权限')
    return
  }

  resetForm()
  dialogTitle.value = '新增音乐'
  isEdit.value = false
  dialogVisible.value = true
}

// 打开编辑对话框
function handleEdit(row: Music) {
  if (!canEdit.value) {
    ElMessage.warning('您没有编辑权限')
    return
  }

  dialogTitle.value = '编辑音乐'
  isEdit.value = true
  formData.id = row.id
  formData.title = row.title
  formData.artist = row.artist
  formData.album = row.album
  formData.duration = row.duration || ''
  formData.releaseDate = row.releaseDate
  formData.status = row.status
  formData.category = row.category || ''
  dialogVisible.value = true
}

// 删除音乐
function handleDelete(id: number) {
  if (!canEdit.value) {
    ElMessage.warning('您没有编辑权限')
    return
  }

  ElMessageBox.confirm('确认删除该音乐信息?', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    musicList.value = musicList.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  }).catch(() => { })
}

// 提交表单
function submitForm() {
  if (!formData.title) {
    ElMessage.warning('音乐名称不能为空')
    return
  }

  if (!formData.artist) {
    ElMessage.warning('歌手不能为空')
    return
  }

  if (!formData.album) {
    ElMessage.warning('专辑不能为空')
    return
  }

  if (isEdit.value) {
    // 编辑模式
    const index = musicList.value.findIndex(item => item.id === formData.id)
    if (index !== -1) {
      musicList.value[index] = {
        id: formData.id!,
        title: formData.title,
        artist: formData.artist,
        album: formData.album,
        duration: formData.duration,
        releaseDate: formData.releaseDate,
        status: formData.status,
        category: formData.category
      }
      ElMessage.success('编辑成功')
    }
  } else {
    // 新增模式
    const newId = Math.max(...musicList.value.map(item => item.id), 0) + 1
    musicList.value.push({
      id: newId,
      title: formData.title,
      artist: formData.artist,
      album: formData.album,
      duration: formData.duration,
      releaseDate: formData.releaseDate,
      status: formData.status,
      category: formData.category
    })
    ElMessage.success('添加成功')
  }

  dialogVisible.value = false
}

// 批量通过审核
function handleBatchApprove() {
  if (!canReview.value) {
    ElMessage.warning('您没有审核权限')
    return
  }

  if (selectedRows.value.length === 0) {
    ElMessage.warning('请至少选择一条记录')
    return
  }

  ElMessageBox.confirm(`确认批量通过选中的 ${selectedRows.value.length} 条记录?`, '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    selectedRows.value.forEach(row => {
      const index = musicList.value.findIndex(item => item.id === row.id)
      if (index !== -1) {
        musicList.value[index].status = '已通过'
      }
    })
    ElMessage.success('操作成功')
    selectedRows.value = []
  }).catch(() => { })
}

// 搜索功能
function handleSearch() {
  fetchMusic()
}

// 重置搜索
function resetSearch() {
  searchTitle.value = ''
  searchArtist.value = ''
  searchStatus.value = ''
  searchAlbum.value = '' // 新增专辑重置
  searchCategory.value = '' // 新增分类重置
  startReleaseDate.value = '' // 新增开始日期重置
  endReleaseDate.value = '' // 新增截止日期重置
  fetchMusic()
}

const selectedRows = ref<Music[]>([])
function handleSelectionChange(selection: Music[]) {
  selectedRows.value = selection
}

// 获取音乐列表
function fetchMusic() {
  isLoading.value = true
  // 模拟API调用
  setTimeout(() => {
    // 这里应该是实际的API调用，现在使用模拟数据
    const mockData = [
      { id: 1, title: '七里香', artist: '周杰伦', album: '七里香', duration: '4:26', releaseDate: '2004-08-03', status: '已通过', category: '流行' },
      { id: 2, title: '晴天', artist: '周杰伦', album: '叶惠美', duration: '4:28', releaseDate: '2003-07-31', status: '已通过', category: '流行' },
      { id: 3, title: '光年之外', artist: '邓紫棋', album: '新的心跳', duration: '3:58', releaseDate: '2016-12-27', status: '待审核', category: '流行' }
    ]
    
    let filteredData = mockData

    // 现有过滤条件
    if (searchTitle.value) {
      filteredData = filteredData.filter(item => item.title.includes(searchTitle.value))
    }
    if (searchArtist.value) {
      filteredData = filteredData.filter(item => item.artist.includes(searchArtist.value))
    }
    if (searchStatus.value) {
      filteredData = filteredData.filter(item => item.status === searchStatus.value)
    }

    // 新增过滤条件
    if (searchAlbum.value) { // 专辑过滤
      filteredData = filteredData.filter(item => item.album.includes(searchAlbum.value))
    }
    if (searchCategory.value) { // 分类过滤
      filteredData = filteredData.filter(item => item.category === searchCategory.value)
    }
    if (startReleaseDate.value) { // 开始日期过滤
      filteredData = filteredData.filter(item => item.releaseDate >= startReleaseDate.value)
    }
    if (endReleaseDate.value) { // 截止日期过滤
      filteredData = filteredData.filter(item => item.releaseDate <= endReleaseDate.value)
    }

    musicList.value = filteredData
    isLoading.value = false
  }, 800)
}

onMounted(fetchMusic)
</script>

<template>
  <div class="music-container">
    <el-card>
      <div class="toolbar">
        <div class="search-area">
          <el-input v-model="searchTitle" placeholder="歌曲名称" clearable style="width: 180px;" />
          <el-input v-model="searchArtist" placeholder="歌手姓名" clearable style="width: 180px;" />
          <el-input v-model="searchAlbum" placeholder="专辑名称" clearable style="width: 180px;" /> <!-- 新增专辑搜索 -->
          <!-- 调整日期搜索到音乐分类前 -->
          <el-date-picker
            v-model="startReleaseDate"
            type="date"
            placeholder="发行开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 180px;"
          />
          <el-date-picker
            v-model="endReleaseDate"
            type="date"
            placeholder="发行截止日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 180px;"
          />
          <el-select v-model="searchCategory" placeholder="音乐分类" clearable style="width: 150px;"> <!-- 新增分类搜索 -->
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-model="searchStatus" placeholder="审核状态" clearable style="width: 120px;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <div class="operation-buttons">
          <el-button v-permission="'music'" type="success" @click="handleAdd">新增音乐</el-button>
          <el-button v-permission="'review'" type="warning" @click="handleBatchApprove">批量通过</el-button>
        </div>
      </div>

      <el-table :data="musicList" v-loading="isLoading" style="width: 100%; margin-top: 20px;"
        @selection-change="handleSelectionChange">
        <el-table-column v-if="canReview" type="selection" width="55" />
        <el-table-column prop="title" label="歌曲名称" show-overflow-tooltip />
        <el-table-column prop="artist" label="歌手" show-overflow-tooltip />
        <el-table-column prop="album" label="专辑" show-overflow-tooltip />
        <el-table-column prop="duration" label="时长" width="80" />
        <el-table-column prop="releaseDate" label="发行日期" width="120" />
        <el-table-column prop="category" label="分类" width="80" />
        <el-table-column prop="status" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已通过' ? 'success' : row.status === '待审核' ? 'warning' : 'danger'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <permission-wrapper permission="music" :show-placeholder="false">
              <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
            </permission-wrapper>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form label-width="100px">
        <el-form-item label="歌曲名称" required>
          <el-input v-model="formData.title" placeholder="请输入歌曲名称" />
        </el-form-item>
        <el-form-item label="歌手" required>
          <el-input v-model="formData.artist" placeholder="请输入歌手姓名" />
        </el-form-item>
        <el-form-item label="专辑" required>
          <el-input v-model="formData.album" placeholder="请输入专辑名称" />
        </el-form-item>
        <el-form-item label="时长">
          <el-input v-model="formData.duration" placeholder="请输入时长，如3:45" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="发行日期">
          <el-date-picker v-model="formData.releaseDate" type="date" placeholder="选择日期" format="YYYY-MM-DD"
            value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item v-if="canReview" label="审核状态">
          <el-select v-model="formData.status" placeholder="请选择审核状态" style="width: 100%;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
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
.music-container {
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

.operation-buttons {
  display: flex;
  gap: 10px;
}
</style>