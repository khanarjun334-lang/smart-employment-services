import request from '@/utils/request'

/**
 * 获取简历PDF预览URL
 * @param resumeId 简历ID
 */
export function getResumePdfUrl(resumeId: number): string {
  const token = localStorage.getItem('token')
  return `/api/seeker/resumes/${resumeId}/pdf?token=${token}`
}

/**
 * 获取简历PDF（Blob格式，用于vue-pdf-embed）
 * @param resumeId 简历ID
 */
export function getResumePdf(resumeId: number) {
  return request({
    url: `/seeker/resumes/${resumeId}/pdf`,
    method: 'get',
    responseType: 'arraybuffer'
  })
}

/**
 * 下载简历PDF
 * @param resumeId 简历ID
 * @param filename 文件名
 */
export async function downloadResumePdf(resumeId: number, filename?: string) {
  const response = await request({
    url: `/seeker/resumes/${resumeId}/pdf/download`,
    method: 'get',
    responseType: 'blob'
  })
  
  // 创建下载链接
  const blob = new Blob([response as unknown as BlobPart], { type: 'application/pdf' })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename ? `${filename}.pdf` : '简历.pdf'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
