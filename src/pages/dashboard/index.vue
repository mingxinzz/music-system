<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { 
  PieChart, 
  BarChart, 
  LineChart 
} from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import { ElCard } from 'element-plus'

// 注册 ECharts 必须的组件
use([
  CanvasRenderer,
  PieChart,
  BarChart,
  LineChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DatasetComponent,
  TransformComponent
])

// 统计数据
const stats = ref([
  { label: '歌手总数', value: 156, icon: 'UserFilled', color: '#ffd600' },
  { label: '专辑总数', value: 342, icon: 'CollectionTag', color: '#67c23a' },
  { label: '音乐总数', value: 2648, icon: 'Tickets', color: '#409eff' },
  { label: '分类总数', value: 12, icon: 'List', color: '#e6a23c' }
])

// 歌曲类型占比饼图配置
const musicTypeOption = reactive({
  title: {
    text: '音乐分类占比',
    left: 'center'
  },
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'horizontal',
    bottom: 'bottom'
  },
  series: [
    {
      name: '音乐分类',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: [
        { value: 1048, name: '流行' },
        { value: 735, name: '摇滚' },
        { value: 580, name: '民谣' },
        { value: 484, name: '爵士' },
        { value: 300, name: '古典' }
      ]
    }
  ]
})

// 用户上传趋势图配置
const uploadTrendOption = reactive({
  title: {
    text: '近7天上传趋势',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    data: ['音乐上传', '专辑上传'],
    bottom: 'bottom'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '15%',
    top: '15%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: ['10-01', '10-02', '10-03', '10-04', '10-05', '10-06', '10-07']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '音乐上传',
      type: 'line',
      smooth: true,
      data: [120, 132, 101, 134, 90, 230, 210]
    },
    {
      name: '专辑上传',
      type: 'line',
      smooth: true,
      data: [45, 62, 53, 50, 38, 93, 85]
    }
  ]
})

// 审核统计图表配置
const reviewStatsOption = reactive({
  title: {
    text: '审核统计',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'shadow'
    }
  },
  legend: {
    data: ['已通过', '已拒绝', '待审核'],
    bottom: 'bottom'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '15%',
    top: '15%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['音乐', '专辑']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '已通过',
      type: 'bar',
      stack: 'total',
      emphasis: {
        focus: 'series'
      },
      data: [320, 120]
    },
    {
      name: '已拒绝',
      type: 'bar',
      stack: 'total',
      emphasis: {
        focus: 'series'
      },
      data: [120, 40]
    },
    {
      name: '待审核',
      type: 'bar',
      stack: 'total',
      emphasis: {
        focus: 'series'
      },
      data: [50, 20]
    }
  ]
})

// 热门歌手排行数据
const hotArtistsData = ref([
  { rank: 1, name: '周杰伦', plays: 1235689, trend: 'up' },
  { rank: 2, name: '林俊杰', plays: 1023456, trend: 'up' },
  { rank: 3, name: '陈奕迅', plays: 968542, trend: 'down' },
  { rank: 4, name: '邓紫棋', plays: 842531, trend: 'up' },
  { rank: 5, name: '周深', plays: 756982, trend: 'down' },
])

// 音乐播放趋势图
const playTrendOption = reactive({
  title: {
    text: '音乐播放趋势',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    data: ['播放量'],
    bottom: 'bottom'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '15%',
    top: '15%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '23:59']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '播放量',
      type: 'line',
      smooth: true,
      areaStyle: {},
      emphasis: {
        focus: 'series'
      },
      data: [120, 80, 150, 280, 470, 520, 350]
    }
  ]
})

// 获取数据
function fetchDashboardData() {
  // 这里模拟从后端获取数据
  // 实际开发中，这里需要替换为真实的API调用
  setTimeout(() => {
    stats.value = [
      { label: '歌手总数', value: 156, icon: 'UserFilled', color: '#ffd600' },
      { label: '专辑总数', value: 342, icon: 'CollectionTag', color: '#67c23a' },
      { label: '音乐总数', value: 2648, icon: 'Tickets', color: '#409eff' },
      { label: '分类总数', value: 12, icon: 'List', color: '#e6a23c' }
    ]
  }, 500)
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="item in stats" :key="item.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" :style="{ backgroundColor: item.color }">
            <component :is="item.icon" />
          </div>
          <div class="stat-info">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-value">{{ item.value.toLocaleString() }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 歌曲类型占比饼图 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <v-chart class="chart" :option="musicTypeOption" />
        </el-card>
      </el-col>
      
      <!-- 用户上传趋势图 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <v-chart class="chart" :option="uploadTrendOption" />
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="chart-row">
      <!-- 审核统计图表 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <v-chart class="chart" :option="reviewStatsOption" />
        </el-card>
      </el-col>
      
      <!-- 音乐播放趋势图 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <v-chart class="chart" :option="playTrendOption" />
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 热门歌手排行榜 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover" class="ranking-card">
          <template #header>
            <div class="card-header">
              <span>热门歌手排行</span>
            </div>
          </template>
          <el-table :data="hotArtistsData" style="width: 100%">
            <el-table-column prop="rank" label="排名" width="80">
              <template #default="scope">
                <div class="rank-cell">
                  <div class="rank-number" :class="{'top-three': scope.row.rank <= 3}">
                    {{ scope.row.rank }}
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="歌手名称" />
            <el-table-column prop="plays" label="总播放量">
              <template #default="scope">
                {{ scope.row.plays.toLocaleString() }}
              </template>
            </el-table-column>
            <el-table-column prop="trend" label="趋势" width="80">
              <template #default="scope">
                <el-tag :type="scope.row.trend === 'up' ? 'success' : 'danger'" size="small">
                  {{ scope.row.trend === 'up' ? '上升' : '下降' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  height: 100%;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 12px;
  color: white;
  font-size: 24px;
  margin-right: 16px;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  height: 350px;
}

.chart {
  height: 300px;
}

.ranking-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rank-cell {
  display: flex;
  align-items: center;
  justify-content: center;
}

.rank-number {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background-color: #f2f2f2;
  font-weight: bold;
}

.rank-number.top-three {
  background-color: #ffd600;
  color: white;
}
</style> 