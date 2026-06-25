<template>
  <div class="not-found-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
    </div>

    <!-- 内容区域 -->
    <div class="content">
      <!-- 404数字 -->
      <div class="error-code">
        <span class="digit">4</span>
        <div class="zero-wrapper">
          <div class="zero">
            <el-icon :size="60"><Warning /></el-icon>
          </div>
        </div>
        <span class="digit">4</span>
      </div>

      <!-- 提示文字 -->
      <h1 class="error-title">页面走丢了</h1>
      <p class="error-desc">抱歉，您访问的页面不存在或已被移除</p>

      <!-- 操作按钮 -->
      <div class="actions">
        <el-button type="primary" size="large" @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          <span>返回首页</span>
        </el-button>
        <el-button size="large" @click="goBack">
          <el-icon><Back /></el-icon>
          <span>返回上页</span>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Warning, HomeFilled, Back } from '@element-plus/icons-vue'

const router = useRouter()

function goHome() {
  router.push('/')
}

function goBack() {
  router.back()
}
</script>

<style scoped>
.not-found-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.5;
}

.bg-shape-1 {
  width: 400px;
  height: 400px;
  background: rgba(79, 70, 229, 0.12);
  top: -100px;
  right: -100px;
}

.bg-shape-2 {
  width: 300px;
  height: 300px;
  background: rgba(6, 182, 212, 0.1);
  bottom: -50px;
  left: -50px;
}

/* 内容区域 */
.content {
  text-align: center;
  z-index: 1;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 404数字 */
.error-code {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 24px;
}

.digit {
  font-size: 120px;
  font-weight: 800;
  background: linear-gradient(135deg, #4f46e5 0%, #2563eb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

.zero-wrapper {
  position: relative;
}

.zero {
  width: 100px;
  height: 100px;
  background: #4f46e5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  animation: bounce 2s ease-in-out infinite;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.14);
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* 提示文字 */
.error-title {
  font-size: 28px;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 12px;
}

.error-desc {
  font-size: 15px;
  color: #64748b;
  margin: 0 0 32px;
}

/* 操作按钮 */
.actions {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.actions .el-button {
  min-width: 140px;
  height: 48px;
  font-size: 15px;
  border-radius: 12px;
}

/* 响应式 */
@media (max-width: 480px) {
  .digit {
    font-size: 80px;
  }
  
  .zero {
    width: 70px;
    height: 70px;
  }
  
  .zero .el-icon {
    font-size: 40px !important;
  }
  
  .error-title {
    font-size: 22px;
  }
  
  .actions {
    flex-direction: column;
  }
  
  .actions .el-button {
    width: 100%;
  }
}
</style>
