<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import * as echarts from 'echarts'
import request from '../utils/request'
import { fetchSSE } from '../utils/sse'

const route = useRoute()
const id = route.params.id

const loading = ref(true)
const analyzing = ref(false)
const progress = ref(0)
const stepMsg = ref('')
const errorMsg = ref('')
const report = ref(null)
const targetPosition = ref('')
const chartEl = ref(null)
let chart = null

// 每个 step 事件对应进度条位置与文案兜底
const stepMap = {
  parsing: { p: 10, msg: '正在解析简历...' },
  market_research: { p: 30, msg: '正在联网搜索市场要求...' },
  project_review: { p: 45, msg: '正在审查项目经历...' },
  layout_audit: { p: 55, msg: '正在审查排版...' },
  skill_match: { p: 70, msg: '正在对标岗位技能...' },
  scoring: { p: 85, msg: '正在四维度评分...' },
  editing: { p: 95, msg: '总编汇总报告中...' }
}

const priorityType = { 高: 'danger', 中: 'warning', 低: 'info' }

onMounted(load)
onBeforeUnmount(() => chart?.dispose())

async function load() {
  loading.value = true
  try {
    const meta = await request.get(`/api/resume/report/${id}`)
    targetPosition.value = meta.targetPosition || ''
    if (meta.status === 'DONE' && meta.report) {
      showReport(meta.report)
    } else if (meta.status === 'UPLOADED') {
      startAnalyze() // 上传后首次进入，自动开始
    }
    // ANALYZING（刷新/中断过）或 FAILED：显示"开始/重新分析"按钮
  } catch {
    errorMsg.value = '加载分析记录失败'
  } finally {
    loading.value = false
  }
}

async function startAnalyze() {
  analyzing.value = true
  errorMsg.value = ''
  report.value = null
  progress.value = 5
  stepMsg.value = '正在连接 AI 服务...'

  try {
    let finalReport = null
    await fetchSSE(`/api/resume/analyze/${id}`, {
      onEvent(event, data) {
        if (event === 'step') {
          const s = stepMap[data.step]
          if (s) {
            progress.value = s.p
            stepMsg.value = data.message || s.msg
          }
        } else if (event === 'done') {
          finalReport = data.report
        } else if (event === 'error') {
          errorMsg.value = data.message || '分析失败'
        }
      }
    })

    if (finalReport) {
      progress.value = 100
      // Java 已在 done 帧自行落库；这里仅作幂等兜底，静默失败，不阻塞展示
      request.post(`/api/resume/report/${id}`, finalReport, { silent: true }).catch(() => {})
      analyzing.value = false // 先切回报告视图，chart 容器才会进 DOM
      await showReport(finalReport)
    } else if (!errorMsg.value) {
      errorMsg.value = '分析未返回结果，请重试'
    }
  } catch {
    errorMsg.value = 'AI 服务不可用，请确认 Python 服务已启动'
  } finally {
    analyzing.value = false
  }
}

async function showReport(r) {
  report.value = r
  if (!targetPosition.value && r.target_position) targetPosition.value = r.target_position
  await nextTick()
  renderChart()
}

function renderChart() {
  if (!chartEl.value || !report.value) return
  chart?.dispose()
  chart = echarts.init(chartEl.value)
  const s = report.value.scores || {}
  chart.setOption({
    radar: {
      indicator: [
        { name: '完整性', max: 100 },
        { name: '专业性', max: 100 },
        { name: '匹配度', max: 100 },
        { name: '排版', max: 100 }
      ],
      radius: '65%'
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: [s.completeness ?? 0, s.professional ?? 0, s.match ?? 0, s.layout ?? 0],
            name: '四维评分',
            areaStyle: { opacity: 0.25 },
            lineStyle: { color: '#409eff' },
            itemStyle: { color: '#409eff' }
          }
        ]
      }
    ]
  })
}
</script>

<template>
  <div>
    <!-- 分析中 -->
    <el-card v-if="analyzing">
      <h3>正在分析简历…</h3>
      <el-progress :percentage="progress" :stroke-width="14" :duration="1" />
      <p class="current">{{ stepMsg }}</p>
      <p class="hint">约 20-40 秒，完成后自动展示报告</p>
    </el-card>

    <!-- 出错 -->
    <el-card v-else-if="errorMsg">
      <el-alert :title="errorMsg" type="error" :closable="false" show-icon />
      <el-button type="primary" class="retry" @click="startAnalyze">重新分析</el-button>
    </el-card>

    <!-- 未分析（刷新中断 / 失败后） -->
    <el-card v-else-if="!report && !loading">
      <el-empty description="该简历还未完成分析">
        <el-button type="primary" @click="startAnalyze">开始分析</el-button>
      </el-empty>
    </el-card>

    <!-- 报告 -->
    <template v-else-if="report">
      <el-row :gutter="16">
        <el-col :span="14">
          <el-card class="score-card">
            <div class="score-line">
              <div>
                <p class="label">综合评分</p>
                <p class="total">{{ report.scores?.total ?? '-' }}</p>
                <p class="target" v-if="targetPosition">目标岗位：{{ targetPosition }}</p>
              </div>
              <div ref="chartEl" class="chart"></div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="10">
          <el-card>
            <div class="dims">
              <div class="dim"><span>完整性</span><b>{{ report.scores?.completeness ?? '-' }}</b></div>
              <div class="dim"><span>专业性</span><b>{{ report.scores?.professional ?? '-' }}</b></div>
              <div class="dim"><span>匹配度</span><b>{{ report.scores?.match ?? '-' }}</b></div>
              <div class="dim"><span>排版</span><b>{{ report.scores?.layout ?? '-' }}</b></div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card v-if="report.summary">
        <h4>📋 总评</h4>
        <p class="summary">{{ report.summary }}</p>
      </el-card>

      <el-card v-if="report.highlights?.length">
        <h4>✨ 简历亮点</h4>
        <el-tag v-for="(h, i) in report.highlights" :key="i" type="success" class="highlight">
          {{ h }}
        </el-tag>
      </el-card>

      <el-card v-if="report.suggestions?.length">
        <h4>🛠 优化建议（按优先级）</h4>
        <div v-for="(s, i) in report.suggestions" :key="i" class="suggestion">
          <div class="s-head">
            <el-tag :type="priorityType[s.priority] || 'info'" size="small">{{ s.priority }}优先</el-tag>
            <el-tag size="small" effect="plain">{{ s.category }}</el-tag>
          </div>
          <p class="problem">⚠ {{ s.problem }}</p>
          <p class="advice">✓ {{ s.advice }}</p>
        </div>
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.current { font-size: 15px; color: #409eff; margin: 16px 0 4px; }
.hint { color: #909399; font-size: 12px; }
.retry { margin-top: 16px; }
.score-line { display: flex; align-items: center; justify-content: space-between; }
.label { color: #909399; margin: 0; font-size: 13px; }
.total { font-size: 56px; font-weight: 700; color: #409eff; margin: 4px 0; }
.target { color: #606266; font-size: 13px; margin: 0; }
.chart { width: 320px; height: 260px; }
.dims { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.dim {
  display: flex; flex-direction: column; align-items: center;
  padding: 18px 0; background: #f5f7fa; border-radius: 8px;
}
.dim span { color: #909399; font-size: 13px; }
.dim b { font-size: 26px; color: #303133; margin-top: 6px; }
h4 { margin: 4px 0 12px; }
.summary { line-height: 1.8; margin: 0; }
.highlight { margin: 0 8px 8px 0; }
.suggestion { border-top: 1px dashed #e4e7ed; padding: 12px 0; }
.suggestion:first-of-type { border-top: none; }
.s-head { display: flex; gap: 8px; margin-bottom: 8px; }
.problem { margin: 0 0 6px; color: #606266; }
.advice { margin: 0; color: #67c23a; }
</style>
