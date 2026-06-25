import request from '@/utils/request'
import type { Result, PageResult, Submission, TeacherProfile } from '@/types'

// 获取我的个人信息
export function getMyProfile() {
  return request.get<Result<TeacherProfile>>('/reviewer/profile')
}

// 更新我的个人信息
export function updateMyProfile(data: Partial<TeacherProfile>) {
  return request.put<Result<void>>('/reviewer/profile', data)
}

// 竞赛年度选项（用于导出多选）
export interface CompetitionYearOption {
  competitionYearId: number
  year: number
  competitionName: string
  applyStartAt?: string
  applyEndAt?: string
}

// 审核教师-年度竞赛（带统计）
export interface ReviewerCompetitionYear {
  id: number
  competitionId: number
  competitionName: string
  competitionDescription?: string
  year: number
  formType: number
  formTypeDesc?: string
  isOpen: boolean
  applyStartAt?: string
  applyEndAt?: string
  pendingCount: number
  approvedCount: number
  rejectedCount: number
  totalCount: number
}

// 获取我负责的竞赛列表（带统计）
export function getMyCompetitionYears() {
  return request.get<Result<ReviewerCompetitionYear[]>>('/reviewer/competition-years')
}

// 获取我负责的比赛下拉选项
export function getCompetitionYearOptions() {
  return request.get<Result<CompetitionYearOption[]>>('/reviewer/competition-years/options')
}

// 获取待审核列表
export function getReviewSubmissions(params: { 
  current: number
  size: number
  status?: number
  year?: number
  competitionYearId?: number 
}) {
  return request.get<Result<PageResult<Submission>>>('/reviewer/submissions', { params })
}

// 通过申报
export function approveSubmission(id: number, comment?: string) {
  return request.post<Result<void>>(`/reviewer/submissions/${id}/approve`, { comment })
}

// 驳回申报
export function rejectSubmission(id: number, comment: string) {
  return request.post<Result<void>>(`/reviewer/submissions/${id}/reject`, { comment })
}

// 导出Excel
export function exportSubmissions(params: { 
  competitionYearIds: number[]
  status?: string
  keyword?: string 
}) {
  return request.get('/reviewer/submissions/export', {
    params: {
      competitionYearIds: params.competitionYearIds.join(','),
      status: params.status,
      keyword: params.keyword
    },
    responseType: 'blob'
  })
}
