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
import { getDashboardStats, getHotArtistsRanking } from '../../api/modules/dashboard'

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
  { label: '歌手总数', value: 0, icon: 'UserFilled', color: '#ffd600' },
  { label: '专辑总数', value: 0, icon: 'CollectionTag', color: '#67c23a' },
  { label: '音乐总数', value: 0, icon: 'Tickets', color: '#409eff' },
])


// 热门歌手排行数据
const hotArtistsData = ref([])

// 获取热门歌手排行数据
async function fetchHotArtistsRanking() {
  try {
    const res = await getHotArtistsRanking()
    console.log(res)
    // 假设返回数据结构为 [{ name, plays, rank }]
    hotArtistsData.value = (res || []).map((item: any, idx: number) => ({
      rank: item.top ?? idx + 1,
      title: item.title,
      name: item.artistName,
      plays: item.playTimes,
    }))
    console.log('hotArtistsData.value',hotArtistsData.value)
  } catch (error) {
    // 失败时可以保留默认值或提示
  }
}

onMounted(() => {
  fetchDashboardData()
  fetchHotArtistsRanking()
})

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
async function fetchDashboardData() {
  try {
    const res = await getDashboardStats()
    // 假设返回数据结构为 { artistCount, albumCount, musicCount, categoryCount }
    stats.value = [
      { label: '歌手总数', value: res.artistsNum, icon: 'UserFilled', color: '#ffd600' },
      { label: '专辑总数', value: res.albumsNum, icon: 'CollectionTag', color: '#67c23a' },
      { label: '音乐总数', value: res.musicNum, icon: 'Tickets', color: '#409eff' },
    ]
  } catch (error) {
    // 失败时可以保留默认值或提示
  }
}
</script>

<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="7" v-for="item in stats" :key="item.label">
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
    
    <!-- 热门歌手排行榜 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="21">
        <el-card shadow="hover" class="ranking-card">
          <template #header>
            <div class="card-header">
              <span>热门歌区排行</span>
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
             <el-table-column prop="title" label="歌曲名称" />
            <el-table-column prop="name" label="歌手名称" />
            <el-table-column prop="plays" label="总播放量">
              <template #default="scope">
                {{ scope.row.plays.toLocaleString() }}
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