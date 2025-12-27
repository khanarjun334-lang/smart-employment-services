import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { University, StudentEmployment } from '@/types/business'

// 高校
export function getUniversityPage(params: PageQuery & { universityName?: string }) {
  return request<Result<PageResult<University>>>({
    url: '/admin/universities',
    method: 'get',
    params
  })
}

export function createUniversity(data: University) {
  return request<Result<void>>({
    url: '/admin/universities',
    method: 'post',
    data
  })
}

export function updateUniversity(id: number, data: University) {
  return request<Result<void>>({
    url: `/admin/universities/${id}`,
    method: 'put',
    data
  })
}

export function deleteUniversity(id: number) {
  return request<Result<void>>({
    url: `/admin/universities/${id}`,
    method: 'delete'
  })
}

// 批量删除高校
export function batchDeleteUniversities(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/universities/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改高校状�?
export function batchUpdateUniversityStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/universities/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出高校数据
export function exportUniversities(params?: { universityName?: string; province?: string; verifyStatus?: number; ids?: string }) {
  return request({
    url: '/admin/universities/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入高校数据
export function importUniversities(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/universities/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载高校导入模板
export function downloadUniversityTemplate() {
  return request({
    url: '/admin/universities/template',
    method: 'get',
    responseType: 'blob'
  })
}

// 就业统计
export function getEmploymentPage(params: PageQuery & { studentName?: string }) {
  return request<Result<PageResult<StudentEmployment>>>({
    url: '/admin/student-employments',
    method: 'get',
    params
  })
}

export function createEmployment(data: StudentEmployment) {
  return request<Result<void>>({
    url: '/admin/student-employments',
    method: 'post',
    data
  })
}

export function updateEmployment(id: number, data: StudentEmployment) {
  return request<Result<void>>({
    url: `/admin/student-employments/${id}`,
    method: 'put',
    data
  })
}

export function deleteEmployment(id: number) {
  return request<Result<void>>({
    url: `/admin/student-employments/${id}`,
    method: 'delete'
  })
}

// 批量删除就业记录
export function batchDeleteEmployments(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/student-employments/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改就业状�?
export function batchUpdateEmploymentStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/student-employments/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出就业统计数据
export function exportEmployments(params?: { universityId?: number; major?: string; status?: number; ids?: string }) {
  return request({
    url: '/admin/student-employments/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入就业统计数据
export function importEmployments(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/student-employments/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载就业统计导入模板
export function downloadEmploymentTemplate() {
  return request({
    url: '/admin/student-employments/template',
    method: 'get',
    responseType: 'blob'
  })
}
