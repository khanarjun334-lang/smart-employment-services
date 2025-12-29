import request from '@/utils/request'

// 解析后的简历数据类型
export interface ParsedResumeDTO {
  realName?: string
  phone?: string
  email?: string
  expectedPosition?: string
  expectedSalary?: string
  expectedCity?: string
  summary?: string
  educations?: Array<{
    schoolName?: string
    major?: string
    degree?: string
    startDate?: string
    endDate?: string
  }>
  workExperiences?: Array<{
    companyName?: string
    position?: string
    startDate?: string
    endDate?: string
    isCurrent?: number
    description?: string
  }>
  projects?: Array<{
    projectName?: string
    role?: string
    startDate?: string
    endDate?: string
    description?: string
  }>
  skills?: Array<{
    skillName?: string
    level?: string
    description?: string
  }>
  rawText?: string
}

/**
 * 解析PDF简历
 * @param file PDF文件
 */
export function parseResumePdf(file: File): Promise<{ code: number; data: ParsedResumeDTO; msg?: string }> {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/seeker/resumes/parse-pdf',
    method: 'post',
    data: formData,
    timeout: 120000, // AI解析需要较长时间，设置120秒超时
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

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

/**
 * AI点评简历
 * @param resumeId 简历ID
 */
export function aiReviewResume(resumeId: number): Promise<{ code: number; data: string; msg?: string }> {
  return request({
    url: `/seeker/resumes/${resumeId}/ai-review`,
    method: 'get',
    timeout: 120000 // AI点评需要较长时间，设置120秒超时
  })
}
