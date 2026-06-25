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
        <el-form-item label="工号" prop="teacherNo">
          <el-input v-model="formData.teacherNo" placeholder="请输入工号" />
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

        <el-form-item label="职称" prop="title">
          <el-input v-model="formData.title" placeholder="请输入职称，如教授、副教授、讲师" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { getMyProfile, updateMyProfile } from '@/api/reviewer'
import { useUserStore } from '@/stores/user'
import type { TeacherProfile } from '@/types'
import CollegeMajorSelector from '@/components/CollegeMajorSelector.vue'

const loading = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const userStore = useUserStore()

const formData = reactive<Partial<TeacherProfile>>({
  teacherNo: '',
  name: '',
  college: '',
  major: '',
  title: ''
})

const formRules: FormRules = {
  teacherNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  college: [
    {
      validator: (_rule: any, _value: any, callback: any) => {
        if (!formData.college) return callback(new Error('请选择学院'))
        if (!formData.major) return callback(new Error('请选择专业'))
        callback()
      },
      trigger: 'change'
    }
  ]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyProfile()
    const data = res.data.data
    formData.teacherNo = data.teacherNo || ''
    formData.name = data.name || ''
    formData.college = data.college || ''
    formData.major = data.major || ''
    formData.title = data.title || ''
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
      await userStore.fetchUserInfo()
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
