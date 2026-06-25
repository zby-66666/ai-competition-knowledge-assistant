<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>学院</span>
              <el-button type="primary" size="small" @click="openCollegeDialog()">新增学院</el-button>
            </div>
          </template>

          <el-table
            v-loading="loading"
            :data="collegeList"
            highlight-current-row
            @current-change="handleCollegeSelect"
          >
            <el-table-column prop="collegeName" label="学院名称" min-width="180" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="enabled" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
                  {{ row.enabled ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click.stop="openCollegeDialog(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click.stop="removeCollege(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>专业 {{ currentCollege ? `(${currentCollege.collegeName})` : '' }}</span>
              <el-button type="primary" size="small" :disabled="!currentCollege" @click="openMajorDialog()">新增专业</el-button>
            </div>
          </template>

          <el-empty v-if="!currentCollege" description="请先选择学院" />
          <el-table v-else v-loading="loading" :data="currentCollege.majors">
            <el-table-column prop="majorName" label="专业名称" min-width="200" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="enabled" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
                  {{ row.enabled ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openMajorDialog(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="removeMajor(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="collegeDialogVisible" :title="collegeForm.id ? '编辑学院' : '新增学院'" width="420px">
      <el-form ref="collegeFormRef" :model="collegeForm" :rules="collegeRules" label-width="80px">
        <el-form-item label="学院名称" prop="collegeName">
          <el-input v-model="collegeForm.collegeName" placeholder="请输入学院名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="collegeForm.sort" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="collegeForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="collegeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCollege">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="majorDialogVisible" :title="majorForm.id ? '编辑专业' : '新增专业'" width="420px">
      <el-form ref="majorFormRef" :model="majorForm" :rules="majorRules" label-width="80px">
        <el-form-item label="所属学院">
          <el-input :model-value="currentCollege?.collegeName || ''" disabled />
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="majorForm.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="majorForm.sort" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="majorForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="majorDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitMajor">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  clearAcademicTreeCache,
  createCollege,
  createMajor,
  deleteCollege,
  deleteMajor,
  getAdminAcademicTree,
  updateCollege,
  updateMajor,
  type CollegeOption,
  type MajorOption
} from '@/api/academic'

const loading = ref(false)
const submitting = ref(false)
const collegeList = ref<CollegeOption[]>([])
const currentCollegeId = ref<number | null>(null)

const collegeDialogVisible = ref(false)
const collegeFormRef = ref<FormInstance>()
const collegeForm = reactive({
  id: null as number | null,
  collegeName: '',
  sort: 1,
  enabled: true
})

const majorDialogVisible = ref(false)
const majorFormRef = ref<FormInstance>()
const majorForm = reactive({
  id: null as number | null,
  majorName: '',
  sort: 1,
  enabled: true
})

const collegeRules: FormRules = {
  collegeName: [{ required: true, message: '请输入学院名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'change' }]
}

const majorRules: FormRules = {
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'change' }]
}

const currentCollege = computed(() => {
  return collegeList.value.find((item) => item.id === currentCollegeId.value) || null
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getAdminAcademicTree()
    collegeList.value = res.data.data
    if (!currentCollegeId.value && collegeList.value.length) {
      currentCollegeId.value = collegeList.value[0].id
    }
    if (currentCollegeId.value && !collegeList.value.some((item) => item.id === currentCollegeId.value)) {
      currentCollegeId.value = collegeList.value[0]?.id || null
    }
  } finally {
    loading.value = false
  }
}

function handleCollegeSelect(row: CollegeOption | null) {
  currentCollegeId.value = row?.id || null
}

function openCollegeDialog(row?: CollegeOption) {
  collegeForm.id = row?.id || null
  collegeForm.collegeName = row?.collegeName || ''
  collegeForm.sort = row?.sort || collegeList.value.length + 1
  collegeForm.enabled = row?.enabled ?? true
  collegeDialogVisible.value = true
}

function openMajorDialog(row?: MajorOption) {
  if (!currentCollege.value) return
  majorForm.id = row?.id || null
  majorForm.majorName = row?.majorName || ''
  majorForm.sort = row?.sort || currentCollege.value.majors.length + 1
  majorForm.enabled = row?.enabled ?? true
  majorDialogVisible.value = true
}

async function submitCollege() {
  if (!collegeFormRef.value) return
  await collegeFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const payload = {
        collegeName: collegeForm.collegeName,
        sort: collegeForm.sort,
        enabled: collegeForm.enabled
      }
      if (collegeForm.id) {
        await updateCollege(collegeForm.id, payload)
      } else {
        await createCollege(payload)
      }
      clearAcademicTreeCache()
      ElMessage.success(collegeForm.id ? '学院修改成功' : '学院新增成功')
      collegeDialogVisible.value = false
      await fetchData()
    } finally {
      submitting.value = false
    }
  })
}

async function submitMajor() {
  if (!majorFormRef.value || !currentCollege.value) return
  await majorFormRef.value.validate(async (valid) => {
    if (!valid) return
    const college = currentCollege.value
    if (!college) return
    submitting.value = true
    try {
      const payload = {
        collegeId: college.id,
        majorName: majorForm.majorName,
        sort: majorForm.sort,
        enabled: majorForm.enabled
      }
      if (majorForm.id) {
        await updateMajor(majorForm.id, payload)
      } else {
        await createMajor(payload)
      }
      clearAcademicTreeCache()
      ElMessage.success(majorForm.id ? '专业修改成功' : '专业新增成功')
      majorDialogVisible.value = false
      await fetchData()
    } finally {
      submitting.value = false
    }
  })
}

async function removeCollege(row: CollegeOption) {
  try {
    await ElMessageBox.confirm('删除学院前需要先清空其下专业，确定继续？', '提示', { type: 'warning' })
    await deleteCollege(row.id)
    clearAcademicTreeCache()
    ElMessage.success('学院删除成功')
    await fetchData()
  } catch (error) {}
}

async function removeMajor(row: MajorOption) {
  try {
    await ElMessageBox.confirm('确定删除该专业？', '提示', { type: 'warning' })
    await deleteMajor(row.id)
    clearAcademicTreeCache()
    ElMessage.success('专业删除成功')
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
}
</style>
