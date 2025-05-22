<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import {getMusicList, createMusic, updateMusic, deleteMusic} from '../../api/modules/music'
import {getCategoryList} from '../../api/modules/categories'
import {getAlbumList} from '../../api/modules/albums'
import {getArtistList} from '../../api/modules/artist'

interface Music {
  id: number
  title: string
  artistName: string
  albumTitle: string
  time?: string
  releaseDate: string
  // status: string
  categoryName?: string
}

const musicList = ref<Music[]>([])
const isLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增音乐')
const isEdit = ref(false)
const formData = reactive<Omit<Music, 'id'> & { id?: number }>({
  title: '',
  artistName: '',
  albumTitle: '',
  time: '',
  releaseDate: '',
  status: '待审核',
  categoryName: ''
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

let categoryOptions = [
  // { value: '流行', label: '流行' },
  // { value: '摇滚', label: '摇滚' },
  // { value: '民谣', label: '民谣' },
  // { value: '爵士', label: '爵士' },
  // { value: '古典', label: '古典' }
]
let albumOptions = []
let artistOptions = []

// 获取权限信息
const authStore = useAuthStore()
const canReview = computed(() => authStore.hasPermission('review'))
const canEdit = computed(() => authStore.hasPermission('music'))

// 获取分类名称与ID的映射关系
let categoryMap = ref<{ [key: string]: number }>({})
async function fetchCategories(){
  const categories = ref<any[]>([])
  try {
    const params:any = {}
    params.page = 1
    params.pageSize = 100
    const res = await getCategoryList(params)
    categories.value = res.records || []
    // console.log(categories.value)
    categoryMap = categories.value.reduce((acc: { [key: string]: number }, category: any) => {
      acc[category.categoryName] = category.id;
    return acc;
    }, {});
    console.log(categoryMap);
    categoryOptions = categories.value.map((category: any) => ({
      value: category.categoryName,
      label: category.categoryName
    }));
  } catch (error) {
    ElMessage.error('获取分类列表失败')
    categories.value = []
  }
}
// 获取专辑名称与ID的映射关系
let albumMap = ref<{ [key: string]: number }>({})
async function fetchAlbums(){
  const albums = ref<any[]>([])
  try {
    const params:any = {}
    params.page = 1
    params.pageSize = 100
    const res = await getAlbumList(params)
    // console.log('res',res.records)
    albums.value = res.records || []
    albumMap = albums.value.reduce((acc: { [key: string]: number }, album: any) => {
      acc[album.title] = album.id;
    return acc;
    }, {});
    albumOptions = albums.value.map((album: any) => ({
      value: album.title,
      label: album.title
    }));
    // console.log('albumop',albumOptions)
  } catch (error) {
    ElMessage.error('获取专辑列表失败')
    albums.value = []
  }
}
//获取歌手名称与ID的映射关系
let artistMap = ref<{ [key: string]: number }>({})
async function fetchArtists(){
  const artists = ref<any[]>([])
  try {
    const params:any = {}
    params.page = 1
    params.pageSize = 100
    const res = await getArtistList(params)
    console.log('res',res.records)
    artists.value = res.records || []
    artistMap = artists.value.reduce((acc: { [key: string]: number }, artist: any) => {
      acc[artist.name] = artist.id;
    return acc;
    }, {});
    artistOptions = artists.value.map((artist: any) => ({
      value: artist.name,
      label: artist.name
    }));
    // console.log('artistop',artistOptions)
  } catch (error) {
    ElMessage.error('获取歌手列表失败')
    artists.value = []
  }
}

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.title = ''
  formData.artistName = ''
  formData.albumTitle = ''
  formData.time = ''
  formData.releaseDate = ''
  formData.status = '待审核'
  formData.categoryName = ''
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
  formData.artistName = row.artistName
  formData.albumTitle = row.albumTitle
  formData.time = row.time || ''
  formData.releaseDate = row.releaseDate
  formData.status = row.status
  formData.updateTime = row.updateTime
  formData.categoryName = row.categoryName || ''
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
  }).then(async () => {
    try {
      await deleteMusic(id)
      ElMessage.success('删除成功')
      fetchMusic()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => { })
}

// 提交表单
async function submitForm() {
  if (!formData.title) {
    ElMessage.warning('音乐名称不能为空')
    return
  }

  if (!formData.artistName) {
    ElMessage.warning('歌手不能为空')
    return
  }

  if (!formData.albumTitle) {
    ElMessage.warning('专辑不能为空')
    return
  }

  try {
    if (isEdit.value) {
      if(formData.categoryName){
        const categoryId = categoryMap[formData.categoryName];
        if (categoryId) {
          formData.categoryId = categoryId;
        } else {
          ElMessage.warning('分类名称不存在');
          return;
        }
      }
      if(formData.albumTitle){
        const albumId = albumMap[formData.albumTitle];
        if (albumId) {
          formData.albumId = albumId;
        } else {
          ElMessage.warning('专辑名称不存在');
          return;
        }
      }
      if(formData.artistName){
        const artistId = artistMap[formData.artistName];
        if (artistId) {
          formData.artistId = artistId;
        } else {
          ElMessage.warning('歌手名称不存在');
          return;
        }
      }
      await updateMusic({
        id: formData.id,
        title: formData.title,
        artistId: formData.artistId,
        // albumTitle: formData.albumTitle,
        time: formData.time,
        releaseDate: formData.releaseDate,
        // status: formData.status,
        categoryId: formData.categoryId
      })
      ElMessage.success('编辑成功')
    } else {
      if(formData.categoryName){
        const categoryId = categoryMap[formData.categoryName];
        if (categoryId) {
          formData.categoryId = categoryId;
        } else {
          ElMessage.warning('分类名称不存在');
          return;
        }
      }
      if(formData.albumTitle){
        const albumId = albumMap[formData.albumTitle];
        if (albumId) {
          formData.albumId = albumId;
        } else {
          ElMessage.warning('专辑名称不存在');
          return;
        }
      }
      if(formData.artistName){
        const artistId = artistMap[formData.artistName];
        if (artistId) {
          formData.artistId = artistId;
        } else {
          ElMessage.warning('歌手名称不存在');
          return;
        }
      }
      await createMusic({
        title: formData.title,
        artistId: formData.artistId,
        // albumTitle: formData.albumTitle,
        time: formData.time,
        releaseDate: formData.releaseDate,
        // status: formData.status,
        categoryId: formData.categoryId,
        albumId:formData.albumId
      })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchMusic()
  } catch (error) {
    ElMessage.error(isEdit.value ? '编辑失败' : '添加失败')
  }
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
async function fetchMusic() {
  isLoading.value = true
  try {
    const params: any = {}
    if (searchTitle.value) params.title = searchTitle.value
    if (searchArtist.value) params.artistName = searchArtist.value
    if (searchAlbum.value) params.albumTitle = searchAlbum.value
    if (searchCategory.value) params.categoryName = searchCategory.value
    if (startReleaseDate.value) params.beginTime = startReleaseDate.value
    if (endReleaseDate.value) params.endTime = endReleaseDate.value
    params.page = 1
    params.pageSize = 100
    const res = await getMusicList(params)
    musicList.value = res.records || []
  } catch (error) {
    ElMessage.error('获取音乐列表失败')
    musicList.value = []
  } finally {
    isLoading.value = false
  }
}

onMounted(fetchMusic)
onMounted(fetchCategories)
onMounted(fetchAlbums)
onMounted(fetchArtists)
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
          <!-- <el-select v-model="searchStatus" placeholder="审核状态" clearable style="width: 120px;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select> -->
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
        <el-table-column prop="artistName" label="歌手" show-overflow-tooltip />
        <el-table-column prop="albumTitle" label="专辑" show-overflow-tooltip />
        <el-table-column prop="time" label="时长" width="80" />
        <el-table-column prop="releaseDate" label="发行日期" width="120" />
        <el-table-column prop="categoryName" label="分类" width="80" />
        <!-- <el-table-column prop="status" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已通过' ? 'success' : row.status === '待审核' ? 'warning' : 'danger'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column> -->
          <el-table-column prop="updateTime" label="修改日期" width="180" />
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
        <!-- <el-form-item label="歌手" required>
          <el-input v-model="formData.artistName" placeholder="请输入歌手姓名" />
        </el-form-item> -->
        <el-form-item label="歌手" required>
          <el-select v-model="formData.artistName" placeholder="请输入歌手姓名" style="width: 100%;">
            <el-option v-for="item in artistOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          </el-form-item>
        <!-- <el-form-item label="专辑" required>
          <el-input v-model="formData.albumTitle" placeholder="请输入专辑名称" />
        </el-form-item> -->
        <el-form-item label="专辑">
          <el-select v-model="formData.albumTitle" placeholder="请选择专辑" style="width: 100%;">
            <el-option v-for="item in albumOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          </el-form-item>
        <el-form-item label="时长">
          <el-input v-model="formData.time" placeholder="请输入时长，如03:45" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="formData.categoryName" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="发行日期">
          <el-date-picker v-model="formData.releaseDate" type="date" placeholder="选择日期" format="YYYY-MM-DD"
            value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <!-- <el-form-item v-if="canReview" label="审核状态">
          <el-select v-model="formData.status" placeholder="请选择审核状态" style="width: 100%;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item> -->
        <!-- <el-form-item label="修改日期">
          <el-date-picker v-model="formData.updateTime" type="date" placeholder="选择日期" format="YYYY-MM-DD"
            value-format="YYYY-MM-DD" style="width: 100%;" />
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