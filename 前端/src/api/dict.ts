import request from '@/utils/request'
import type { Result } from '@/types'

// 字典项
export interface DictItem {
  id: number
  typeCode: string
  itemCode: string
  itemName: string
  sort: number
  enabled: boolean
}

// 字典类型
export interface DictType {
  id: number
  typeCode: string
  typeName: string
  enabled: boolean
  createdAt: string
}

// 公共接口：获取字典项列表
export function getDictItems(typeCode: string) {
  return request.get<Result<DictItem[]>>(`/dict/${typeCode}`)
}

// ========== 管理端接口 ==========

// 字典类型分页
export function getDictTypes(params: { page: number; size: number; keyword?: string }) {
  return request.get<Result<{ records: DictType[]; total: number }>>('/admin/dict/types', { params })
}

// 新增字典类型
export function createDictType(data: { typeCode: string; typeName: string; enabled?: boolean }) {
  return request.post<Result<void>>('/admin/dict/types', data)
}

// 修改字典类型
export function updateDictType(id: number, data: { typeCode: string; typeName: string; enabled?: boolean }) {
  return request.put<Result<void>>(`/admin/dict/types/${id}`, data)
}

// 启用/禁用字典类型
export function enableDictType(id: number, enabled: boolean) {
  return request.put<Result<void>>(`/admin/dict/types/${id}/enable`, null, { params: { enabled: enabled ? 1 : 0 } })
}

// 删除字典类型
export function deleteDictType(id: number) {
  return request.delete<Result<void>>(`/admin/dict/types/${id}`)
}

// 字典项分页
export function getDictItemsPage(params: { page: number; size: number; typeCode?: string }) {
  return request.get<Result<{ records: DictItem[]; total: number }>>('/admin/dict/items', { params })
}

// 新增字典项
export function createDictItem(data: { typeCode: string; itemCode: string; itemName: string; sort?: number; enabled?: boolean }) {
  return request.post<Result<void>>('/admin/dict/items', data)
}

// 修改字典项
export function updateDictItem(id: number, data: { typeCode: string; itemCode: string; itemName: string; sort?: number; enabled?: boolean }) {
  return request.put<Result<void>>(`/admin/dict/items/${id}`, data)
}

// 启用/禁用字典项
export function enableDictItem(id: number, enabled: boolean) {
  return request.put<Result<void>>(`/admin/dict/items/${id}/enable`, null, { params: { enabled: enabled ? 1 : 0 } })
}

// 删除字典项
export function deleteDictItem(id: number) {
  return request.delete<Result<void>>(`/admin/dict/items/${id}`)
}
