<template>
  <div class="page-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="年度">
          <el-input-number
            v-model="searchForm.year"
            :min="2000"
            :max="2100"
            placeholder="年度"
            clearable
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="学院">
          <el-select
            v-model="searchForm.college"
            placeholder="全部学院"
            clearable
            filterable
            style="width: 220px"
          >
            <el-option
              v-for="item in collegeOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已提交" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="leaderStudentName" label="学生姓名" width="100" />
        <el-table-column prop="leaderStudentCollege" label="学院" width="150" show-overflow-tooltip />
        <el-table-column prop="competitionName" label="竞赛名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="year" label="年度" width="80" />
        <el-table-column prop="awardLevel" label="获奖等级" width="100" />
        <el-table-column prop="awardAmount" label="奖金(元)" width="100">
          <template #default="{ row }: { row: AwardSummary }">
            {{ row.awardAmount?.toLocaleString() || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }: { row: AwardSummary }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.statusDesc || getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submittedAt" label="提交时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }: { row: AwardSummary }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无数据" />
        </template>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <el-drawer v-model="drawerVisible" title="申报详情" size="500px">
      <el-descriptions v-if="currentRow" :column="1" border>
        <el-descriptions-item label="学生姓名">{{ currentRow.leaderStudentName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ currentRow.leaderStudentNo }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ currentRow.leaderStudentCollege }}</el-descriptions-item>
        <el-descriptions-item label="竞赛名称">{{ currentRow.competitionName }}</el-descriptions-item>
        <el-descriptions-item label="年度">{{ currentRow.year }}</el-descriptions-item>
        <el-descriptions-item label="作品名称">{{ currentRow.workName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="获奖时间">{{ currentRow.awardTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="获奖类别">{{ currentRow.awardCategory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="获奖等级">{{ currentRow.awardLevel }}</el-descriptions-item>
        <el-descriptions-item label="奖金">{{ currentRow.awardAmount?.toLocaleString() || '-' }} 元</el-descriptions-item>
        <el-descriptions-item label="指导教师">{{ currentRow.guidanceTeacherName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="指导教师学院">{{ currentRow.guidanceTeacherCollege || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRow.status)">
            {{ currentRow.statusDesc || getStatusLabel(currentRow.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核教师">{{ currentRow.reviewerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ currentRow.reviewedAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentRow.submittedAt || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Refresh, Search } from '@element-plus/icons-vue'
import { exportAwards, getAwards } from '@/api/admin'
import { useAcademicOptions } from '@/composables/useAcademicOptions'
import type { AwardSummary } from '@/types'
import { SubmissionStatus, SubmissionStatusMap } from '@/types'

const loading = ref(false)
const tableData = ref<AwardSummary[]>([])
const { collegeOptions, loadAcademicOptions } = useAcademicOptions()

const searchForm = reactive({
  year: undefined as number | undefined,
  college: '',
  status: undefined as number | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const drawerVisible = ref(false)
const currentRow = ref<AwardSummary | null>(null)

function getStatusType(status: number): 'info' | 'warning' | 'success' | 'danger' {
  return SubmissionStatusMap[status as SubmissionStatus]?.type || 'info'
}

function getStatusLabel(status: number): string {
  return SubmissionStatusMap[status as SubmissionStatus]?.label || '未知'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getAwards({
      current: pagination.current,
      size: pagination.size,
      year: searchForm.year,
      college: searchForm.college || undefined,
      status: searchForm.status
    })
    tableData.value = res.data.data.records
    pagination.total = res.data.data.total
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchData()
}

function handleReset() {
  searchForm.year = undefined
  searchForm.college = ''
  searchForm.status = undefined
  handleSearch()
}

async function handleExport() {
  try {
    ElMessage.info('正在导出...')
    const res = await exportAwards({
      year: searchForm.year,
      college: searchForm.college || undefined,
      status: searchForm.status
    })

    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `获奖汇总_${new Date().toLocaleDateString()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)

    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

function handleDetail(row: AwardSummary) {
  currentRow.value = row
  drawerVisible.value = true
}

onMounted(() => {
  loadAcademicOptions()
  fetchData()
})
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-card {
  padding: 8px;
}

.search-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.table-card {
  flex: 1;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
