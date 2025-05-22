<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReviewList, approveReview, rejectReview, ReviewItem, getAlbumDetail, getMusicDetail } from '../../api/modules/review'

interface ReviewItem {
  id: number
  resourceType: '音乐' | '专辑'
  title: string
  updateUser: string
  createTime: string
  status: string
  content?: string
  rejectionReason?: string
}

const reviewList = ref<ReviewItem[]>([])
const isLoading = ref(false)
const detailDialogVisible = ref(false)
const currentItem = ref<ReviewItem | null>(null)
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const reviewDetail = ref('')

// 搜索条件
const searchTitle = ref('')
const searchType = ref('')
const searchStatus = ref('')

// 审核状态选项
const statusOptions = [
  { label: '待审核', value: '待审核' },
  { label: '已通过', value: '已通过' },
  { label: '未通过', value: '未通过' }
]

// 打开审核详情对话框
async function openDetail(item: ReviewItem) {
  currentItem.value = item
  if (item.resourceType === '音乐') {
    try {
      const res = await getMusicDetail(item.id)
      // 假设返回数据结构为 { data: { ... } }
      const detail = res || {}
      reviewDetail.value = `
歌曲名称：${detail.title}
歌手：${detail.artistName || '-'}
专辑：${detail.albumTitle || '-'}
类型：${detail.categoryName || '未知'}
时长：${detail.time || '-'}
语言: ${detail.language || '-'}
发行时间:${detail.releaseDate || '-'}
上传者：${detail.updateUser}
上传时间：${item.updateTime}
      `
    } catch (e) {
      reviewDetail.value = '获取歌曲详情失败'
    }
  } else {
    try {
      const res = await getAlbumDetail(item.id)
      const detail = res || {}
      console.log('detail', detail)
      reviewDetail.value = `
专辑名称：${detail.title}
歌手：${detail.artistName || '-'}
发行日期：${detail.releaseDate || '-'}
上传者：${detail.updateUser || item.updateUser}
上传时间：${item.updateTime}
封面：${detail.coverImagePath || '-'}
专辑介绍：${detail.introduction || '-'}
      `
    } catch (e) {
      reviewDetail.value = '获取专辑详情失败'
    }
  }
  detailDialogVisible.value = true
}

// 打开拒绝对话框
function openRejectDialog(item: ReviewItem) {
  currentItem.value = item
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

// 批量审核通过
function batchApprove() {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请至少选择一项进行审核')
    return
  }

  ElMessageBox.confirm(`确认批量通过选中的 ${selectedItems.value.length} 项?`, '批量审核', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    selectedItems.value.forEach(item => {
      if (item.status === '待审核') {
        item.status = '已通过'
      }
    })
    ElMessage.success('批量审核通过成功')
    selectedItems.value = []
  }).catch(() => { })
}

// 搜索功能
function handleSearch() {
  fetchReviewList()
}

// 重置搜索
function resetSearch() {
  searchTitle.value = ''
  searchType.value = ''
  searchStatus.value = ''
  fetchReviewList()
}

const selectedItems = ref<ReviewItem[]>([])
function handleSelectionChange(selection: ReviewItem[]) {
  selectedItems.value = selection
}

// 获取审核列表
async function fetchReviewList() {
  isLoading.value = true
  try {
    // 转换状态字段
    const statusId = searchStatus.value === '待审核' ? 0 : searchStatus.value === '已通过' ? 1 : searchStatus.value === '未通过' ? 2 : null
    //转换类型字段
    const typeId = searchType.value === '音乐'? 1 : searchType.value === '专辑'? 0 : null
    const params = {
      title: searchTitle.value,
      type: typeId,
      status: statusId,
      page: 1,
      pageSize: 100
    }
    const res = await getReviewList(params)
    console.log(res.records)
    // 假设返回数据结构为 { data: ReviewItem[] }
    reviewList.value = res.records || []
    // 转换状态字段
    reviewList.value.forEach(item => {
      item.status = item.status === 0 ? '待审核' : item.status === 1 ? '已通过' : '未通过'
    })
  } catch (error) {
    ElMessage.error('获取审核列表失败')
    reviewList.value = []
  } finally {
    isLoading.value = false
  }
}

// 通过审核
async function approve(item: ReviewItem) {
  try {
    await approveReview(item.id, item.resourceType)
    ElMessage.success(`${item.resourceType} "${item.title}" 审核已通过`)
    fetchReviewList()
  } catch (error) {
    ElMessage.error('审核通过失败')
  }
}

// 拒绝审核
async function confirmReject() {
  if (!currentItem.value) return
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  try {
    await rejectReview(currentItem.value.id, currentItem.value.resourceType,rejectReason.value)
    ElMessage.success(`${currentItem.value.resourceType} "${currentItem.value.title}" 审核已拒绝`)
    rejectDialogVisible.value = false
    fetchReviewList()
  } catch (error) {
    ElMessage.error('审核拒绝失败')
  }
}

onMounted(fetchReviewList)
</script>

<template>
  <div class="review-container">
    <el-card>
      <div class="toolbar">
        <div class="search-area">
          <el-input v-model="searchTitle" placeholder="标题" clearable style="width: 180px;" />
          <el-select v-model="searchType" placeholder="类型" clearable style="width: 120px;">
            <el-option label="音乐" value="音乐" />
            <el-option label="专辑" value="专辑" />
          </el-select>
          <el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <el-button type="success" @click="batchApprove">批量通过</el-button>
      </div>

      <el-table :data="reviewList" v-loading="isLoading" style="width: 100%; margin-top: 20px;"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="resourceType" label="类型" width="70" />
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="updateUser" label="上传者" width="90" />
        <el-table-column prop="updateTime" label="上传时间" width="150" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.status === '已通过' ? 'success' : scope.row.status === '未通过' ? 'danger' : 'warning'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button type="info" size="small" @click="openDetail(scope.row)">详情</el-button>
            <el-button v-if="scope.row.status === '待审核'" type="success" size="small"
              @click="approve(scope.row)">通过</el-button>
            <el-button v-if="scope.row.status === '待审核'" type="danger" size="small"
              @click="openRejectDialog(scope.row)">拒绝</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="rejectionReason" label="拒绝原因" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.rejectionReason">{{ scope.row.rejectionReason }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="审核详情" width="500px">
      <div class="detail-content">
        <pre>{{ reviewDetail }}</pre>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button v-if="currentItem && currentItem.status === '待审核'" type="success"
            @click="approve(currentItem); detailDialogVisible = false">通过</el-button>
          <el-button v-if="currentItem && currentItem.status === '待审核'" type="danger"
            @click="detailDialogVisible = false; openRejectDialog(currentItem)">拒绝</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="500px">
      <div>
        <p>您正在拒绝以下内容的审核：</p>
        <p><strong>{{ currentItem?.resourceType }}：</strong>{{ currentItem?.title }}</p>
        <p><strong>上传者：</strong>{{ currentItem?.updateUser }}</p>
      </div>
      <el-input v-model="rejectReason" type="textarea" rows="4" placeholder="请输入拒绝原因，该内容将会发送给上传者" />
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.review-container {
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

.detail-content {
  max-height: 400px;
  overflow-y: auto;
  background-color: #f8f8f8;
  padding: 16px;
  border-radius: 4px;
}

.detail-content pre {
  font-family: inherit;
  white-space: pre-wrap;
  margin: 0;
}
</style>