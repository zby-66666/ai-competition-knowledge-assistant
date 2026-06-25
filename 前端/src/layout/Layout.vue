<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '72px' : '240px'" class="layout-aside">
      <!-- Logo区域 -->
      <div class="logo-section">
        <div class="logo-wrapper">
          <div class="logo-icon">
            <el-icon :size="28"><Trophy /></el-icon>
          </div>
          <transition name="fade-text">
            <div v-show="!isCollapse" class="logo-text">
              <span class="logo-title">竞赛管理</span>
              <span class="logo-subtitle">Competition System</span>
            </div>
          </transition>
        </div>
      </div>

      <!-- 菜单 -->
      <el-scrollbar class="menu-scrollbar">
        <el-menu
          :default-active="currentPath"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="layout-menu"
        >
          <el-menu-item 
            v-for="menu in menus" 
            :key="menu.path" 
            :index="menu.path"
            class="menu-item"
          >
            <el-icon class="menu-icon"><component :is="menu.icon" /></el-icon>
            <template #title>
              <span class="menu-title">{{ menu.title }}</span>
            </template>
          </el-menu-item>
        </el-menu>
      </el-scrollbar>

      <!-- 底部折叠按钮 -->
      <div class="collapse-section">
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon :size="18">
            <DArrowLeft v-if="!isCollapse" />
            <DArrowRight v-else />
          </el-icon>
          <span v-show="!isCollapse" class="collapse-text">收起菜单</span>
        </div>
      </div>
    </el-aside>

    <el-container class="main-container">
      <!-- 头部 -->
      <el-header class="layout-header">
        <div class="header-left">
          <div class="breadcrumb-wrap">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">
                <span class="breadcrumb-home">
                  <el-icon class="breadcrumb-icon"><HomeFilled /></el-icon>
                  <span>首页</span>
                </span>
              </el-breadcrumb-item>
              <el-breadcrumb-item v-if="currentMenu">
                {{ currentMenu.title }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
        </div>

        <div class="header-right">
          <!-- 消息通知 -->
          <div class="notification-wrapper" @click="goToNotifications">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
              <div class="icon-btn">
                <el-icon :size="20"><Bell /></el-icon>
              </div>
            </el-badge>
          </div>

          <!-- 分割线 -->
          <div class="header-divider"></div>

          <!-- 用户信息 -->
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-dropdown">
              <el-avatar :size="36" class="user-avatar">
                <el-icon :size="18"><User /></el-icon>
              </el-avatar>
              <div class="user-info">
                <span class="user-name">{{ displayName }}</span>
                <el-tag :type="roleTagType" size="small" class="role-tag">
                  {{ roleLabel }}
                </el-tag>
              </div>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <div class="dropdown-user-info">
                    <el-avatar :size="48" class="dropdown-avatar">
                      <el-icon :size="24"><User /></el-icon>
                    </el-avatar>
                    <div class="dropdown-user-detail">
                      <span class="dropdown-user-name">{{ displayName }}</span>
                      <span class="dropdown-user-role">{{ roleLabel }}</span>
                    </div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell, Trophy, DArrowLeft, DArrowRight, HomeFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getMenusByRole } from '@/router/dynamic'
import { getUnreadCount } from '@/api/notification'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const UNREAD_COUNT_UPDATED_EVENT = 'notification:unread-count-updated'

const isCollapse = ref(false)
const unreadCount = ref(0)
const currentPath = computed(() => route.path)

const menus = computed(() => {
  return userStore.role ? getMenusByRole(userStore.role) : []
})

const currentMenu = computed(() => {
  return menus.value.find(m => m.path === currentPath.value)
})

const displayName = computed(() => {
  return userStore.userInfo?.studentProfile?.name 
    || userStore.userInfo?.teacherProfile?.name 
    || userStore.userInfo?.username
    || '用户'
})

const roleLabel = computed(() => {
  const map: Record<string, string> = {
    ADMIN: '管理员',
    STUDENT: '学生',
    REVIEWER: '审核教师'
  }
  return map[userStore.role || ''] || ''
})

const roleTagType = computed(() => {
  const map: Record<string, 'primary' | 'success' | 'warning'> = {
    ADMIN: 'primary',
    STUDENT: 'success',
    REVIEWER: 'warning'
  }
  return map[userStore.role || ''] || 'primary'
})

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout()
  }
}

function goToNotifications() {
  const role = userStore.role?.toLowerCase()
  if (role) {
    router.push(`/${role}/notifications`)
  }
}

async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data.data
  } catch (e) {}
}

function handleUnreadCountUpdated(event: Event) {
  const customEvent = event as CustomEvent<number>
  if (typeof customEvent.detail === 'number') {
    unreadCount.value = Math.max(0, customEvent.detail)
  } else {
    fetchUnreadCount()
  }
}

onMounted(() => {
  fetchUnreadCount()
  window.addEventListener(UNREAD_COUNT_UPDATED_EVENT, handleUnreadCountUpdated as EventListener)
})

onBeforeUnmount(() => {
  window.removeEventListener(UNREAD_COUNT_UPDATED_EVENT, handleUnreadCountUpdated as EventListener)
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: #f8fafc;
  font-family: "Inter", "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
  color: #0f172a;
}

/* 侧边栏 */
.layout-aside {
  background: #ffffff;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-right: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.08);
}

/* Logo区域 */
.logo-section {
  padding: 20px 16px 16px;
  border-bottom: 1px solid #e2e8f0;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 44px;
  height: 44px;
  background: #4f46e5;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.1);
}

.logo-text {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.logo-title {
  font-size: 16px;
  font-weight: 600;
  color: #0f172a;
  white-space: nowrap;
  letter-spacing: 0.01em;
}

.logo-subtitle {
  font-size: 11px;
  color: #64748b;
  white-space: nowrap;
  margin-top: 2px;
}

/* 菜单滚动区域 */
.menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

/* 菜单样式 */
.layout-menu {
  border-right: none;
  background: transparent;
  padding: 10px 10px;
}

.layout-menu:not(.el-menu--collapse) {
  width: 100%;
}

.menu-item {
  height: 44px;
  margin: 4px 0;
  border-radius: 8px !important;
  color: #334155 !important;
  transition: background-color 0.2s ease, color 0.2s ease, box-shadow 0.2s ease !important;
  display: flex;
  align-items: center;
}

.menu-item:hover {
  background: #f1f5f9 !important;
  color: #0f172a !important;
}

.menu-item.is-active {
  background: #eef2ff !important;
  color: #4f46e5 !important;
  box-shadow: inset 0 0 0 1px rgba(79, 70, 229, 0.22);
}

:deep(.layout-menu .el-menu-item.is-active .el-icon) {
  color: #4f46e5 !important;
}

.menu-icon {
  width: 18px;
  height: 18px;
  font-size: 18px;
  margin-right: 12px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.menu-title {
  font-size: 14px;
  font-weight: 500;
  line-height: 1;
}

/* 折叠按钮区域 */
.collapse-section {
  padding: 16px;
  border-top: 1px solid #e2e8f0;
}

.collapse-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  color: #64748b;
  cursor: pointer;
  transition: background-color 0.2s ease, color 0.2s ease;
}

.collapse-btn:hover {
  background: #f1f5f9;
  color: #0f172a;
}

.collapse-text {
  font-size: 13px;
  white-space: nowrap;
}

/* 主容器 */
.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 头部 */
.layout-header {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-left: 12px;
}

.breadcrumb-wrap {
  display: flex;
  align-items: center;
  min-height: 40px;
  padding: 0 4px;
}

.breadcrumb-home {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.breadcrumb-icon {
  color: #64748b;
  margin-top: -1px;
}

:deep(.el-breadcrumb__inner) {
  color: #64748b !important;
  font-size: 13px;
  font-weight: 500;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #0f172a !important;
  font-weight: 600;
}

.notification-wrapper {
  cursor: pointer;
}

.icon-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #334155;
  transition: background-color 0.2s ease, color 0.2s ease;
  background: #f1f5f9;
}

.icon-btn:hover {
  background: #eef2ff;
  color: #4f46e5;
}

.header-divider {
  width: 1px;
  height: 24px;
  background: #e2e8f0;
  margin: 0 10px;
}

/* 用户下拉 */
.user-dropdown {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 14px 8px 8px;
  border-radius: 12px;
  cursor: pointer;
  min-height: 48px;
  transition: background-color 0.2s ease;
}

.user-dropdown:hover {
  background: #f8fafc;
}

.user-avatar {
  background: #4f46e5 !important;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #0f172a;
  line-height: 1.2;
}

.role-tag {
  margin-top: 2px;
  font-size: 10px !important;
  padding: 0 6px !important;
  height: 18px !important;
  line-height: 18px !important;
}

.dropdown-arrow {
  color: #64748b;
  font-size: 12px;
}

/* 下拉菜单用户信息 */
.dropdown-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.dropdown-avatar {
  background: #4f46e5 !important;
}

.dropdown-user-detail {
  display: flex;
  flex-direction: column;
}

.dropdown-user-name {
  font-size: 15px;
  font-weight: 600;
  color: #0f172a;
}

.dropdown-user-role {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}

/* 主内容区 */
.layout-main {
  background: #f8fafc;
  padding: 24px 28px;
  overflow-y: auto;
}

/* 过渡动画 */
.fade-text-enter-active,
.fade-text-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.fade-text-enter-from,
.fade-text-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 响应式 */
@media (max-width: 768px) {
  .layout-aside {
    position: fixed;
    z-index: 1000;
    height: 100vh;
  }
  
  .user-info {
    display: none;
  }
}
</style>
