<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="年度">
          <el-input-number
            v-model="searchForm.year"
            :min="2000"
            :max="2100"
            placeholder="请输入年度"
            clearable
            controls-position="right"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新建</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="competitionName" label="竞赛名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="year" label="年度" width="100" />
        <el-table-column prop="formTypeDesc" label="参赛形式" width="100" />
        <el-table-column prop="isOpen" label="开放状态" width="100">
          <template #default="{ row }: { row: CompetitionYear }">
            <el-switch
              v-model="row.isOpen"
              @change="handleToggleOpen(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="reviewTeacherName" label="审核教师" width="120">
          <template #default="{ row }: { row: CompetitionYear }">
            {{ row.reviewTeacherName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }: { row: CompetitionYear }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑竞赛年度' : '新建竞赛年度'"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="竞赛" prop="competitionId">
          <el-select
            v-model="formData.competitionId"
            placeholder="请选择竞赛"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in competitionList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="年度" prop="year">
          <el-input-number
            v-model="formData.year"
            :min="2000"
            :max="2100"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="参赛形式" prop="formType">
          <el-radio-group v-model="formData.formType">
            <el-radio :value="1">个人</el-radio>
            <el-radio :value="2">团队</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="开放申报" prop="isOpen">
          <el-switch v-model="formData.isOpen" />
        </el-form-item>
        <el-form-item label="申报时间" prop="applyTimeRange">
          <el-date-picker
            v-model="formData.applyTimeRange"
            type="datetimerange"
            placement="top-start"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="审核教师" prop="reviewTeacherUserId">
          <el-select
            v-model="formData.reviewTeacherUserId"
            placeholder="请选择审核教师"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="item in reviewerList"
              :key="item.userId"
              :label="item.name"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getCompetitionYears,
  createCompetitionYear,
  updateCompetitionYear,
  deleteCompetitionYear,
  getReviewers,
  getAllCompetitions
} from '@/api/admin'
import type { CompetitionYear } from '@/types'

const loading = ref(false)
const tableData = ref<CompetitionYear[]>([])
const reviewerList = ref<{ userId: number; username: string; name: string }[]>([])
const competitionList = ref<{ id: number; name: string }[]>([])

const searchForm = reactive({
  year: undefined as number | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 弹窗相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const currentId = ref<number>()

const formData = reactive({
  competitionId: undefined as number | undefined,
  year: new Date().getFullYear(),
  formType: 1,
  isOpen: false,
  applyTimeRange: null as [string, string] | null,
  reviewTeacherUserId: undefined as number | undefined,
  remark: ''
})

const formRules: FormRules = {
  competitionId: [{ required: true, message: '请选择竞赛', trigger: 'change' }],
  year: [{ required: true, message: '请输入年度', trigger: 'blur' }],
  formType: [{ required: true, message: '请选择参赛形式', trigger: 'change' }],
  applyTimeRange: [{
    validator: (_rule, value, callback) => {
      if (formData.isOpen && (!Array.isArray(value) || value.length !== 2 || !value[0] || !value[1])) {
        callback(new Error('开放申报时请填写申报开始和结束时间'))
        return
      }
      callback()
    },
    trigger: 'change'
  }]
}

function normalizeDateTime(value?: string | null) {
  if (!value) return undefined
  return value.replace('T', ' ')
}

// 获取数据
async function fetchData() {
  loading.value = true
  try {
    const res = await getCompetitionYears({
      current: pagination.current,
      size: pagination.size,
      year: searchForm.year
    })
    tableData.value = res.data.data.records
    pagination.total = res.data.data.total
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

// 获取审核教师列表
async function fetchReviewers() {
  try {
    const res = await getReviewers()
    reviewerList.value = res.data.data || []
  } catch (error) {
    reviewerList.value = []
    console.warn('获取审核教师列表失败，请检查后端接口或数据库初始化')
  }
}

// 获取竞赛列表
async function fetchCompetitions() {
  try {
    const res = await getAllCompetitions()
    competitionList.value = res.data.data || []
  } catch (error) {
    competitionList.value = []
  }
}

function handleSearch() {
  pagination.current = 1
  fetchData()
}

function handleReset() {
  searchForm.year = undefined
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  currentId.value = undefined
  formData.competitionId = undefined
  formData.year = new Date().getFullYear()
  formData.formType = 1
  formData.isOpen = false
  formData.applyTimeRange = null
  formData.reviewTeacherUserId = undefined
  formData.remark = ''
  dialogVisible.value = true
}

function handleEdit(row: CompetitionYear) {
  isEdit.value = true
  currentId.value = row.id
  formData.competitionId = row.competitionId
  formData.year = row.year
  formData.formType = row.formType
  formData.isOpen = row.isOpen
  formData.applyTimeRange = row.applyStartAt && row.applyEndAt 
    ? [normalizeDateTime(row.applyStartAt) as string, normalizeDateTime(row.applyEndAt) as string]
    : null
  formData.reviewTeacherUserId = row.reviewTeacherUserId
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const submitData = {
        competitionId: formData.competitionId,
        year: formData.year,
        formType: formData.formType,
        isOpen: formData.isOpen,
        applyStartAt: normalizeDateTime(formData.applyTimeRange?.[0]),
        applyEndAt: normalizeDateTime(formData.applyTimeRange?.[1]),
        clearApplyTime: formData.applyTimeRange === null,
        reviewTeacherUserId: formData.reviewTeacherUserId,
        remark: formData.remark
      }
      
      if (isEdit.value && currentId.value) {
        await updateCompetitionYear(currentId.value, submitData)
        ElMessage.success('更新成功')
      } else {
        await createCompetitionYear(submitData)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      // 错误已在拦截器处理
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleToggleOpen(row: CompetitionYear) {
  if (row.isOpen && (!row.applyStartAt || !row.applyEndAt)) {
    ElMessage.warning('请先在编辑中填写申报开始和结束时间，再开放申报')
    row.isOpen = false
    return
  }
  try {
    await updateCompetitionYear(row.id, { isOpen: row.isOpen })
    ElMessage.success(row.isOpen ? '已开放申报' : '已关闭申报')
  } catch (error) {
    row.isOpen = !row.isOpen // 回滚
  }
}

async function handleDelete(row: CompetitionYear) {
  try {
    await ElMessageBox.confirm('确定要删除该竞赛年度吗？', '提示', {
      type: 'warning'
    })
    await deleteCompetitionYear(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    // 取消或错误
  }
}

onMounted(() => {
  fetchData()
  fetchReviewers()
  fetchCompetitions()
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
