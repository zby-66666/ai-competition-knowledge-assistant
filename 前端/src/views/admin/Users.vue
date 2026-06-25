<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">创建用户</el-button>
        </div>
      </template>
      
      <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="全部" clearable style="width: 120px">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="审核教师" value="REVIEWER" />
            <el-option label="学生" value="STUDENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.enabled" placeholder="全部" clearable style="width: 100px">
            <el-option label="启用" :value="true" />
            <el-option label="禁用" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="用户名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table v-loading="loading" :data="tableData" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.role)">{{ roleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" label="最后登录" width="180" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button 
              :type="row.enabled ? 'warning' : 'success'" 
              link 
              @click="handleToggle(row)"
            >
              {{ row.enabled ? '禁用' : '启用' }}
            </el-button>
            <el-button type="primary" link @click="handleResetPassword(row)">重置密码</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
    
    <!-- 创建用户弹窗 -->
    <el-dialog v-model="dialogVisible" title="创建用户" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="审核教师" value="REVIEWER" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" placeholder="留空则默认123456" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.enabled" />
        </el-form-item>
        
        <!-- 审核教师专属字段 -->
        <template v-if="form.role === 'REVIEWER'">
          <el-divider content-position="left">教师档案信息</el-divider>
          <el-form-item label="工号">
            <el-input v-model="form.teacherNo" placeholder="留空则使用用户名" />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="form.name" placeholder="留空则使用用户名" />
          </el-form-item>
          <el-form-item label="学院专业">
            <CollegeMajorSelector
              v-model:college="form.college"
              v-model:major="form.major"
            />
          </el-form-item>
          <el-form-item label="职称">
            <el-input v-model="form.title" placeholder="如：教授、副教授、讲师" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import request from '@/utils/request'
import CollegeMajorSelector from '@/components/CollegeMajorSelector.vue'

interface User {
  id: number
  username: string
  role: string
  enabled: boolean
  lastLoginAt: string
  createdAt: string
}

const loading = ref(false)
const tableData = ref<User[]>([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const searchForm = reactive({
  role: '',
  enabled: undefined as boolean | undefined,
  keyword: ''
})

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  username: '',
  role: '',
  password: '',
  enabled: true,
  // 教师档案信息
  teacherNo: '',
  name: '',
  college: '',
  title: '',
  major: ''
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

function roleLabel(role: string) {
  const map: Record<string, string> = { ADMIN: '管理员', REVIEWER: '审核教师', STUDENT: '学生' }
  return map[role] || role
}

function roleTagType(role: string) {
  const map: Record<string, string> = { ADMIN: 'danger', REVIEWER: 'warning', STUDENT: '' }
  return map[role] || ''
}

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/admin/users', {
      params: {
        page: pagination.page,
        size: pagination.size,
        role: searchForm.role || undefined,
        enabled: searchForm.enabled,
        keyword: searchForm.keyword || undefined
      }
    })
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
  searchForm.role = ''
  searchForm.enabled = undefined
  searchForm.keyword = ''
  handleSearch()
}

function handleAdd() {
  form.username = ''
  form.role = ''
  form.password = ''
  form.enabled = true
  form.teacherNo = ''
  form.name = ''
  form.college = ''
  form.title = ''
  form.major = ''
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload: any = {
        username: form.username,
        role: form.role,
        password: form.password || undefined,
        enabled: form.enabled
      }
      // 如果是审核教师，添加教师档案信息
      if (form.role === 'REVIEWER') {
        payload.teacherNo = form.teacherNo || undefined
        payload.name = form.name || undefined
        payload.college = form.college || undefined
        payload.title = form.title || undefined
        payload.major = form.major || undefined
      }
      await request.post('/admin/users', payload)
      ElMessage.success('创建成功')
      dialogVisible.value = false
      fetchData()
    } finally {
      submitting.value = false
    }
  })
}

async function handleToggle(row: User) {
  try {
    await request.put(`/admin/users/${row.id}/enable`, null, { params: { enabled: row.enabled ? 0 : 1 } })
    ElMessage.success(row.enabled ? '已禁用' : '已启用')
    fetchData()
  } catch (e) {}
}

async function handleResetPassword(row: User) {
  try {
    await ElMessageBox.confirm(`确定重置用户 ${row.username} 的密码？`, '提示', { type: 'warning' })
    const res = await request.post(`/admin/users/${row.id}/reset-password`)
    ElMessage.success(`密码已重置为：${res.data.data.newPassword}`)
  } catch (e) {}
}

async function handleDelete(row: User) {
  try {
    await ElMessageBox.confirm(
      `确定删除用户 ${row.username}？此操作不可恢复！`, 
      '删除确认', 
      { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消' }
    )
    await request.delete(`/admin/users/${row.id}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {}
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 16px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
}
</style>
