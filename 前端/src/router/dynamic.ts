import type { RouteRecordRaw } from 'vue-router'
import type { UserRole } from '@/types'
import Layout from '@/layout/Layout.vue'

const adminRoutes: RouteRecordRaw[] = [
  {
    path: '/admin',
    component: Layout,
    redirect: '/admin/competitions',
    children: [
      {
        path: 'competitions',
        name: 'AdminCompetitions',
        component: () => import('@/views/admin/Competitions.vue'),
        meta: { title: '竞赛管理', icon: 'Medal' }
      },
      {
        path: 'competition-years',
        name: 'AdminCompetitionYears',
        component: () => import('@/views/admin/CompetitionYears.vue'),
        meta: { title: '年度竞赛管理', icon: 'Calendar' }
      },
      {
        path: 'awards',
        name: 'AdminAwards',
        component: () => import('@/views/admin/Awards.vue'),
        meta: { title: '获奖汇总表', icon: 'Trophy' }
      },
      {
        path: 'external-audits',
        name: 'AdminExternalAudits',
        component: () => import('@/views/admin/ExternalAudits.vue'),
        meta: { title: '系统外获奖审核', icon: 'Checked' }
      },
      {
        path: 'stats',
        name: 'AdminStats',
        component: () => import('@/views/admin/Stats.vue'),
        meta: { title: '数据统计', icon: 'DataAnalysis' }
      },
      {
        path: 'ai-assistant',
        name: 'AdminAiAssistant',
        component: () => import('@/views/AiAssistant.vue'),
        meta: { title: 'AI助手', icon: 'ChatDotRound' }
      },
      {
        path: 'academics',
        name: 'AdminAcademics',
        component: () => import('@/views/admin/Academics.vue'),
        meta: { title: '学院专业管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'guidance-teachers',
        name: 'AdminGuidanceTeachers',
        component: () => import('@/views/admin/GuidanceTeachers.vue'),
        meta: { title: '指导教师管理', icon: 'UserFilled' }
      },
      {
        path: 'dicts',
        name: 'AdminDicts',
        component: () => import('@/views/admin/Dicts.vue'),
        meta: { title: '字典管理', icon: 'Collection' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'audit-logs',
        name: 'AdminAuditLogs',
        component: () => import('@/views/admin/AuditLogs.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      },
      {
        path: 'notifications',
        name: 'AdminNotifications',
        component: () => import('@/views/Notifications.vue'),
        meta: { title: '消息通知', icon: 'Bell', hidden: true }
      }
    ]
  }
]

const studentRoutes: RouteRecordRaw[] = [
  {
    path: '/student',
    component: Layout,
    redirect: '/student/competitions',
    children: [
      {
        path: 'competitions',
        name: 'StudentCompetitions',
        component: () => import('@/views/student/Competitions.vue'),
        meta: { title: '可申报竞赛', icon: 'List' }
      },
      {
        path: 'submissions',
        name: 'StudentSubmissions',
        component: () => import('@/views/student/Submissions.vue'),
        meta: { title: '我的申报', icon: 'Document' }
      },
      {
        path: 'ai-assistant',
        name: 'StudentAiAssistant',
        component: () => import('@/views/AiAssistant.vue'),
        meta: { title: 'AI助手', icon: 'ChatDotRound' }
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('@/views/student/Profile.vue'),
        meta: { title: '个人信息', icon: 'User' }
      },
      {
        path: 'submissions/new',
        name: 'StudentSubmissionNew',
        component: () => import('@/views/student/SubmissionEdit.vue'),
        meta: { title: '新建申报', icon: 'Edit', hidden: true }
      },
      {
        path: 'submissions/:id/edit',
        name: 'StudentSubmissionEdit',
        component: () => import('@/views/student/SubmissionEdit.vue'),
        meta: { title: '编辑申报', icon: 'Edit', hidden: true }
      },
      {
        path: 'notifications',
        name: 'StudentNotifications',
        component: () => import('@/views/Notifications.vue'),
        meta: { title: '消息通知', icon: 'Bell', hidden: true }
      }
    ]
  }
]

const reviewerRoutes: RouteRecordRaw[] = [
  {
    path: '/reviewer',
    component: Layout,
    redirect: '/reviewer/competitions',
    children: [
      {
        path: 'competitions',
        name: 'ReviewerCompetitions',
        component: () => import('@/views/reviewer/CompetitionYears.vue'),
        meta: { title: '我的竞赛', icon: 'Medal' }
      },
      {
        path: 'submissions',
        name: 'ReviewerSubmissions',
        component: () => import('@/views/reviewer/Submissions.vue'),
        meta: { title: '审核列表', icon: 'Checked', hidden: true }
      },
      {
        path: 'ai-assistant',
        name: 'ReviewerAiAssistant',
        component: () => import('@/views/AiAssistant.vue'),
        meta: { title: 'AI助手', icon: 'ChatDotRound' }
      },
      {
        path: 'profile',
        name: 'ReviewerProfile',
        component: () => import('@/views/reviewer/Profile.vue'),
        meta: { title: '个人信息', icon: 'User' }
      },
      {
        path: 'notifications',
        name: 'ReviewerNotifications',
        component: () => import('@/views/Notifications.vue'),
        meta: { title: '消息通知', icon: 'Bell', hidden: true }
      }
    ]
  }
]

export function generateRoutesByRole(role: UserRole): RouteRecordRaw[] {
  switch (role) {
    case 'ADMIN':
      return adminRoutes
    case 'STUDENT':
      return studentRoutes
    case 'REVIEWER':
      return reviewerRoutes
    default:
      return []
  }
}

export interface MenuItem {
  path: string
  title: string
  icon: string
  children?: MenuItem[]
}

export function getMenusByRole(role: UserRole): MenuItem[] {
  switch (role) {
    case 'ADMIN':
      return [
        { path: '/admin/competitions', title: '竞赛管理', icon: 'Medal' },
        { path: '/admin/competition-years', title: '年度竞赛管理', icon: 'Calendar' },
        { path: '/admin/awards', title: '获奖汇总表', icon: 'Trophy' },
        { path: '/admin/external-audits', title: '系统外获奖审核', icon: 'Checked' },
        { path: '/admin/stats', title: '数据统计', icon: 'DataAnalysis' },
        { path: '/admin/ai-assistant', title: 'AI助手', icon: 'ChatDotRound' },
        { path: '/admin/academics', title: '学院专业管理', icon: 'OfficeBuilding' },
        { path: '/admin/guidance-teachers', title: '指导教师管理', icon: 'UserFilled' },
        { path: '/admin/dicts', title: '字典管理', icon: 'Collection' },
        { path: '/admin/users', title: '用户管理', icon: 'User' },
        { path: '/admin/audit-logs', title: '操作日志', icon: 'Document' }
      ]
    case 'STUDENT':
      return [
        { path: '/student/competitions', title: '可申报竞赛', icon: 'List' },
        { path: '/student/submissions', title: '我的申报', icon: 'Document' },
        { path: '/student/ai-assistant', title: 'AI助手', icon: 'ChatDotRound' },
        { path: '/student/profile', title: '个人信息', icon: 'User' }
      ]
    case 'REVIEWER':
      return [
        { path: '/reviewer/competitions', title: '我的竞赛', icon: 'Medal' },
        { path: '/reviewer/ai-assistant', title: 'AI助手', icon: 'ChatDotRound' },
        { path: '/reviewer/profile', title: '个人信息', icon: 'User' }
      ]
    default:
      return []
  }
}
