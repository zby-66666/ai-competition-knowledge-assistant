<template>
  <div class="page-container">
    <el-card shadow="never">
      <el-form :inline="true">
        <el-form-item label="年度">
          <el-input-number v-model="filters.year" :min="2000" :max="2100" placeholder="可选" controls-position="right" />
        </el-form-item>
        <el-form-item label="学院">
          <el-select v-model="filters.college" clearable filterable placeholder="全部学院" style="width: 220px" @change="handleCollegeChange">
            <el-option v-for="item in collegeOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="filters.major" clearable filterable placeholder="全部专业" style="width: 220px">
            <el-option v-for="item in majorOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="reloadAll">刷新统计</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" v-loading="loading.base">
          <template #header>
            <div class="card-header">
              <span>按学院统计</span>
              <el-button size="small" @click="exportByCollege">导出</el-button>
            </div>
          </template>
          <el-table :data="baseByCollege" size="small" border height="280">
            <el-table-column prop="name" label="学院" min-width="160" />
            <el-table-column prop="count" label="获奖数" width="90" />
            <el-table-column prop="amount" label="奖金" width="110" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" v-loading="loading.base">
          <template #header>
            <div class="card-header">
              <span>按专业统计</span>
              <el-button size="small" @click="exportByMajor">导出</el-button>
            </div>
          </template>
          <el-table :data="baseByMajor" size="small" border height="280">
            <el-table-column prop="name" label="专业" min-width="180" />
            <el-table-column prop="count" label="获奖数" width="90" />
            <el-table-column prop="amount" label="奖金" width="110" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" v-loading="loading.trend">
      <template #header>
        <div class="card-header">
          <span>历年总量与一二三等奖分布</span>
          <el-button size="small" @click="exportLevelTrend">导出</el-button>
        </div>
      </template>
      <v-chart v-if="levelTrend.length" :option="trendOption" autoresize style="height: 320px" />
      <el-empty v-else description="暂无趋势数据" />
    </el-card>

    <el-card shadow="never" v-loading="loading.collegeOverview">
      <template #header>
        <div class="card-header">
          <span>学院全景（某学院某学年）</span>
          <el-button size="small" :disabled="!filters.college" @click="exportCollegeOverview">导出</el-button>
        </div>
      </template>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px">
        当前筛选：{{ filters.college || '未选择学院' }} / {{ filters.year || '全部年度' }}
      </el-alert>
      <el-table :data="collegeOverview" size="small" border>
        <el-table-column prop="competitionName" label="竞赛名称" min-width="220" />
        <el-table-column prop="awardCount" label="获奖数" width="100" />
        <el-table-column prop="awardAmount" label="奖金" width="120" />
      </el-table>
    </el-card>

    <el-card shadow="never" v-loading="loading.student">
      <template #header>
        <div class="card-header">
          <span>学生维度：排名与个人明细</span>
          <div class="header-actions">
            <el-button size="small" @click="exportStudentRanking">导出排名</el-button>
            <el-button type="success" :disabled="!selectedStudentUserId" @click="handleExportStudentDetails">导出当前学生明细</el-button>
          </div>
        </div>
      </template>
      <el-table :data="studentRanking" size="small" border @row-click="handleRankingRowClick" highlight-current-row>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="studentName" label="姓名" width="110" />
        <el-table-column prop="college" label="学院" min-width="160" />
        <el-table-column prop="major" label="专业" min-width="160" />
        <el-table-column prop="awardCount" label="获奖数" width="90" />
        <el-table-column prop="firstPrizeCount" label="一等奖" width="90" />
        <el-table-column prop="secondPrizeCount" label="二等奖" width="90" />
        <el-table-column prop="thirdPrizeCount" label="三等奖" width="90" />
      </el-table>

      <el-divider content-position="left">学生获奖明细</el-divider>
      <el-table :data="studentDetails" size="small" border>
        <el-table-column prop="competitionName" label="竞赛名称" min-width="180" />
        <el-table-column prop="year" label="年度" width="90" />
        <el-table-column prop="workName" label="作品" min-width="140" />
        <el-table-column prop="awardLevel" label="获奖等级" width="110" />
        <el-table-column prop="awardAmount" label="奖金" width="110" />
        <el-table-column prop="statusDesc" label="状态" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import {
  exportStudentAwardDetails,
  getCollegeCompetitionOverview,
  getLevelTrend,
  getStatsByCollege,
  getStatsByMajor,
  getStudentAwardDetails,
  getStudentRanking
} from '@/api/admin'
import type { CollegeCompetitionStatVO, LevelTrendVO, StatVO, StudentAwardDetailVO, StudentRankingVO } from '@/types'
import { useAcademicOptions } from '@/composables/useAcademicOptions'

use([CanvasRenderer, BarChart, LineChart, TooltipComponent, LegendComponent, GridComponent])

const { collegeTree, collegeOptions, loadAcademicOptions } = useAcademicOptions()

const filters = reactive({
  year: undefined as number | undefined,
  college: '',
  major: ''
})

const loading = reactive({
  base: false,
  trend: false,
  collegeOverview: false,
  student: false
})

const baseByCollege = ref<StatVO[]>([])
const baseByMajor = ref<StatVO[]>([])
const levelTrend = ref<LevelTrendVO[]>([])
const collegeOverview = ref<CollegeCompetitionStatVO[]>([])
const studentRanking = ref<StudentRankingVO[]>([])
const studentDetails = ref<StudentAwardDetailVO[]>([])
const selectedStudentUserId = ref<number | null>(null)

const majorOptions = computed(() => {
  const node = collegeTree.value.find(item => item.collegeName === filters.college)
  if (!node) return []
  return (node.majors || []).map(item => item.majorName)
})

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { top: 0 },
  grid: { top: 40, left: 50, right: 20, bottom: 30 },
  xAxis: { type: 'category', data: levelTrend.value.map(item => item.year).reverse() },
  yAxis: { type: 'value' },
  series: [
    { name: '总获奖数', type: 'line', data: levelTrend.value.map(item => item.totalCount).reverse(), smooth: true },
    { name: '一等奖', type: 'bar', data: levelTrend.value.map(item => item.firstPrizeCount).reverse() },
    { name: '二等奖', type: 'bar', data: levelTrend.value.map(item => item.secondPrizeCount).reverse() },
    { name: '三等奖', type: 'bar', data: levelTrend.value.map(item => item.thirdPrizeCount).reverse() }
  ]
}))

function handleCollegeChange() {
  filters.major = ''
}

async function loadBase() {
  loading.base = true
  try {
    const [collegeRes, majorRes] = await Promise.all([
      getStatsByCollege(filters.year),
      getStatsByMajor({ year: filters.year, college: filters.college || undefined })
    ])
    baseByCollege.value = collegeRes.data.data || []
    baseByMajor.value = majorRes.data.data || []
  } finally {
    loading.base = false
  }
}

async function loadTrend() {
  loading.trend = true
  try {
    const res = await getLevelTrend(filters.college || undefined)
    levelTrend.value = res.data.data || []
  } finally {
    loading.trend = false
  }
}

async function loadCollegeOverview() {
  if (!filters.college) {
    collegeOverview.value = []
    return
  }
  loading.collegeOverview = true
  try {
    const res = await getCollegeCompetitionOverview({ college: filters.college, year: filters.year })
    collegeOverview.value = res.data.data || []
  } finally {
    loading.collegeOverview = false
  }
}

async function loadStudentRankingData() {
  loading.student = true
  try {
    const res = await getStudentRanking({
      year: filters.year,
      college: filters.college || undefined,
      major: filters.major || undefined
    })
    studentRanking.value = res.data.data || []
    if (studentRanking.value.length > 0 && !selectedStudentUserId.value) {
      selectedStudentUserId.value = studentRanking.value[0].userId
      await loadStudentDetails(selectedStudentUserId.value)
    } else if (studentRanking.value.length === 0) {
      selectedStudentUserId.value = null
      studentDetails.value = []
    }
  } finally {
    loading.student = false
  }
}

async function loadStudentDetails(studentUserId: number) {
  const res = await getStudentAwardDetails({ studentUserId, year: filters.year })
  studentDetails.value = res.data.data || []
}

async function handleRankingRowClick(row: StudentRankingVO) {
  selectedStudentUserId.value = row.userId
  await loadStudentDetails(row.userId)
}

async function handleExportStudentDetails() {
  if (!selectedStudentUserId.value) {
    ElMessage.warning('请先选择一位学生')
    return
  }
  const res = await exportStudentAwardDetails({ studentUserId: selectedStudentUserId.value, year: filters.year })
  const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `学生获奖明细_${selectedStudentUserId.value}.xlsx`
  a.click()
  window.URL.revokeObjectURL(url)
}

function buildFilterSuffix() {
  const parts: string[] = []
  if (filters.year) parts.push(`year-${filters.year}`)
  if (filters.college) parts.push(`college-${filters.college}`)
  if (filters.major) parts.push(`major-${filters.major}`)
  return parts.length ? `_${parts.join('_')}` : ''
}

function exportCsv(filename: string, headers: string[], rows: Array<Array<string | number | null | undefined>>) {
  if (!rows.length) {
    ElMessage.warning('暂无可导出数据')
    return
  }
  const escapeCell = (value: string | number | null | undefined) => {
    const text = `${value ?? ''}`.replace(/"/g, '""')
    return `"${text}"`
  }
  const csv = [headers.map(escapeCell).join(','), ...rows.map(row => row.map(escapeCell).join(','))].join('\n')
  const blob = new Blob([`\uFEFF${csv}`], { type: 'text/csv;charset=utf-8;' })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${filename}${buildFilterSuffix()}.csv`
  a.click()
  window.URL.revokeObjectURL(url)
}

function exportByCollege() {
  exportCsv('按学院统计', ['学院', '获奖数', '奖金'], baseByCollege.value.map(item => [item.name, item.count, item.amount]))
}

function exportByMajor() {
  exportCsv('按专业统计', ['专业', '获奖数', '奖金'], baseByMajor.value.map(item => [item.name, item.count, item.amount]))
}

function exportLevelTrend() {
  exportCsv(
    '历年等级分布趋势',
    ['年度', '总获奖数', '一等奖', '二等奖', '三等奖'],
    levelTrend.value.map(item => [item.year, item.totalCount, item.firstPrizeCount, item.secondPrizeCount, item.thirdPrizeCount])
  )
}

function exportCollegeOverview() {
  exportCsv(
    '学院全景统计',
    ['竞赛名称', '获奖数', '奖金'],
    collegeOverview.value.map(item => [item.competitionName, item.awardCount, item.awardAmount])
  )
}

function exportStudentRanking() {
  exportCsv(
    '学生排名统计',
    ['学号', '姓名', '学院', '专业', '获奖数', '一等奖', '二等奖', '三等奖'],
    studentRanking.value.map(item => [
      item.studentNo,
      item.studentName,
      item.college,
      item.major,
      item.awardCount,
      item.firstPrizeCount,
      item.secondPrizeCount,
      item.thirdPrizeCount
    ])
  )
}

async function reloadAll() {
  selectedStudentUserId.value = null
  await Promise.all([loadBase(), loadTrend(), loadCollegeOverview(), loadStudentRankingData()])
}

onMounted(async () => {
  await loadAcademicOptions()
  await reloadAll()
})
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 8px;
}
</style>
