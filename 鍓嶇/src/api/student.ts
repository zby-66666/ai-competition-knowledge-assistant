import request from '@/utils/request'
import type { Result, CompetitionYear, Submission, Member } from '@/types'

// ========== 个人信息管理 ==========

export interface StudentProfile {
  id: number
  userId: number
  studentNo: string
  name: string
  college?: string
  major?: string
  enrollmentYear?: number
  phone?: string
  email?: string
}

// 获取我的个人信息
export function getMyProfile() {
  return request.get<Result<StudentProfile>>('/student/profile')
}

// 更新我的个人信息
export function updateMyProfile(data: Partial<StudentProfile>) {
  return request.put<Result<void>>('/student/profile', data)
}

// 根据学号查询团队成员
export function lookupMemberByStudentNo(studentNo: string) {
  return request.get<Result<StudentProfile>>('/student/member/lookup', { params: { studentNo } })
}

// ========== 竞赛与申报 ==========

// 获取可申报的竞赛年度
export function getOpenCompetitionYears(year?: number) {
  return request.get<Result<CompetitionYear[]>>('/student/competition-years', { params: { year } })
}

// 获取我的申报列表
export function getMySubmissions() {
  return request.get<Result<Submission[]>>('/student/submissions')
}

// 获取申报详情
export function getSubmissionById(id: number) {
  return request.get<Result<Submission>>(`/student/submissions/${id}`)
}

// 创建申报（草稿）
export interface SubmissionCreateDTO {
  competitionYearId?: number
  sourceType?: 'CATALOG' | 'EXTERNAL'
  externalCompetitionName?: string
  externalCompetitionDescription?: string
  externalCompetitionYear?: number
  externalFormType?: number
  workName?: string
  awardTime?: string
  awardCategory?: string
  awardLevel?: string
  awardAmount?: number
  guidanceTeacherName?: string
  guidanceTeacherCollege?: string
  certificateFileId?: number
  submissionNote?: string
  members?: Member[]
}

export function createSubmission(data: SubmissionCreateDTO) {
  return request.post<Result<number>>('/student/submissions', data)
}

// 更新申报
export function updateSubmission(id: number, data: SubmissionCreateDTO) {
  return request.put<Result<void>>(`/student/submissions/${id}`, data)
}

// 提交申报
export function submitSubmission(id: number) {
  return request.post<Result<void>>(`/student/submissions/${id}/submit`)
}

// 删除草稿
export function deleteSubmission(id: number) {
  return request.delete<Result<void>>(`/student/submissions/${id}`)
}

// 撤回申报
export function withdrawSubmission(id: number) {
  return request.post<Result<void>>(`/student/submissions/${id}/withdraw`)
}
