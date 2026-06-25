<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <span class="card-title">指导教师管理</span>
            <span class="card-subtitle">维护学生申报页可选择的指导教师基础数据</span>
          </div>
          <el-button type="primary" @click="openDialog()">新增指导教师</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="teacherList" border>
        <el-table-column prop="teacherName" label="教师姓名" min-width="140" />
        <el-table-column prop="college" label="所属学院" min-width="220" />
        <el-table-column prop="sort" label="排序" width="100" align="center" />
        <el-table-column prop="enabled" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
              {{ row.enabled ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="removeTeacher(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑指导教师' : '新增指导教师'" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="教师姓名" prop="teacherName">
          <el-input v-model="form.teacherName" placeholder="请输入指导教师姓名" />
        </el-form-item>
        <el-form-item label="所属学院" prop="college">
          <el-select v-model="form.college" filterable placeholder="请选择所属学院" style="width: 100%">
            <el-option
              v-for="college in collegeOptions"
              :key="college.id"
              :label="college.collegeName"
              :value="college.collegeName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  createGuidanceTeacher,
  deleteGuidanceTeacher,
  getAdminAcademicTree,
  getAdminGuidanceTeachers,
  updateGuidanceTeacher,
  type CollegeOption,
  type GuidanceTeacherOption
} from '@/api/academic'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const teacherList = ref<GuidanceTeacherOption[]>([])
const collegeOptions = ref<CollegeOption[]>([])

const form = reactive({
  id: null as number | null,
  teacherName: '',
  college: '',
  sort: 1,
  enabled: true
})

const rules: FormRules = {
  teacherName: [{ required: true, message: '请输入指导教师姓名', trigger: 'blur' }],
  college: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'change' }]
}

async function fetchData() {
  loading.value = true
  try {
    const [teacherRes, collegeRes] = await Promise.all([
      getAdminGuidanceTeachers(),
      getAdminAcademicTree()
    ])
    teacherList.value = teacherRes.data.data || []
    collegeOptions.value = collegeRes.data.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row?: GuidanceTeacherOption) {
  form.id = row?.id || null
  form.teacherName = row?.teacherName || ''
  form.college = row?.college || ''
  form.sort = row?.sort || teacherList.value.length + 1
  form.enabled = row?.enabled ?? true
  dialogVisible.value = true
}

async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload = {
        teacherName: form.teacherName.trim(),
        college: form.college,
        sort: form.sort,
        enabled: form.enabled
      }
      if (form.id) {
        await updateGuidanceTeacher(form.id, payload)
      } else {
        await createGuidanceTeacher(payload)
      }
      ElMessage.success(form.id ? '指导教师修改成功' : '指导教师新增成功')
      dialogVisible.value = false
      await fetchData()
    } finally {
      submitting.value = false
    }
  })
}

async function removeTeacher(row: GuidanceTeacherOption) {
  try {
    await ElMessageBox.confirm(`确定删除指导教师「${row.teacherName}」吗？`, '提示', { type: 'warning' })
    await deleteGuidanceTeacher(row.id)
    ElMessage.success('指导教师删除成功')
    await fetchData()
  } catch (error) {}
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
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.card-title {
  font-weight: 600;
  color: #1f2937;
}

.card-subtitle {
  margin-left: 12px;
  font-size: 13px;
  color: #8a94a6;
}
</style>
