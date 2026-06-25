import request from '@/utils/request'
import type { Result } from '@/types'

let cachedAcademicTree: CollegeOption[] | null = null
let academicTreePromise: Promise<CollegeOption[]> | null = null

export interface MajorOption {
  id: number
  collegeId: number
  majorName: string
  sort: number
  enabled: boolean
}

export interface CollegeOption {
  id: number
  collegeName: string
  sort: number
  enabled: boolean
  majors: MajorOption[]
}

export interface GuidanceTeacherOption {
  id: number
  teacherName: string
  college: string
  sort: number
  enabled: boolean
}

export function getAcademicTree() {
  return request.get<Result<CollegeOption[]>>('/academics/tree')
}

export function getGuidanceTeachers() {
  return request.get<Result<GuidanceTeacherOption[]>>('/academics/guidance-teachers')
}

export function getAdminGuidanceTeachers() {
  return request.get<Result<GuidanceTeacherOption[]>>('/admin/academics/guidance-teachers')
}

export async function getAcademicTreeCached(force = false) {
  if (!force && cachedAcademicTree) return cachedAcademicTree
  if (!force && academicTreePromise) return academicTreePromise

  academicTreePromise = getAcademicTree().then((res) => {
    cachedAcademicTree = res.data.data
    return cachedAcademicTree
  }).finally(() => {
    academicTreePromise = null
  })

  return academicTreePromise
}

export function clearAcademicTreeCache() {
  cachedAcademicTree = null
  academicTreePromise = null
}

export function getAdminAcademicTree() {
  return request.get<Result<CollegeOption[]>>('/admin/academics/tree')
}

export function createCollege(data: { collegeName: string; sort: number; enabled?: boolean }) {
  return request.post<Result<void>>('/admin/academics/colleges', data)
}

export function updateCollege(id: number, data: { collegeName: string; sort: number; enabled?: boolean }) {
  return request.put<Result<void>>(`/admin/academics/colleges/${id}`, data)
}

export function deleteCollege(id: number) {
  return request.delete<Result<void>>(`/admin/academics/colleges/${id}`)
}

export function createMajor(data: { collegeId: number; majorName: string; sort: number; enabled?: boolean }) {
  return request.post<Result<void>>('/admin/academics/majors', data)
}

export function updateMajor(id: number, data: { collegeId: number; majorName: string; sort: number; enabled?: boolean }) {
  return request.put<Result<void>>(`/admin/academics/majors/${id}`, data)
}

export function deleteMajor(id: number) {
  return request.delete<Result<void>>(`/admin/academics/majors/${id}`)
}

export function createGuidanceTeacher(data: { teacherName: string; college: string; sort: number; enabled?: boolean }) {
  return request.post<Result<void>>('/admin/academics/guidance-teachers', data)
}

export function updateGuidanceTeacher(id: number, data: { teacherName: string; college: string; sort: number; enabled?: boolean }) {
  return request.put<Result<void>>(`/admin/academics/guidance-teachers/${id}`, data)
}

export function deleteGuidanceTeacher(id: number) {
  return request.delete<Result<void>>(`/admin/academics/guidance-teachers/${id}`)
}
