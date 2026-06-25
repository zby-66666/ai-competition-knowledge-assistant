<template>
  <div class="page-container">
    <!-- 面包屑导航 -->
    <el-card v-if="competitionYearId" class="breadcrumb-card" shadow="never">
      <el-breadcrumb :separator-icon="ArrowRight">
        <el-breadcrumb-item>
          <el-button type="primary" link @click="goBack">
            <el-icon><Back /></el-icon>
            我的竞赛
          </el-button>
        </el-breadcrumb-item>
        <el-breadcrumb-item>{{ competitionName }} - {{ competitionYear }}</el-breadcrumb-item>
      </el-breadcrumb>
    </el-card>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item v-if="!competitionYearId" label="年度">
          <el-input-number
            v-model="searchForm.year"
            :min="2000"
            :max="2100"
            placeholder="年度"
            clearable
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
            <el-option label="已提交" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 导出栏 -->
    <el-card class="export-card" shadow="never">
      <el-form :inline="true">
        <el-form-item label="选择比赛">
          <el-select
            v-model="exportForm.competitionYearIds"
            multiple
            collapse-tags
            collapse-tags-tooltip
            placeholder="请选择要导出的比赛"
            style="width: 400px"
          >
            <el-option
              v-for="item in competitionYearOptions"
              :key="item.competitionYearId"
              :label="`${item.competitionName} (${item.year})`"
              :value="item.competitionYearId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="导出状态">
          <el-select v-model="exportForm.status" style="width: 120px">
            <el-option label="已通过" value="2" />
            <el-option label="已提交" value="1" />
            <el-option label="已驳回" value="3" />
            <el-option label="全部" value="all" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button 
            type="success" 
            :icon="Download" 
            :loading="exportLoading"
            :disabled="exportForm.competitionYearIds.length === 0"
            @click="handleExport"
          >
            导出Excel
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="leaderStudentName" label="学生姓名" width="100" />
        <el-table-column v-if="!competitionYearId" prop="competitionName" label="竞赛名称" min-width="180" show-overflow-tooltip />
        <el-table-column v-if="!competitionYearId" prop="year" label="年度" width="80" />
        <el-table-column prop="workName" label="作品名称" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">{{ row.workName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="awardLevel" label="获奖等级" width="100">
          <template #default="{ row }">{{ row.awardLevel || '-' }}</template>
        </el-table-column>
        <el-table-column prop="awardAmount" label="奖金(元)" width="100">
          <template #default="{ row }">
            {{ row.awardAmount?.toLocaleString() || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }: { row: Submission }">
            <el-tag :type="statusMap[row.status]?.type">
              {{ statusMap[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submittedAt" label="提交时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }: { row: Submission }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <template v-if="row.status === 1">
              <el-button type="success" link @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" link @click="handleReject(row)">驳回</el-button>
            </template>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无数据" />
        </template>
      </el-table>

      <!-- 分页 -->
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

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="申报详情" size="550px">
      <template v-if="currentRow">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="学生姓名">{{ currentRow.leaderStudentName }}</el-descriptions-item>
          <el-descriptions-item label="竞赛名称">{{ currentRow.competitionName }}</el-descriptions-item>
          <el-descriptions-item label="年度">{{ currentRow.year }}</el-descriptions-item>
          <el-descriptions-item label="作品名称">{{ currentRow.workName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="获奖时间">{{ currentRow.awardTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="获奖类别">{{ currentRow.awardCategory || '-' }}</el-descriptions-item>
          <el-descriptions-item label="获奖等级">{{ currentRow.awardLevel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="奖金">{{ currentRow.awardAmount?.toLocaleString() || '-' }} 元</el-descriptions-item>
          <el-descriptions-item label="指导教师">{{ currentRow.guidanceTeacherName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="指导教师学院">{{ currentRow.guidanceTeacherCollege || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusMap[currentRow.status]?.type">
              {{ statusMap[currentRow.status]?.label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="证书文件">
            <template v-if="currentRow.certificateFile">
              <el-image
                v-if="isImage(currentRow.certificateFile.contentType) && certificateImageUrl"
                :src="certificateImageUrl"
                :preview-src-list="[certificateImageUrl]"
                fit="contain"
                style="max-width: 200px; max-height: 150px"
              />
              <el-button 
                v-else 
                type="primary" 
                link 
                @click="downloadFile(currentRow.certificateFile)"
              >
                {{ currentRow.certificateFile.fileName }} (点击下载)
              </el-button>
            </template>
            <span v-else>未上传</span>
          </el-descriptions-item>
          <el-descriptions-item label="申报备注">{{ currentRow.submissionNote || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核意见">{{ currentRow.reviewComment || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ currentRow.reviewedAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentRow.submittedAt || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 团队成员 -->
        <div v-if="currentRow.members && currentRow.members.length > 0" style="margin-top: 16px">
          <h4>团队成员</h4>
          <el-table :data="currentRow.members" border size="small">
            <el-table-column prop="name" label="姓名" />
            <el-table-column prop="studentNo" label="学号" />
            <el-table-column prop="college" label="学院" />
            <el-table-column prop="isLeader" label="负责人" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isLeader" type="success" size="small">是</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 审核操作 -->
        <div v-if="currentRow.status === 1" class="drawer-actions">
          <el-button type="success" size="large" @click="handleApprove(currentRow)">通过</el-button>
          <el-button type="danger" size="large" @click="handleReject(currentRow)">驳回</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 驳回弹窗 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="驳回申报"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules">
        <el-form-item label="驳回原因" prop="comment" label-width="80px">
          <el-input
            v-model="rejectForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入驳回原因（必填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitLoading" @click="confirmReject">
          确认驳回
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Download, ArrowRight, Back } from '@element-plus/icons-vue'
import { 
  getReviewSubmissions, 
  approveSubmission, 
  rejectSubmission,
  getCompetitionYearOptions,
  exportSubmissions,
  type CompetitionYearOption
} from '@/api/reviewer'
import request from '@/utils/request'
import type { Submission, SysFile } from '@/types'
import { SubmissionStatusMap } from '@/types'

const route = useRoute()
const router = useRouter()

// 从路由获取竞赛信息
const competitionYearId = computed(() => {
  const id = route.query.competitionYearId
  return id ? Number(id) : undefined
})
const competitionName = computed(() => route.query.competitionName as string || '')
const competitionYear = computed(() => route.query.year as string || '')

const loading = ref(false)
const tableData = ref<Submission[]>([])
const statusMap = SubmissionStatusMap

const searchForm = reactive({
  year: undefined as number | undefined,
  status: undefined as number | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 导出相关
const competitionYearOptions = ref<CompetitionYearOption[]>([])
const exportLoading = ref(false)
const exportForm = reactive({
  competitionYearIds: [] as number[],
  status: '2' // 默认导出已通过
})

// 详情抽屉
const drawerVisible = ref(false)
const currentRow = ref<Submission | null>(null)
const certificateImageUrl = ref<string>('')

// 驳回弹窗
const rejectDialogVisible = ref(false)
const submitLoading = ref(false)
const rejectFormRef = ref<FormInstance>()
const rejectForm = reactive({ comment: '' })
const rejectRules: FormRules = {
  comment: [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
}

function goBack() {
  router.push('/reviewer/competitions')
}

function isImage(contentType?: string): boolean {
  return contentType?.startsWith('image/') || false
}

// 加载证书图片
async function loadCertificateImage(file: SysFile) {
  if (!isImage(file.contentType)) {
    certificateImageUrl.value = ''
    return
  }
  try {
    const res = await request.get(`/files/${file.id}`, { responseType: 'blob' })
    certificateImageUrl.value = URL.createObjectURL(res.data)
  } catch (e) {
    certificateImageUrl.value = ''
  }
}

// 下载文件
async function downloadFile(file: SysFile) {
  try {
    const res = await request.get(`/files/${file.id}`, { responseType: 'blob' })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = file.fileName
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

// 监听抽屉关闭，清理 blob URL
watch(drawerVisible, (val) => {
  if (!val && certificateImageUrl.value) {
    URL.revokeObjectURL(certificateImageUrl.value)
    certificateImageUrl.value = ''
  }
})

// 加载比赛下拉选项
async function fetchCompetitionYearOptions() {
  try {
    const res = await getCompetitionYearOptions()
    competitionYearOptions.value = res.data.data || []
    // 如果有指定竞赛，默认选中该竞赛；否则全选
    if (competitionYearId.value) {
      exportForm.competitionYearIds = [competitionYearId.value]
    } else if (competitionYearOptions.value.length > 0) {
      exportForm.competitionYearIds = competitionYearOptions.value.map(c => c.competitionYearId)
    }
  } catch (e) {
    console.warn('获取比赛选项失败')
  }
}

// 导出Excel
async function handleExport() {
  if (exportForm.competitionYearIds.length === 0) {
    ElMessage.warning('请选择要导出的比赛')
    return
  }
  
  exportLoading.value = true
  try {
    const res = await exportSubmissions({
      competitionYearIds: exportForm.competitionYearIds,
      status: exportForm.status
    })
    
    // 从 Content-Disposition 解析文件名
    const contentDisposition = res.headers['content-disposition']
    let fileName = '导出数据.xlsx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename\*?=(?:UTF-8'')?([^;\n]+)/i)
      if (match && match[1]) {
        fileName = decodeURIComponent(match[1].replace(/['"]/g, ''))
      }
    }
    
    // 下载文件
    const blob = new Blob([res.data], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = fileName
    a.click()
    URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getReviewSubmissions({
      current: pagination.current,
      size: pagination.size,
      year: searchForm.year,
      status: searchForm.status,
      competitionYearId: competitionYearId.value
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
  searchForm.status = undefined
  handleSearch()
}

function handleDetail(row: Submission) {
  currentRow.value = row
  drawerVisible.value = true
  // 加载证书图片
  if (row.certificateFile) {
    loadCertificateImage(row.certificateFile)
  }
}

async function handleApprove(row: Submission) {
  try {
    await ElMessageBox.confirm('确定要通过该申报吗？', '提示', { type: 'info' })
    await approveSubmission(row.id)
    ElMessage.success('审核通过')
    drawerVisible.value = false
    fetchData()
  } catch (error) {
    // 取消或错误
  }
}

function handleReject(row: Submission) {
  currentRow.value = row
  rejectForm.comment = ''
  rejectDialogVisible.value = true
}

async function confirmReject() {
  if (!rejectFormRef.value || !currentRow.value) return
  
  await rejectFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      await rejectSubmission(currentRow.value!.id, rejectForm.comment)
      ElMessage.success('已驳回')
      rejectDialogVisible.value = false
      drawerVisible.value = false
      fetchData()
    } catch (error) {
      // 错误已在拦截器处理
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  fetchData()
  fetchCompetitionYearOptions()
})

// 监听路由变化，重新加载数据
watch(() => route.query.competitionYearId, () => {
  pagination.current = 1
  fetchData()
  fetchCompetitionYearOptions()
})
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.breadcrumb-card {
  padding: 8px 16px;
}

.breadcrumb-card :deep(.el-card__body) {
  padding: 12px;
}

.search-card {
  padding: 8px;
}

.search-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.export-card {
  padding: 8px;
}

.export-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.drawer-actions {
  margin-top: 24px;
  display: flex;
  gap: 16px;
  justify-content: center;
}
</style>
