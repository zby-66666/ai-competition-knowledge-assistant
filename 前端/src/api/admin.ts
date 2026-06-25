import request from '@/utils/request'
import type {
  Result,
  PageResult,
  CompetitionYear,
  AwardSummary,
  StatVO,
  LevelTrendVO,
  CollegeCompetitionStatVO,
  StudentRankingVO,
  StudentAwardDetailVO,
  Submission
} from '@/types'

export interface CompetitionYearPayload {
  competitionId?: number
  year?: number
  formType?: number
  isOpen?: boolean
  applyStartAt?: string
  applyEndAt?: string
  clearApplyTime?: boolean
  reviewTeacherUserId?: number
  remark?: string
}

// 竞赛年度管理
export function getCompetitionYears(params: { current: number; size: number; competitionId?: number; year?: number }) {
  return request.get<Result<PageResult<CompetitionYear>>>('/admin/competition-years', { params })
}

export function getCompetitionYearById(id: number) {
  return request.get<Result<CompetitionYear>>(`/admin/competition-years/${id}`)
}

export function createCompetitionYear(data: CompetitionYearPayload) {
  return request.post<Result<void>>('/admin/competition-years', data)
}

export function updateCompetitionYear(id: number, data: CompetitionYearPayload) {
  return request.put<Result<void>>(`/admin/competition-years/${id}`, data)
}

export function deleteCompetitionYear(id: number) {
  return request.delete<Result<void>>(`/admin/competition-years/${id}`)
}

// 获奖汇总
export function getAwards(params: { 
  current: number
  size: number
  year?: number
  college?: string
  competitionId?: number
  awardCategory?: string
  awardLevel?: string
  status?: number 
}) {
  return request.get<Result<PageResult<AwardSummary>>>('/admin/awards', { params })
}

// 导出获奖数据
export function exportAwards(params: { year?: number; college?: string; competitionId?: number; awardLevel?: string; status?: number }) {
  return request.get('/admin/awards/export', {
    params,
    responseType: 'blob'
  })
}

// 统计接口
export function getStatsByCollege(year?: number) {
  return request.get<Result<StatVO[]>>('/admin/stats/byCollege', { params: { year } })
}

export function getStatsByYear() {
  return request.get<Result<StatVO[]>>('/admin/stats/byYear')
}

export function getStatsByLevel(year?: number) {
  return request.get<Result<StatVO[]>>('/admin/stats/byLevel', { params: { year } })
}

export function getStatsAmountByCollege(year?: number) {
  return request.get<Result<StatVO[]>>('/admin/stats/amountByCollege', { params: { year } })
}

export function getStatsByMajor(params?: { year?: number; college?: string }) {
  return request.get<Result<StatVO[]>>('/admin/stats/byMajor', { params })
}

export function getLevelTrend(college?: string) {
  return request.get<Result<LevelTrendVO[]>>('/admin/stats/levelTrend', { params: { college } })
}

export function getCollegeCompetitionOverview(params: { college: string; year?: number }) {
  return request.get<Result<CollegeCompetitionStatVO[]>>('/admin/stats/collegeCompetitionOverview', { params })
}

export function getStudentRanking(params?: { year?: number; college?: string; major?: string }) {
  return request.get<Result<StudentRankingVO[]>>('/admin/stats/studentRanking', { params })
}

export function getStudentAwardDetails(params: { studentUserId: number; year?: number; startYear?: number; endYear?: number }) {
  return request.get<Result<StudentAwardDetailVO[]>>('/admin/stats/studentAwardDetails', { params })
}

export function exportStudentAwardDetails(params: { studentUserId: number; year?: number; startYear?: number; endYear?: number }) {
  return request.get('/admin/stats/studentAwardDetails/export', {
    params,
    responseType: 'blob'
  })
}

export function getExternalSubmissions(params: { current: number; size: number; auditStatus?: number; keyword?: string }) {
  return request.get<Result<PageResult<Submission>>>('/admin/external-submissions', { params })
}

export function approveExternalSubmission(id: number, comment?: string) {
  return request.post<Result<void>>(`/admin/external-submissions/${id}/approve`, { comment })
}

export function rejectExternalSubmission(id: number, comment?: string) {
  return request.post<Result<void>>(`/admin/external-submissions/${id}/reject`, { comment })
}

// 获取审核教师列表（用于绑定）
export function getReviewers() {
  return request.get<Result<{ userId: number; username: string; name: string }[]>>('/admin/reviewers')
}

// 竞赛库管理
export function getCompetitions(params?: { current?: number; size?: number; name?: string }) {
  return request.get<Result<PageResult<{ id: number; name: string; description?: string; createdAt?: string }>>>('/admin/competitions', { params })
}

export function getAllCompetitions() {
  return request.get<Result<{ id: number; name: string }[]>>('/admin/competitions/all')
}

export function createCompetition(data: { name: string; description?: string }) {
  return request.post<Result<void>>('/admin/competitions', data)
}

export function updateCompetition(id: number, data: { name: string; description?: string }) {
  return request.put<Result<void>>(`/admin/competitions/${id}`, data)
}

export function deleteCompetition(id: number) {
  return request.delete<Result<void>>(`/admin/competitions/${id}`)
}
