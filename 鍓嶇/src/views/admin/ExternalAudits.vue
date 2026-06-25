<template>
  <div class="page-container">
    <el-card shadow="never">
      <el-form :inline="true">
        <el-form-item label="审核状态">
          <el-select v-model="query.auditStatus" clearable placeholder="全部状态" style="width: 160px">
            <el-option label="待审核" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" clearable placeholder="竞赛名/学生/学号/作品" style="width: 260px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="competitionName" label="竞赛名称" min-width="220" show-overflow-tooltip />
        <el-table-column prop="year" label="年度" width="90" />
        <el-table-column prop="leaderStudentName" label="学生" width="120" />
        <el-table-column prop="workName" label="作品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="awardLevel" label="获奖等级" width="110" />
        <el-table-column prop="externalAuditStatus" label="审核状态" width="110">
          <template #default="{ row }">
            <el-tag :type="auditTagType(row.externalAuditStatus)">{{ auditStatusLabel(row.externalAuditStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submittedAt" label="提交时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.externalAuditStatus === 1" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.externalAuditStatus === 1" type="danger" link @click="handleReject(row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <el-dialog v-model="reviewDialog.visible" :title="reviewDialog.type === 'approve' ? '审核通过' : '审核驳回'" width="480px">
      <el-form label-width="90px">
        <el-form-item label="审核意见">
          <el-input v-model="reviewDialog.comment" type="textarea" :rows="4" placeholder="可选，填写审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="reviewDialog.loading" @click="submitReview">确定</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="系统外申报详情" size="520px">
      <el-descriptions v-if="currentRow" :column="1" border>
        <el-descriptions-item label="竞赛名称">{{ currentRow.competitionName }}</el-descriptions-item>
        <el-descriptions-item label="竞赛简介">{{ currentRow.externalCompetitionDescription || '-' }}</el-descriptions-item>
        <el-descriptions-item label="年度">{{ currentRow.year }}</el-descriptions-item>
        <el-descriptions-item label="学生">{{ currentRow.leaderStudentName }}</el-descriptions-item>
        <el-descriptions-item label="作品">{{ currentRow.workName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="获奖等级">{{ currentRow.awardLevel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="证书材料">
          <template v-if="currentRow.certificateFile">
            <el-button type="primary" link @click="downloadFile(currentRow.certificateFile)">
              {{ currentRow.certificateFile.fileName }}（点击下载）
            </el-button>
          </template>
          <span v-else>未上传</span>
        </el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="auditTagType(currentRow.externalAuditStatus)">{{ auditStatusLabel(currentRow.externalAuditStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核意见">{{ currentRow.externalAuditComment || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { approveExternalSubmission, getExternalSubmissions, rejectExternalSubmission } from '@/api/admin'
import request from '@/utils/request'
import type { Submission, SysFile } from '@/types'

const loading = ref(false)
const tableData = ref<Submission[]>([])

const query = reactive({
  auditStatus: undefined as number | undefined,
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentRow = ref<Submission | null>(null)

const reviewDialog = reactive({
  visible: false,
  type: 'approve' as 'approve' | 'reject',
  targetId: 0,
  comment: '',
  loading: false
})

function auditStatusLabel(status?: number) {
  const map: Record<number, string> = { 1: '待审核', 2: '已通过', 3: '已驳回' }
  return status ? (map[status] || '未知') : '未知'
}

function auditTagType(status?: number): 'warning' | 'success' | 'danger' | 'info' {
  if (status === 1) return 'warning'
  if (status === 2) return 'success'
  if (status === 3) return 'danger'
  return 'info'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getExternalSubmissions({
      current: pagination.current,
      size: pagination.size,
      auditStatus: query.auditStatus,
      keyword: query.keyword || undefined
    })
    tableData.value = res.data.data.records || []
    pagination.total = res.data.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  fetchData()
}

function handleReset() {
  query.auditStatus = undefined
  query.keyword = ''
  handleSearch()
}

function viewDetail(row: Submission) {
  currentRow.value = row
  detailVisible.value = true
}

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

function handleApprove(row: Submission) {
  reviewDialog.visible = true
  reviewDialog.type = 'approve'
  reviewDialog.targetId = row.id
  reviewDialog.comment = ''
}

function handleReject(row: Submission) {
  reviewDialog.visible = true
  reviewDialog.type = 'reject'
  reviewDialog.targetId = row.id
  reviewDialog.comment = ''
}

async function submitReview() {
  reviewDialog.loading = true
  try {
    if (reviewDialog.type === 'approve') {
      await approveExternalSubmission(reviewDialog.targetId, reviewDialog.comment || undefined)
      ElMessage.success('审核通过成功')
    } else {
      await rejectExternalSubmission(reviewDialog.targetId, reviewDialog.comment || undefined)
      ElMessage.success('审核驳回成功')
    }
    reviewDialog.visible = false
    fetchData()
  } finally {
    reviewDialog.loading = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
