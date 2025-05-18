<script setup lang="ts">
import { ref } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, TitleComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'

use([CanvasRenderer, BarChart, LineChart, GridComponent, TooltipComponent, TitleComponent, LegendComponent])

const barOption = ref({
  title: { text: '热门音乐排行榜', left: 'center' },
  tooltip: {},
  xAxis: { type: 'category', data: ['七里香', '光年之外', '稻香', '演员', '平凡之路'] },
  yAxis: { type: 'value' },
  series: [
    { name: '播放次数', type: 'bar', data: [1200, 1100, 900, 800, 700], itemStyle: { color: '#2563eb' } }
  ]
})

const lineOption = ref({
  title: { text: '播放量统计（日/周/月）', left: 'center' },
  tooltip: {},
  legend: { data: ['日', '周', '月'], top: 30 },
  xAxis: { type: 'category', data: ['1号', '2号', '3号', '4号', '5号', '6号', '7号'] },
  yAxis: { type: 'value' },
  series: [
    { name: '日', type: 'line', data: [120, 132, 101, 134, 90, 230, 210] },
    { name: '周', type: 'line', data: [220, 182, 191, 234, 290, 330, 310] },
    { name: '月', type: 'line', data: [150, 232, 201, 154, 190, 330, 410] }
  ]
})
</script>

<template>
  <el-card class="mb-4">
    <h2>热门音乐排行榜</h2>
    <v-chart :option="barOption" style="height: 320px;" autoresize />
  </el-card>
  <el-card>
    <h2>播放量统计（日/周/月）</h2>
    <v-chart :option="lineOption" style="height: 320px;" autoresize />
  </el-card>
</template> 