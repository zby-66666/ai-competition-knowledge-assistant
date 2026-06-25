<template>
  <div class="forgot-container">
    <div class="forgot-card">
      <h2 class="forgot-title">找回密码</h2>
      
      <!-- 步骤条 -->
      <el-steps :active="step" align-center class="steps">
        <el-step title="验证身份" />
        <el-step title="重置密码" />
        <el-step title="完成" />
      </el-steps>
      
      <!-- 步骤1：请求验证码 -->
      <el-form
        v-if="step === 0"
        ref="step1FormRef"
        :model="step1Form"
        :rules="step1Rules"
        label-width="100px"
        class="forgot-form"
      >
        <el-form-item label="学号" prop="account">
          <el-input v-model="step1Form.account" placeholder="请输入学号" />
        </el-form-item>
        
        <el-form-item label="验证方式" prop="channel">
          <el-radio-group v-model="step1Form.channel">
            <el-radio value="PHONE">手机验证</el-radio>
            <el-radio value="EMAIL">邮箱验证</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item :label="step1Form.channel === 'PHONE' ? '手机号' : '邮箱'" prop="target">
          <el-input 
            v-model="step1Form.target" 
            :placeholder="step1Form.channel === 'PHONE' ? '请输入注册时的手机号' : '请输入注册时的邮箱'" 
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            :loading="loading" 
            :disabled="countdown > 0"
            class="submit-btn" 
            @click="handleRequestCode"
          >
            {{ countdown > 0 ? `${countdown}秒后重试` : '获取验证码' }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 步骤2：输入验证码和新密码 -->
      <el-form
        v-if="step === 1"
        ref="step2FormRef"
        :model="step2Form"
        :rules="step2Rules"
        label-width="100px"
        class="forgot-form"
      >
        <el-alert 
          :title="`验证码已发送至 ${maskTarget(step1Form.target)}`" 
          type="success" 
          :closable="false"
          style="margin-bottom: 20px"
        />
        
        <el-form-item label="验证码" prop="code">
          <el-input v-model="step2Form.code" placeholder="请输入6位验证码" maxlength="6" />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="step2Form.newPassword" 
            type="password" 
            placeholder="请输入新密码（6-32位）"
            show-password 
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="step2Form.confirmPassword" 
            type="password" 
            placeholder="请再次输入新密码"
            show-password 
          />
        </el-form-item>
        
        <el-form-item>
          <el-button @click="step = 0">上一步</el-button>
          <el-button type="primary" :loading="loading" @click="handleConfirmReset">
            重置密码
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 步骤3：完成 -->
      <div v-if="step === 2" class="success-result">
        <el-result icon="success" title="密码重置成功" sub-title="请使用新密码登录">
          <template #extra>
            <el-button type="primary" @click="router.push('/login')">去登录</el-button>
          </template>
        </el-result>
      </div>
      
      <div v-if="step < 2" class="login-link">
        想起密码了？<router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { requestPasswordReset, confirmPasswordReset } from '@/api/auth'

const router = useRouter()
const step = ref(0)
const loading = ref(false)
const countdown = ref(0)

const step1FormRef = ref<FormInstance>()
const step2FormRef = ref<FormInstance>()

const step1Form = reactive({
  account: '',
  channel: 'PHONE' as 'PHONE' | 'EMAIL',
  target: ''
})

const step2Form = reactive({
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const step1Rules: FormRules = {
  account: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  channel: [{ required: true, message: '请选择验证方式', trigger: 'change' }],
  target: [{ required: true, message: '请输入手机号/邮箱', trigger: 'blur' }]
}

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (value !== step2Form.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const step2Rules: FormRules = {
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度6-32位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 遮蔽手机号/邮箱
function maskTarget(target: string): string {
  if (!target) return ''
  if (target.includes('@')) {
    const [name, domain] = target.split('@')
    return name.substring(0, 2) + '***@' + domain
  }
  return target.substring(0, 3) + '****' + target.substring(7)
}

// 倒计时
function startCountdown() {
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

// 请求验证码
async function handleRequestCode() {
  if (!step1FormRef.value) return
  
  await step1FormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await requestPasswordReset({
        account: step1Form.account,
        channel: step1Form.channel,
        target: step1Form.target
      })
      ElMessage.success('验证码已发送，请查收')
      startCountdown()
      step.value = 1
    } catch (e) {
      // 错误已在拦截器处理
    } finally {
      loading.value = false
    }
  })
}

// 确认重置
async function handleConfirmReset() {
  if (!step2FormRef.value) return
  
  await step2FormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await confirmPasswordReset({
        account: step1Form.account,
        channel: step1Form.channel,
        target: step1Form.target,
        code: step2Form.code,
        newPassword: step2Form.newPassword
      })
      step.value = 2
    } catch (e) {
      // 错误已在拦截器处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.forgot-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  padding: 20px;
}

.forgot-card {
  width: 500px;
  padding: 40px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
}

.forgot-title {
  text-align: center;
  color: #0f172a;
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: 600;
}

.steps {
  margin-bottom: 30px;
}

.forgot-form {
  margin-top: 20px;
}

.submit-btn {
  width: 100%;
}

.success-result {
  padding: 20px 0;
}

.login-link {
  text-align: center;
  margin-top: 20px;
  color: #64748b;
}

.login-link a {
  color: #4f46e5;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>
