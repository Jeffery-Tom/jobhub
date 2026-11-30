<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'
import { getRole } from '../utils/auth'

const role = getRole()
const loading = ref(true)
const hr = ref(null)
const seeker = ref(null)
const chartEl1 = ref(null)
const chartEl2 = ref(null)
let chart1 = null
let chart2 = null

function onResize() {
  chart1?.resize()
  chart2?.resize()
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
  if (role === 'HR' && hr.value) {
    const positions = hr.value.positions || []
    const titles = positions.map((p) => p.title)

    chart1?.dispose()
    chart1 = echarts.init(chartEl1.value)
    chart1.setOption({
      title: { text: '各职位投递数', left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 50, bottom: 60 },
      xAxis: { type: 'category', data: titles, axisLabel: { interval: 0, rotate: titles.length > 4 ? 25 : 0 } },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: positions.map((p) => p.applyCount), itemStyle: { color: '#409eff' } }]
    })

    chart2?.dispose()
    chart2 = echarts.init(chartEl2.value)
    chart2.setOption({
      title: { text: '各职位浏览量', left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 50, bottom: 60 },
      xAxis: { type: 'category', data: titles, axisLabel: { interval: 0, rotate: titles.length > 4 ? 25 : 0 } },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: positions.map((p) => p.views), itemStyle: { color: '#67c23a' } }]
    })
  } else if (role === 'SEEKER' && seeker.value) {
    const s = seeker.value
    const names = ['待处理', '已查看', '邀约面试', '不合适']
    const values = names.map((n) => s[n] || 0)
    const colors = ['#909399', '#e6a23c', '#67c23a', '#f56c6c']

    chart1?.dispose()
    chart1 = echarts.init(chartEl1.value)
    chart1.setOption({
      title: { text: '投递状态占比', left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [
        {
          type: 'pie',
          radius: ['40%', '62%'],
          center: ['50%', '48%'],
          data: names.map((n, i) => ({ name: n, value: values[i], itemStyle: { color: colors[i] } })),
          label: { formatter: '{b}: {c}' }
        }
      ]
    })

    chart2?.dispose()
    chart2 = echarts.init(chartEl2.value)
    chart2.setOption({
      title: { text: '投递状态数量', left: 'center', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 50, bottom: 40 },
      xAxis: { type: 'category', data: names },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ type: 'bar', data: values, itemStyle: { color: '#409eff' } }]
    })
  }
}

onMounted(load)
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart1?.dispose()
  chart2?.dispose()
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
      <el-row :gutter="16" class="charts">
        <el-col :span="12"><el-card><div ref="chartEl1" class="chart"></div></el-card></el-col>
        <el-col :span="12"><el-card><div ref="chartEl2" class="chart"></div></el-card></el-col>
      </el-row>
      <el-empty v-if="!hr.positions?.length" description="还没有发布职位" :image-size="80" />
    </template>

    <!-- 求职者看板 -->
    <template v-else-if="role === 'SEEKER' && seeker">
      <el-row :gutter="16">
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker.total }}</div><div class="label">投递总数</div></el-card></el-col>
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker['待处理'] }}</div><div class="label">待处理</div></el-card></el-col>
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker['邀约面试'] }}</div><div class="label">邀约面试</div></el-card></el-col>
        <el-col :span="6"><el-card class="stat"><div class="num">{{ seeker['不合适'] }}</div><div class="label">不合适</div></el-card></el-col>
      </el-row>
      <el-row :gutter="16" class="charts">
        <el-col :span="12"><el-card><div ref="chartEl1" class="chart"></div></el-card></el-col>
        <el-col :span="12"><el-card><div ref="chartEl2" class="chart"></div></el-card></el-col>
      </el-row>
      <el-empty v-if="!seeker.total" description="还没有投递记录" :image-size="80" />
    </template>
  </div>
</template>

<style scoped>
.stat { text-align: center; }
.num {
  font-family: var(--font-en); font-size: 34px; font-weight: 800;
  background: linear-gradient(135deg, #f59e0b, #d97706);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.label { color: var(--c-text-2); font-size: 13px; margin-top: 6px; font-weight: 500; }
.charts { margin-top: 20px; }
.chart { width: 100%; height: 320px; }
</style>
