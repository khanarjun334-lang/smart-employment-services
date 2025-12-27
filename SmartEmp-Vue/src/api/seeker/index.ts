import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { JobSeeker, Resume } from '@/types/business'

// 求职者查询参数类�?
export interface SeekerQuery extends PageQuery {
  realName?: string
  jobStatus?: number
}

// 求职�?
export function getSeekerPage(params: SeekerQuery) {
  return request<Result<PageResult<JobSeeker>>>({
    url: '/admin/job-seekers',
    method: 'get',
    params
  })
}

export function createSeeker(data: JobSeeker) {
  return request<Result<void>>({
    url: '/admin/job-seekers',
    method: 'post',
    data
  })
}

export function updateSeeker(id: number, data: JobSeeker) {
  return request<Result<void>>({
    url: `/admin/job-seekers/${id}`,
    method: 'put',
    data
  })
}

export function deleteSeeker(id: number) {
  return request<Result<void>>({
    url: `/admin/job-seekers/${id}`,
    method: 'delete'
  })
}

// 批量删除求职�?
export function batchDeleteSeekers(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/job-seekers/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改求职者状�?
export function batchUpdateSeekerStatus(ids: number[], jobStatus: number) {
  return request<Result<void>>({
    url: '/admin/job-seekers/batch/status',
    method: 'put',
    data: { ids, jobStatus }
  })
}

// 导出求职者数�?
export function exportSeekers(params: SeekerQuery & { ids?: string }) {
  return request({
    url: '/admin/job-seekers/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入求职者数�?
export function importSeekers(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/job-seekers/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载导入模板
export function downloadSeekerTemplate() {
  return request({
    url: '/admin/job-seekers/template',
    method: 'get',
    responseType: 'blob'
  })
}

// 简�?
export function getResumePage(params: PageQuery & { resumeName?: string }) {
  return request<Result<PageResult<Resume>>>({
    url: '/admin/resumes',
    method: 'get',
    params
  })
}

export function createResume(data: Resume) {
  return request<Result<void>>({
    url: '/admin/resumes',
    method: 'post',
    data
  })
}

export function updateResume(id: number, data: Resume) {
  return request<Result<void>>({
    url: `/admin/resumes/${id}`,
    method: 'put',
    data
  })
}

export function deleteResume(id: number) {
  return request<Result<void>>({
    url: `/admin/resumes/${id}`,
    method: 'delete'
  })
}

// 批量删除简�?
export function batchDeleteResumes(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/resumes/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改简历状�?
export function batchUpdateResumeStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/resumes/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出简历数�?
export function exportResumes(params?: { resumeName?: string; userId?: number; status?: number; ids?: string }) {
  return request({
    url: '/admin/resumes/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入简历数�?
export function importResumes(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/resumes/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载简历导入模�?
export function downloadResumeTemplate() {
  return request({
    url: '/admin/resumes/template',
    method: 'get',
    responseType: 'blob'
  })
}
