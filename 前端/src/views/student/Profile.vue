<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <span>个人信息</span>
      </template>

      <el-form
        ref="formRef"
        v-loading="loading"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="formData.studentNo" placeholder="请输入学号" />
        </el-form-item>

        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入姓名" />
        </el-form-item>

        <el-form-item label="学院 / 专业" prop="college">
          <CollegeMajorSelector
            v-model:college="formData.college"
            v-model:major="formData.major"
          />
        </el-form-item>

        <el-form-item label="入学年份" prop="enrollmentYear">
          <el-input-number
            v-model="formData.enrollmentYear"
            :min="2000"
            :max="2100"
            controls-position="right"
            placeholder="入学年份"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            保存修改
          </el-button>
          <el-button @click="fetchData">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { getMyProfile, updateMyProfile, type StudentProfile } from '@/api/student'
import CollegeMajorSelector from '@/components/CollegeMajorSelector.vue'

const loading = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<Partial<StudentProfile>>({
  studentNo: '',
  name: '',
  college: '',
  major: '',
  enrollmentYear: undefined,
  phone: '',
  email: ''
})

const formRules: FormRules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  college: [
    {
      validator: (_rule: any, _value: any, callback: any) => {
        if (!formData.college) return callback(new Error('请选择学院'))
        if (!formData.major) return callback(new Error('请选择专业'))
        callback()
      },
      trigger: 'change'
    }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyProfile()
    const data = res.data.data
    formData.studentNo = data.studentNo || ''
    formData.name = data.name || ''
    formData.college = data.college || ''
    formData.major = data.major || ''
    formData.enrollmentYear = data.enrollmentYear
    formData.phone = data.phone || ''
    formData.email = data.email || ''
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      await updateMyProfile(formData)
      ElMessage.success('保存成功')
      fetchData()
    } catch (e) {
      // 错误已在拦截器处理
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  max-width: 800px;
}
</style>
