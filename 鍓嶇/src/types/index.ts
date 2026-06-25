// 通用响应结构
export interface Result<T = any> {
  code: number
  message: string
  data: T
}

// 分页结果（MyBatis-Plus格式）
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

// 分页请求参数
export interface PageParams {
  current: number
  size: number
}

// 用户角色
export type UserRole = 'ADMIN' | 'STUDENT' | 'REVIEWER'

// 登录请求
export interface LoginRequest {
  username: string
  password: string
}

// 登录响应
export interface LoginResponse {
  token: string
  role: UserRole
  userId: number
}

// 学生档案
export interface StudentProfile {
  id: number
  userId: number
  studentNo: string
  name: string
  college: string
  major: string
  enrollmentYear: number
}

// 教师档案
export interface TeacherProfile {
  id: number
  userId: number
  teacherNo: string
  name: string
  college: string
  title: string
  major: string
}

// 用户信息
export interface UserInfo {
  userId: number
  username: string
  role: UserRole
  studentProfile?: StudentProfile
  teacherProfile?: TeacherProfile
}

// 竞赛年度
export interface CompetitionYear {
  id: number
  competitionId: number
  competitionName: string
  year: number
  formType: number
  formTypeDesc?: string
  isOpen: boolean
  applyStartAt?: string
  applyEndAt?: string
  reviewTeacherUserId?: number
  reviewTeacherName?: string
  remark?: string
  createdAt: string
}

// 申报状态
export enum SubmissionStatus {
  DRAFT = 0,
  SUBMITTED = 1,
  APPROVED = 2,
  REJECTED = 3
}

// 申报状态映射
export const SubmissionStatusMap: Record<SubmissionStatus, { label: string; type: 'info' | 'warning' | 'success' | 'danger' }> = {
  [SubmissionStatus.DRAFT]: { label: '草稿', type: 'info' },
  [SubmissionStatus.SUBMITTED]: { label: '已提交', type: 'warning' },
  [SubmissionStatus.APPROVED]: { label: '已通过', type: 'success' },
  [SubmissionStatus.REJECTED]: { label: '已驳回', type: 'danger' }
}

// 团队成员
export interface Member {
  id?: number
  submissionId?: number
  studentUserId?: number
  studentNo: string
  name: string
  college: string
  major: string
  isLeader: boolean
}

// 文件信息
export interface SysFile {
  id: number
  fileName: string
  storagePath: string
  contentType?: string
  fileSize?: number
}

// 申报记录（学生端/审核端）
export interface Submission {
  id: number
  competitionYearId?: number
  sourceType?: 'CATALOG' | 'EXTERNAL'
  externalAuditStatus?: number
  externalAuditComment?: string
  externalCompetitionDescription?: string
  competitionName: string
  year: number
  formType?: number
  leaderStudentUserId: number
  leaderStudentName: string
  workName: string
  awardTime?: string
  awardCategory?: string
  awardLevel: string
  awardAmount: number
  guidanceTeacherName?: string
  guidanceTeacherCollege?: string
  certificateFileId?: number
  certificateFile?: SysFile
  certificateNo?: string
  submissionNote?: string
  status: SubmissionStatus
  statusDesc?: string
  reviewerUserId?: number
  reviewerName?: string
  reviewComment?: string
  reviewedAt?: string
  submittedAt?: string
  createdAt: string
  members?: Member[]
}

// 获奖汇总（管理端）
export interface AwardSummary {
  id: number
  competitionName: string
  year: number
  workName: string
  leaderStudentNo: string
  leaderStudentName: string
  leaderStudentCollege: string
  awardTime?: string
  awardCategory?: string
  awardLevel: string
  awardAmount: number
  guidanceTeacherName?: string
  guidanceTeacherCollege?: string
  status: number
  statusDesc?: string
  reviewerName?: string
  reviewedAt?: string
  submittedAt?: string
}

// 统计数据
export interface StatVO {
  name: string
  count: number
  amount?: number
}

export interface LevelTrendVO {
  year: string
  totalCount: number
  firstPrizeCount: number
  secondPrizeCount: number
  thirdPrizeCount: number
}

export interface CollegeCompetitionStatVO {
  competitionName: string
  awardCount: number
  awardAmount?: number
}

export interface StudentRankingVO {
  userId: number
  studentNo: string
  studentName: string
  college: string
  major: string
  awardCount: number
  awardAmount?: number
  firstPrizeCount: number
  secondPrizeCount: number
  thirdPrizeCount: number
}

export interface StudentAwardDetailVO {
  submissionId: number
  studentUserId: number
  studentNo: string
  studentName: string
  college: string
  major: string
  competitionName: string
  year: number
  workName: string
  awardTime?: string
  awardCategory?: string
  awardLevel?: string
  awardAmount?: number
  statusDesc?: string
  submittedAt?: string
}

// 兼容旧类型名
export type StatByCollege = StatVO
export type StatByYear = StatVO
export type StatByLevel = StatVO
export type StatAmountByCollege = StatVO
