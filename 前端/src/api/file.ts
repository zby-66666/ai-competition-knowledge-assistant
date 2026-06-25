import request from '@/utils/request'
import type { Result, SysFile } from '@/types'

// 上传证书文件
export function uploadCertificate(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<Result<SysFile>>('/files/certificates', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
