<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <span>操作日志</span>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="模块">
          <el-select v-model="searchForm.module" placeholder="全部" clearable style="width: 140px">
            <el-option label="申报" value="SUBMISSION" />
            <el-option label="竞赛" value="COMPETITION" />
            <el-option label="竞赛年度" value="COMPETITION_YEAR" />
            <el-option label="用户" value="USER" />
            <el-option label="字典" value="DICT" />
          </el-select>
        </el-form-item>
        <el-form-item label="动作">
          <el-select v-model="searchForm.action" placeholder="全部" clearable style="width: 140px">
            <el-option label="创建" value="CREATE" />
            <el-option label="更新" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="通过" value="APPROVE" />
            <el-option label="驳回" value="REJECT" />
            <el-option label="提交" value="SUBMIT" />
            <el-option label="撤回" value="WITHDRAW" />
            <el-option label="导出" value="EXPORT" />
            <el-option label="启用" value="ENABLE" />
            <el-option label="禁用" value="DISABLE" />
            <el-option label="重置密码" value="RESET_PASSWORD" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="createdAt" label="时间" width="180" />
        <el-table-column label="操作描述" min-width="350">
          <template #default="{ row }">
            <span class="action-desc">{{ formatActionDesc(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column label="详情" width="100">
          <template #default="{ row }">
            <el-button v-if="row.detail" type="primary" link @click="showDetail(row)">查看</el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
    
    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="操作详情" width="600px">
      <pre style="white-space: pre-wrap; word-break: break-all; background: #f5f5f5; padding: 16px; border-radius: 4px;">{{ detailContent }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'

interface AuditLog {
  id: number
  actorId: number
  actorName?: string
  actorRole: string
  action: string
  module: string
  targetType: string
  targetId: number
  targetName?: string
  detail: string
  ip: string
  ua: string
  createdAt: string
}

const loading = ref(false)
const tableData = ref<AuditLog[]>([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const searchForm = reactive({
  module: '',
  action: ''
})
const dateRange = ref<[string, string] | null>(null)

const detailVisible = ref(false)
const detailContent = ref('')

// 角色中文映射
const roleMap: Record<string, string> = {
  ADMIN: '管理员',
  REVIEWER: '审核教师',
  STUDENT: '学生'
}

// 模块中文映射
const moduleMap: Record<string, string> = {
  SUBMISSION: '申报',
  COMPETITION: '竞赛',
  COMPETITION_YEAR: '竞赛年度',
  USER: '用户',
  DICT: '字典',
  DICT_TYPE: '字典类型',
  DICT_ITEM: '字典项',
  FILE: '文件'
}

// 动作中文映射
const actionMap: Record<string, string> = {
  CREATE: '创建',
  UPDATE: '更新',
  DELETE: '删除',
  APPROVE: '通过',
  REJECT: '驳回',
  SUBMIT: '提交',
  WITHDRAW: '撤回',
  EXPORT: '导出',
  ENABLE: '启用',
  DISABLE: '禁用',
  RESET_PASSWORD: '重置密码',
  LOGIN: '登录'
}

// 目标类型中文映射
const targetTypeMap: Record<string, string> = {
  AwardSubmission: '申报记录',
  Competition: '竞赛',
  CompetitionYear: '竞赛年度',
  SysUser: '用户',
  SysDictType: '字典类型',
  SysDictItem: '字典项',
  SysFile: '文件'
}

// 格式化操作描述
function formatActionDesc(row: AuditLog): string {
  const role = roleMap[row.actorRole] || row.actorRole || '未知'
  const actorName = row.actorName || `用户${row.actorId}`
  const action = actionMap[row.action] || row.action
  const module = moduleMap[row.module] || row.module
  const targetType = targetTypeMap[row.targetType] || row.targetType || ''
  const targetName = row.targetName ? `「${row.targetName}」` : ''
  const targetId = row.targetId ? `(ID:${row.targetId})` : ''

  // 根据不同动作生成不同描述
  switch (row.action) {
    case 'LOGIN':
      return `${role} ${actorName} 登录了系统`
    case 'CREATE':
      return `${role} ${actorName} 创建了${module}${targetName}${targetId}`
    case 'UPDATE':
      return `${role} ${actorName} 更新了${module}${targetName}${targetId}`
    case 'DELETE':
      return `${role} ${actorName} 删除了${module}${targetName}${targetId}`
    case 'APPROVE':
      return `${role} ${actorName} 审核通过了申报${targetName}${targetId}`
    case 'REJECT':
      return `${role} ${actorName} 驳回了申报${targetName}${targetId}`
    case 'SUBMIT':
      return `${role} ${actorName} 提交了申报${targetName}${targetId}`
    case 'WITHDRAW':
      return `${role} ${actorName} 撤回了申报${targetName}${targetId}`
    case 'EXPORT':
      return `${role} ${actorName} 导出了${module}数据`
    case 'ENABLE':
      return `${role} ${actorName} 启用了${targetType}${targetName}${targetId}`
    case 'DISABLE':
      return `${role} ${actorName} 禁用了${targetType}${targetName}${targetId}`
    case 'RESET_PASSWORD':
      return `${role} ${actorName} 重置了用户${targetName}${targetId}的密码`
    default:
      return `${role} ${actorName} ${action}了${module}${targetName}${targetId}`
  }
}

async function fetchData() {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    if (searchForm.module) params.module = searchForm.module
    if (searchForm.action) params.action = searchForm.action
    if (dateRange.value) {
      params.dateFrom = dateRange.value[0]
      params.dateTo = dateRange.value[1]
    }
    
    const res = await request.get('/admin/audit-logs', { params })
    tableData.value = res.data.data.records
    pagination.total = res.data.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  fetchData()
}

function handleReset() {
  searchForm.module = ''
  searchForm.action = ''
  dateRange.value = null
  handleSearch()
}

function showDetail(row: AuditLog) {
  try {
    detailContent.value = JSON.stringify(JSON.parse(row.detail), null, 2)
  } catch (e) {
    detailContent.value = row.detail
  }
  detailVisible.value = true
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.search-form {
  margin-bottom: 16px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.action-desc {
  color: #303133;
}
</style>
