<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

interface ReviewItem {
  id: number
  type: '音乐' | '专辑'
  title: string
  uploader: string
  createTime: string
  status: string
  content?: string
  reason?: string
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
function openDetail(item: ReviewItem) {
  currentItem.value = item
  // 模拟获取详情内容
  if (item.type === '音乐') {
    reviewDetail.value = `
歌曲名称：${item.title}
上传者：${item.uploader}
上传时间：${item.createTime}
类型：流行
时长：4:35
专辑：${item.title}所属专辑
歌手：${item.uploader}
歌词：这里是歌词内容...
    `
  } else {
    reviewDetail.value = `
专辑名称：${item.title}
上传者：${item.uploader}
上传时间：${item.createTime}
类型：流行
包含歌曲数：12
发行日期：2023-10-15
封面：专辑封面URL
专辑介绍：这里是专辑介绍内容...
    `
  }
  detailDialogVisible.value = true
}

// 通过审核
function approve(item: ReviewItem) {
  ElMessageBox.confirm(`确认通过该${item.type}?`, '审核通过', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    item.status = '已通过'
    ElMessage.success(`${item.type} "${item.title}" 审核已通过`)
  }).catch(() => {})
}

// 打开拒绝对话框
function openRejectDialog(item: ReviewItem) {
  currentItem.value = item
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

// 拒绝审核
function confirmReject() {
  if (!currentItem.value) return
  
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  
  currentItem.value.status = '未通过'
  currentItem.value.reason = rejectReason.value
  
  ElMessage.success(`${currentItem.value.type} "${currentItem.value.title}" 审核已拒绝`)
  rejectDialogVisible.value = false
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
  }).catch(() => {})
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
function fetchReviewList() {
  isLoading.value = true
  // 模拟API调用
  setTimeout(() => {
    const mockData = [
      { id: 1, type: '音乐', title: '光年之外', uploader: '李四', createTime: '2023-10-12 14:30:12', status: '待审核', content: '光年之外歌曲内容' },
      { id: 2, type: '专辑', title: '摩天动物园', uploader: '李四', createTime: '2023-10-10 09:15:36', status: '待审核', content: '摩天动物园专辑介绍' },
      { id: 3, type: '音乐', title: '晴天', uploader: '张三', createTime: '2023-10-08 16:45:20', status: '已通过', content: '晴天歌曲内容' },
      { id: 4, type: '专辑', title: '范特西', uploader: '张三', createTime: '2023-10-05 11:22:43', status: '未通过', content: '范特西专辑介绍', reason: '封面图片分辨率不符合要求' },
      { id: 5, type: '音乐', title: '说好不哭', uploader: '王五', createTime: '2023-10-03 08:30:15', status: '待审核', content: '说好不哭歌曲内容' }
    ]
    
    // 根据搜索条件过滤
    reviewList.value = mockData.filter(item => {
      const matchTitle = !searchTitle.value || item.title.includes(searchTitle.value)
      const matchType = !searchType.value || item.type === searchType.value
      const matchStatus = !searchStatus.value || item.status === searchStatus.value
      return matchTitle && matchType && matchStatus
    })
    
    isLoading.value = false
  }, 800)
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
      
      <el-table 
        :data="reviewList" 
        v-loading="isLoading" 
        style="width: 100%; margin-top: 20px;"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="type" label="类型" width="70" />
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="uploader" label="上传者" width="90" />
        <el-table-column prop="createTime" label="上传时间" width="150" />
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
            <el-button 
              v-if="scope.row.status === '待审核'"
              type="success" 
              size="small" 
              @click="approve(scope.row)"
            >通过</el-button>
            <el-button 
              v-if="scope.row.status === '待审核'"
              type="danger" 
              size="small" 
              @click="openRejectDialog(scope.row)"
            >拒绝</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="拒绝原因" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.reason">{{ scope.row.reason }}</span>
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
          <el-button 
            v-if="currentItem && currentItem.status === '待审核'"
            type="success" 
            @click="approve(currentItem); detailDialogVisible = false"
          >通过</el-button>
          <el-button 
            v-if="currentItem && currentItem.status === '待审核'"
            type="danger" 
            @click="detailDialogVisible = false; openRejectDialog(currentItem)"
          >拒绝</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝原因" width="500px">
      <div>
        <p>您正在拒绝以下内容的审核：</p>
        <p><strong>{{ currentItem?.type }}：</strong>{{ currentItem?.title }}</p>
        <p><strong>上传者：</strong>{{ currentItem?.uploader }}</p>
      </div>
      <el-input
        v-model="rejectReason"
        type="textarea"
        rows="4"
        placeholder="请输入拒绝原因，该内容将会发送给上传者"
      />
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