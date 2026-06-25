<template>
  <div class="page-container">
    <!-- 数据表格 -->
    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="competitionName" label="竞赛名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="来源" width="100">
          <template #default="{ row }: { row: Submission }">
            <el-tag :type="row.sourceType === 'EXTERNAL' ? 'warning' : 'success'">
              {{ row.sourceType === 'EXTERNAL' ? '系统外' : '目录内' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="year" label="年度" width="80" />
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
        <el-table-column label="系统外审核" width="120">
          <template #default="{ row }: { row: Submission }">
            <span v-if="row.sourceType !== 'EXTERNAL'">-</span>
            <el-tag v-else :type="row.externalAuditStatus === 2 ? 'success' : (row.externalAuditStatus === 3 ? 'danger' : 'warning')">
              {{ row.externalAuditStatus === 2 ? '已通过' : (row.externalAuditStatus === 3 ? '已驳回' : '待审核') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }: { row: Submission }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="canEdit(row.status)"
              type="warning"
              link
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === SubmissionStatus.DRAFT"
              type="danger"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
            <el-button
              v-if="row.status === SubmissionStatus.SUBMITTED"
              type="warning"
              link
              @click="handleWithdraw(row)"
            >
              撤回
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无申报记录">
            <el-button type="primary" @click="goToCompetitions">去申报</el-button>
          </el-empty>
        </template>
      </el-table>
    </el-card>

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="申报详情" size="550px">
      <template v-if="currentRow">
        <!-- 驳回意见 -->
        <el-alert
          v-if="currentRow.status === 3 && currentRow.reviewComment"
          type="error"
          :closable="false"
          style="margin-bottom: 16px"
        >
          <template #title>
            <strong>驳回意见：</strong>{{ currentRow.reviewComment }}
          </template>
        </el-alert>

        <el-descriptions :column="1" border>
          <el-descriptions-item label="来源">
            {{ currentRow.sourceType === 'EXTERNAL' ? '系统外申报' : '目录内申报' }}
          </el-descriptions-item>
          <el-descriptions-item label="竞赛名称">{{ currentRow.competitionName }}</el-descriptions-item>
          <el-descriptions-item label="年度">{{ currentRow.year }}</el-descriptions-item>
          <el-descriptions-item label="作品名称">{{ currentRow.workName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="获奖时间">{{ currentRow.awardTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="获奖类别">{{ currentRow.awardCategory || '-' }}</el-descriptions-item>
          <el-descriptions-item label="获奖等级">{{ currentRow.awardLevel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="奖金">{{ currentRow.awardAmount?.toLocaleString() || '-' }} 元</el-descriptions-item>
          <el-descriptions-item label="指导教师">{{ currentRow.guidanceTeacherName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusMap[currentRow.status]?.type">
              {{ statusMap[currentRow.status]?.label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="证书文件">
            <span v-if="currentRow.certificateFile">
              {{ currentRow.certificateFile.fileName }}
            </span>
            <span v-else>未上传</span>
          </el-descriptions-item>
          <el-descriptions-item label="申报备注">{{ currentRow.submissionNote || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核教师">{{ currentRow.reviewerName || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="currentRow.sourceType === 'EXTERNAL'" label="系统外审核意见">
            {{ currentRow.externalAuditComment || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ currentRow.reviewedAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentRow.submittedAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentRow.createdAt }}</el-descriptions-item>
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

        <!-- 操作按钮 -->
        <div v-if="canEdit(currentRow.status)" style="margin-top: 20px; text-align: center">
          <el-button type="primary" @click="handleEdit(currentRow)">编辑申报</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMySubmissions, getSubmissionById, deleteSubmission, withdrawSubmission } from '@/api/student'
import type { Submission } from '@/types'
import { SubmissionStatus, SubmissionStatusMap } from '@/types'

const router = useRouter()
const loading = ref(false)
const tableData = ref<Submission[]>([])
const statusMap = SubmissionStatusMap

// 详情抽屉
const drawerVisible = ref(false)
const currentRow = ref<Submission | null>(null)

// 判断是否可编辑（草稿或已驳回）
function canEdit(status: SubmissionStatus): boolean {
  return status === SubmissionStatus.DRAFT || status === SubmissionStatus.REJECTED
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMySubmissions()
    tableData.value = res.data.data
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

async function handleDetail(row: Submission) {
  try {
    const res = await getSubmissionById(row.id)
    currentRow.value = res.data.data
    drawerVisible.value = true
  } catch (e) {
    currentRow.value = row
    drawerVisible.value = true
  }
}

function handleEdit(row: Submission) {
  router.push(`/student/submissions/${row.id}/edit`)
}

async function handleDelete(row: Submission) {
  try {
    await ElMessageBox.confirm('确定删除该草稿？删除后不可恢复', '提示', { type: 'warning' })
    await deleteSubmission(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {}
}

async function handleWithdraw(row: Submission) {
  try {
    await ElMessageBox.confirm('确定撤回该申报？撤回后将变为草稿状态', '提示', { type: 'warning' })
    await withdrawSubmission(row.id)
    ElMessage.success('撤回成功')
    fetchData()
  } catch (e) {}
}

function goToCompetitions() {
  router.push('/student/competitions')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
</style>
