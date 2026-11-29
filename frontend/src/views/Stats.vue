<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'
import { getRole } from '../utils/auth'

const role = getRole()
const loading = ref(true)
const hr = ref(null)
const seeker = ref(null)
const chartEl = ref(null)
let chart = null

function onResize() {
  chart?.resize()
}

async function load() {
  loading.value = true
  try {
    if (role === 'HR') {
      hr.value = await request.get('/stats/hr')
    } else {
      seeker.value = await request.get('/stats/seeker')
    }
    await nextTick()
    render()
    window.addEventListener('resize', onResize)
  } finally {
    loading.value = false
  }
}

function render() {
  if (!chartEl.value) return
  chart?.dispose()
  chart = echarts.init(chartEl.value)

  if (role === 'HR' && hr.value) {
    const positions = hr.value.positions || []
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['投递数', '浏览量'] },
      grid: { left: 40, right: 20, top: 40, bottom: 60 },
      xAxis: {
        type: 'category',
        data: positions.map((p) => p.title),
        axisLabel: { interval: 0, rotate: positions.length > 4 ? 25 : 0 }
      },
      yAxis: { type: 'value' },
      series: [
        { name: '投递数', type: 'bar', data: positions.map((p) => p.applyCount), itemStyle: { color: '#409eff' } },
        { name: '浏览量', type: 'bar', data: positions.map((p) => p.views), itemStyle: { color: '#67c23a' } }
      ]
    })
  } else if (seeker.value) {
    const s = seeker.value
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [
        {
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['50%', '45%'],
          data: [
            { name: '待处理', value: s['待处理'] || 0, itemStyle: { color: '#909399' } },
            { name: '已查看', value: s['已查看'] || 0, itemStyle: { color: '#e6a23c' } },
            { name: '邀约面试', value: s['邀约面试'] || 0, itemStyle: { color: '#67c23a' } },
            { name: '不合适', value: s['不合适'] || 0, itemStyle: { color: '#f56c6c' } }
          ],
          label: { formatter: '{b}: {c}' }
        }
      ]
    })
  }
}

onMounted(load)
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
})
</script>

<template>
  <div v-loading="loading">
    <!-- HR 看板 -->
    <template v-if="role === 'HR' && hr">
      <el-row :gutter="16">
        <el-col :span="8"><el-card class="stat"><div class="num">{{ hr.positionCount }}</div><div class="label">职位总数</div></el-card></el-col>
        <el-col :span="8"><el-card class="stat"><div class="num">{{ hr.totalViews }}</div><div class="label">总浏览量</div></el-card></el-col>
        <el-col :span="8"><el-card class="stat"><div class="num">{{ hr.totalApply }}</div><div class="label">总投递数</div></el-card></el-col>
      </el-row>
      <el-card class="chart-card">
        <h4>各职位投递 / 浏览对比</h4>
        <div ref="chartEl" class="chart"></div>
        <el-empty v-if="!hr.positions?.length" description="还没有发布职位" :image-size="80" />
      </el-card>
    </template>

    <!-- 求职者看板 -->
    <template v-else-if="role === 'SEEKER' && seeker">
      <el-row :gutter="16">
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker.total }}</div><div class="label">投递总数</div></el-card></el-col>
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker['待处理'] }}</div><div class="label">待处理</div></el-card></el-col>
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker['邀约面试'] }}</div><div class="label">邀约面试</div></el-card></el-col>
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker['不合适'] }}</div><div class="label">不合适</div></el-card></el-col>
      </el-row>
      <el-card class="chart-card">
        <h4>投递状态分布</h4>
        <div ref="chartEl" class="chart"></div>
        <el-empty v-if="!seeker.total" description="还没有投递记录" :image-size="80" />
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.stat { text-align: center; }
.num { font-size: 32px; font-weight: 700; color: #409eff; }
.label { color: #909399; font-size: 13px; margin-top: 6px; }
.chart-card { margin-top: 16px; }
h4 { margin: 0 0 8px; }
.chart { width: 100%; height: 340px; }
</style>
