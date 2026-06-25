import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '@/types'
import { login as loginApi, getCurrentUser } from '@/api/auth'
import router, { notFoundRoute } from '@/router'
import { generateRoutesByRole } from '@/router/dynamic'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(
    localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')!) : null
  )
  const isRoutesGenerated = ref(false)

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.role)

  // 登录
  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    const data = res.data.data

    token.value = data.token
    localStorage.setItem('token', data.token)

    // 获取用户详细信息
    await fetchUserInfo()

    // 生成动态路由
    await generateRoutes()

    return data
  }

  // 获取用户信息
  async function fetchUserInfo() {
    const res = await getCurrentUser()
    userInfo.value = res.data.data
    localStorage.setItem('userInfo', JSON.stringify(res.data.data))
    return res.data.data
  }

  // 生成动态路由
  async function generateRoutes() {
    if (!userInfo.value?.role || isRoutesGenerated.value) return

    const routes = generateRoutesByRole(userInfo.value.role)

    // 把动态路由添加到根级别
    routes.forEach((r) => {
      router.addRoute(r)
    })

    // 最后添加兜底路由（确保在动态路由之后）
    if (!router.hasRoute('CatchAll')) {
      router.addRoute(notFoundRoute)
    }

    isRoutesGenerated.value = true
  }


  // 退出登录
  async function logout() {
    // 调用后端将 Token 加入黑名单
    try {
      const { logout: logoutApi } = await import('@/api/auth')
      await logoutApi()
    } catch (e) {
      // 忽略错误，继续清理本地状态
    }

    token.value = ''
    userInfo.value = null
    isRoutesGenerated.value = false
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')

    // 重置路由（刷新页面以清除动态路由）
    router.push('/login')
    setTimeout(() => {
      window.location.reload()
    }, 100)
  }

  // 初始化（页面刷新时恢复路由）
  async function init() {
    if (token.value && userInfo.value && !isRoutesGenerated.value) {
      await generateRoutes()
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    role,
    isRoutesGenerated,
    login,
    fetchUserInfo,
    generateRoutes,
    logout,
    init
  }
})
