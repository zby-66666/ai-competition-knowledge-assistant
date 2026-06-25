<template>
  <div class="login-page">
    <!-- 左侧品牌区域 -->
    <div class="brand-section">
      <!-- 背景装饰 -->
      <div class="brand-bg">
        <div class="bg-shape bg-shape-1"></div>
        <div class="bg-shape bg-shape-2"></div>
        <div class="bg-shape bg-shape-3"></div>
      </div>

      <!-- 品牌内容 -->
      <div class="brand-content">
        <!-- 学校Logo -->
        <div class="school-logo">
          <img src="/logo.png" alt="学校Logo" class="logo-img" />
        </div>

        <!-- 系统名称 -->
        <div class="system-info">
          <p class="school-name">鞍山师范学院创新创业学院</p>
          <h1 class="system-title">学科竞赛管理系统</h1>
          <p class="system-subtitle">Competition Management System</p>
        </div>

        <!-- 装饰图形 -->
        <div class="decoration">
          <div class="deco-card deco-card-1">
            <el-icon :size="24"><Trophy /></el-icon>
            <span>竞赛申报</span>
          </div>
          <div class="deco-card deco-card-2">
            <el-icon :size="24"><DataAnalysis /></el-icon>
            <span>数据统计</span>
          </div>
          <div class="deco-card deco-card-3">
            <el-icon :size="24"><Checked /></el-icon>
            <span>审核管理</span>
          </div>
        </div>
      </div>

      <!-- 底部版权 -->
      <div class="brand-footer">
        <p>© 2026 创新创业学院 · 学科竞赛管理系统</p>
      </div>
    </div>

    <!-- 右侧登录区域 -->
    <div class="login-section">
      <div class="login-container">
        <div class="login-card">
        <!-- 登录标题 -->
        <div class="login-header">
          <p class="login-kicker">Welcome back</p>
          <h2 class="login-title">账号密码登录</h2>
          <p class="login-subtitle">请输入账号信息以继续使用系统</p>
        </div>

        <!-- 角色切换 -->
        <div class="role-tabs">
          <div 
            v-for="tab in roleTabs" 
            :key="tab.value"
            :class="['role-tab', { active: activeTab === tab.value }]"
            @click="activeTab = tab.value"
          >
            {{ tab.label }}
          </div>
        </div>

        <!-- 登录表单 -->
        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              class="login-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              class="login-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 底部链接 -->
        <div class="login-footer">
          <router-link to="/forgot" class="footer-link">忘记密码?</router-link>
        </div>

        <!-- 注册提示 -->
        <div class="register-tip">
          <span>还没有账号？</span>
          <router-link to="/register">学生注册</router-link>
        </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Trophy, DataAnalysis, Checked, User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const activeTab = ref('student')

const roleTabs = [
  { value: 'student', label: '学生' },
  { value: 'reviewer', label: '教师' },
  { value: 'admin', label: '管理员' }
]

const loginForm = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, max: 20, message: '密码长度在 4 到 20 个字符', trigger: 'blur' }
  ]
}

async function handleLogin() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await userStore.login(loginForm.username, loginForm.password)
      ElMessage.success('登录成功')
      
      const role = userStore.role
      if (role === 'ADMIN') {
        router.push('/admin/competitions')
      } else if (role === 'STUDENT') {
        router.push('/student/competitions')
      } else if (role === 'REVIEWER') {
        router.push('/reviewer/competitions')
      } else {
        router.push('/')
      }
    } catch (error) {
      // 错误已在拦截器中处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
  font-family: "Inter", "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
}

/* ==================== 左侧品牌区域 ==================== */
.brand-section {
  flex: 1;
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
  padding: 40px;
}

/* 背景装饰 */
.brand-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.1);
}

.bg-shape-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  left: -100px;
  animation: float 20s ease-in-out infinite;
}

.bg-shape-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  right: -50px;
  background: rgba(118, 75, 162, 0.1);
  animation: float 15s ease-in-out infinite reverse;
}

.bg-shape-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 60%;
  background: rgba(102, 126, 234, 0.08);
  animation: float 18s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(20px, -20px) scale(1.05); }
  50% { transform: translate(-10px, 20px) scale(0.95); }
  75% { transform: translate(-20px, -10px) scale(1.02); }
}

/* 品牌内容 */
.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 500px;
}

/* 学校Logo */
.school-logo {
  margin-bottom: 32px;
}

.logo-img {
  width: 120px;
  height: auto;
  filter: drop-shadow(0 4px 20px rgba(102, 126, 234, 0.3));
}

/* 系统信息 */
.system-info {
  margin-bottom: 48px;
}

.school-name {
  font-size: 18px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 0 8px;
  letter-spacing: 4px;
}

.system-title {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 12px;
  letter-spacing: 2px;
}

.system-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
  letter-spacing: 1px;
}

/* 装饰卡片 */
.decoration {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.deco-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.deco-card:hover {
  background: rgba(255, 255, 255, 0.12);
  transform: translateY(-4px);
}

.deco-card-1 {
  animation: cardFloat 3s ease-in-out infinite;
}

.deco-card-2 {
  animation: cardFloat 3s ease-in-out infinite 0.5s;
}

.deco-card-3 {
  animation: cardFloat 3s ease-in-out infinite 1s;
}

@keyframes cardFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

/* 底部版权 */
.brand-footer {
  position: absolute;
  bottom: 24px;
  left: 0;
  right: 0;
  text-align: center;
}

.brand-footer p {
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
  margin: 0;
}

/* ==================== 右侧登录区域 ==================== */
.login-section {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #f8fafc;
}

.login-container {
  width: 100%;
  max-width: 360px;
}

.login-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
  padding: 28px 24px 22px;
}

/* 登录标题 */
.login-header {
  margin-bottom: 24px;
}

.login-kicker {
  margin: 0 0 8px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #64748b;
}

.login-title {
  font-size: 24px;
  font-weight: 650;
  color: #0f172a;
  margin: 0 0 8px;
}

.login-subtitle {
  margin: 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.5;
}

/* 角色切换 */
.role-tabs {
  display: flex;
  gap: 0;
  margin-bottom: 24px;
  background: #f1f5f9;
  border-radius: 10px;
  padding: 4px;
}

.role-tab {
  flex: 1;
  padding: 9px 16px;
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s ease, color 0.2s ease, box-shadow 0.2s ease;
}

.role-tab:hover {
  color: #4b5563;
}

.role-tab.active {
  background: #fff;
  color: #4f46e5;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.08);
}

/* 登录表单 */
.login-form {
  margin-bottom: 8px;
}

.login-input :deep(.el-input__wrapper) {
  padding: 4px 14px;
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: box-shadow 0.2s ease, background-color 0.2s ease;
}

.login-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset;
}

.login-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4f46e5 inset, 0 0 0 3px rgba(79, 70, 229, 0.12);
}

.input-icon {
  color: #94a3b8;
  font-size: 17px;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 8px;
  background: #4f46e5;
  border: none;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
}

.login-btn:hover {
  background: #4338ca;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.14);
}

.login-btn:active {
  background: #3730a3;
}

/* 底部链接 */
.login-footer {
  text-align: right;
  margin: 6px 0 20px;
}

.footer-link {
  color: #4f46e5;
  font-size: 13px;
  text-decoration: none;
}

.footer-link:hover {
  text-decoration: underline;
}

/* 注册提示 */
.register-tip {
  text-align: center;
  font-size: 14px;
  color: #64748b;
  padding-top: 18px;
  border-top: 1px solid #e2e8f0;
}

.register-tip a {
  color: #4f46e5;
  font-weight: 500;
  margin-left: 4px;
  text-decoration: none;
}

.register-tip a:hover {
  text-decoration: underline;
}

/* ==================== 响应式 ==================== */
@media (max-width: 960px) {
  .login-page {
    flex-direction: column;
  }
  
  .brand-section {
    padding: 40px 20px;
    min-height: 300px;
  }
  
  .system-title {
    font-size: 24px;
  }
  
  .decoration {
    display: none;
  }
  
  .login-section {
    width: 100%;
    flex: 1;
    padding: 24px 20px;
  }
}

@media (max-width: 480px) {
  .login-section {
    padding: 24px;
  }
  
  .logo-img {
    width: 80px;
  }
  
  .system-title {
    font-size: 20px;
  }
}
</style>
