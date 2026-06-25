<template>
  <div class="register-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="bg-circle bg-circle-1"></div>
      <div class="bg-circle bg-circle-2"></div>
    </div>

    <!-- 注册卡片 -->
    <div class="register-card">
      <!-- 头部 -->
      <div class="card-header">
        <router-link to="/login" class="back-link">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回登录</span>
        </router-link>
      </div>

      <!-- Logo区域 -->
      <div class="logo-section">
        <div class="logo-icon">
          <el-icon :size="28"><UserFilled /></el-icon>
        </div>
        <h1 class="logo-title">学生注册</h1>
        <p class="logo-subtitle">创建您的账号，开始申报竞赛获奖</p>
      </div>

      <!-- 注册表单 -->
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="register-form"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" placeholder="将作为登录账号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="学院 / 专业" prop="college" required>
              <CollegeMajorSelector
                v-model:college="form.college"
                v-model:major="form.major"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="用于找回密码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="用于找回密码" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="密码" prop="password">
              <el-input 
                v-model="form.password" 
                type="password" 
                placeholder="6-32位密码"
                show-password 
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input 
                v-model="form.confirmPassword" 
                type="password" 
                placeholder="请再次输入密码"
                show-password 
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="submit-btn"
            @click="handleSubmit"
          >
            <el-icon v-if="!loading"><Check /></el-icon>
            <span>{{ loading ? '注册中...' : '立即注册' }}</span>
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 底部提示 -->
      <div class="register-footer">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, UserFilled, Check } from '@element-plus/icons-vue'
import { register } from '@/api/auth'
import CollegeMajorSelector from '@/components/CollegeMajorSelector.vue'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  studentNo: '',
  name: '',
  college: '',
  major: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateContact = (_rule: any, _value: any, callback: any) => {
  if (!form.phone && !form.email) {
    callback(new Error('手机号和邮箱至少填写一个'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { max: 32, message: '学号最长32位', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { max: 64, message: '姓名最长64位', trigger: 'blur' }
  ],
  college: [
    {
      validator: (_rule: any, _value: any, callback: any) => {
        if (!form.college) return callback(new Error('请选择学院'))
        if (!form.major) return callback(new Error('请选择专业'))
        callback()
      },
      trigger: 'change'
    }
  ],
  phone: [
    { validator: validateContact, trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { validator: validateContact, trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度6-32位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await register({
        studentNo: form.studentNo,
        name: form.name,
        college: form.college || undefined,
        major: form.major || undefined,
        phone: form.phone || undefined,
        email: form.email || undefined,
        password: form.password
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (e) {
      // 错误已在拦截器处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  position: relative;
  overflow: hidden;
  padding: 40px 20px;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(79, 70, 229, 0.08);
  animation: float 20s ease-in-out infinite;
}

.bg-circle-1 {
  width: 500px;
  height: 500px;
  top: -150px;
  right: -150px;
}

.bg-circle-2 {
  width: 400px;
  height: 400px;
  bottom: -100px;
  left: -100px;
  animation-delay: -7s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-20px, 20px) scale(1.05); }
}

/* 注册卡片 */
.register-card {
  width: 100%;
  max-width: 560px;
  padding: 32px 40px 40px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
  position: relative;
  z-index: 1;
  animation: cardIn 0.5s ease-out;
}

@keyframes cardIn {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 头部 */
.card-header {
  margin-bottom: 16px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #64748b;
  font-size: 13px;
  text-decoration: none;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: #4f46e5;
}

/* Logo区域 */
.logo-section {
  text-align: center;
  margin-bottom: 28px;
}

.logo-icon {
  width: 60px;
  height: 60px;
  background: #4f46e5;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin: 0 auto 12px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
}

.logo-title {
  font-size: 22px;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 6px;
}

.logo-subtitle {
  font-size: 13px;
  color: #64748b;
  margin: 0;
}

/* 表单样式 */
.register-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #334155;
  padding-bottom: 4px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 8px;
  background: #4f46e5;
  border: 1px solid #4f46e5;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
  margin-top: 8px;
}

.submit-btn:hover {
  background: #4338ca;
  border-color: #4338ca;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.14);
  transform: none;
}

/* 底部提示 */
.register-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: #64748b;
}

.register-footer a {
  color: #4f46e5;
  font-weight: 500;
  margin-left: 4px;
}

/* 响应式 */
@media (max-width: 600px) {
  .register-card {
    padding: 24px;
  }
  
  .el-col {
    width: 100% !important;
    max-width: 100% !important;
    flex: 0 0 100% !important;
  }
}
</style>
