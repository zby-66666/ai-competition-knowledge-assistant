import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  // 关键：根路径必须存在，否则会落到兜底 -> /404
  { path: '/', name: 'Root', redirect: '/login', meta: { title: '首页', public: true } },

  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', public: true }
  },
  {
    path: '/forgot',
    name: 'Forgot',
    component: () => import('@/views/Forgot.vue'),
    meta: { title: '找回密码', public: true }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/404.vue'),
    meta: { title: '页面不存在', public: true }
  }
  // 注意：兜底路由不在这里，会在动态路由生成后添加
]

// 兜底路由（动态添加）
export const notFoundRoute: RouteRecordRaw = {
  path: '/:pathMatch(.*)*',
  name: 'CatchAll',
  redirect: '/404'
}

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const { useUserStore } = await import('@/stores/user')
  const userStore = useUserStore()

  document.title = `${to.meta.title || '竞赛管理系统'} - 竞赛管理系统`

  // 1) 公共页面：如果未登录，必须放行；如果已登录，才做角色跳转
  if ((to.meta as any)?.public || to.path === '/login' || to.path === '/404' || to.path === '/register' || to.path === '/forgot') {
    if (!userStore.isLoggedIn) return true

    // 已登录访问 login/root：跳到角色首页
    if (to.path === '/login' || to.path === '/') {
      const r = userStore.role
      if (r === 'ADMIN') return '/admin/competitions'
      if (r === 'STUDENT') return '/student/competitions'
      if (r === 'REVIEWER') return '/reviewer/submissions'

      // role 异常：清理登录态回登录（避免循环）
      userStore.logout()
      return '/login'
    }

    return true
  }

  // 2) 非公共页面：未登录直接去登录
  if (!userStore.isLoggedIn) return '/login'

  // 3) 已登录：确保 userInfo
  if (!userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch (e) {
      userStore.logout()
      return '/login'
    }
  }

  // 4) 已登录：确保动态路由已生成
  if (!userStore.isRoutesGenerated) {
    await userStore.generateRoutes()
    // 生成完路由后，重新进入目标路由
    return { path: to.fullPath, replace: true }
  }

  return true
})



export default router
