import request from '@/utils/request'
import type { Result } from '@/types'

export interface AiSource {
  content: string
}

export interface AiChatResponse {
  answer: string
  sources: AiSource[]
  modelName: string
}

export interface AiKnowledgeStatus {
  ready: boolean
  segmentCount: number
  documentCount: number
  knowledgeLocation: string
  chatModel: string
  embeddingModel: string
}

export interface AiKnowledgeDocument {
  fileName: string
  sourceType: 'BUILT_IN' | 'UPLOADED'
  fileType: string
  fileSize: number
  uploadedAt?: string
}

export function chatWithAi(question: string) {
  return request.post<Result<AiChatResponse>>(
    '/ai/chat',
    { question },
    { timeout: 120000 }
  )
}

export function getAiKnowledgeStatus() {
  return request.get<Result<AiKnowledgeStatus>>('/ai/knowledge/status')
}

export function reloadAiKnowledgeBase() {
  return request.post<Result<AiKnowledgeStatus>>(
    '/ai/knowledge/reload',
    undefined,
    { timeout: 120000 }
  )
}

export function uploadAiKnowledgeDocument(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<Result<AiKnowledgeStatus>>('/ai/knowledge/upload', formData, {
    timeout: 120000,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getAiKnowledgeDocuments() {
  return request.get<Result<AiKnowledgeDocument[]>>('/ai/knowledge/documents')
}

export function deleteAiKnowledgeDocument(fileName: string) {
  return request.delete<Result<AiKnowledgeStatus>>('/ai/knowledge/documents', {
    params: { fileName },
    timeout: 120000
  })
}