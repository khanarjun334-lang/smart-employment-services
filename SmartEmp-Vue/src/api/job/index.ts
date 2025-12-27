import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { JobPosition, JobCategory, JobApplication } from '@/types/business'

// ==================== 职位相关 API ====================

// 职位查询参数
export interface PositionQuery extends PageQuery {
  title?: string
  city?: string
  status?: number
}

// 分页查询职位列表
export function getPositionPage(params: PositionQuery) {
  return request<Result<PageResult<JobPosition>>>({
    url: '/admin/job-positions',
    method: 'get',
    params
  })
}

// 创建职位
export function createPosition(data: JobPosition) {
  return request<Result<void>>({
    url: '/admin/job-positions',
    method: 'post',
    data
  })
}

// 更新职位
export function updatePosition(id: number, data: JobPosition) {
  return request<Result<void>>({
    url: `/admin/job-positions/${id}`,
    method: 'put',
    data
  })
}

// 删除职位
export function deletePosition(id: number) {
  return request<Result<void>>({
    url: `/admin/job-positions/${id}`,
    method: 'delete'
  })
}

// 批量删除职位
export function batchDeletePositions(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/job-positions/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改职位状�?
export function batchUpdatePositionStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/job-positions/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出职位数据
export function exportPositions(params?: PositionQuery & { ids?: string }) {
  return request({
    url: '/admin/job-positions/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入职位数据
export function importPositions(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/job-positions/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载职位导入模板
export function downloadPositionTemplate() {
  return request({
    url: '/admin/job-positions/template',
    method: 'get',
    responseType: 'blob'
  })
}

// ==================== 职位分类相关 API ====================

// 分类查询参数
export interface CategoryQuery extends PageQuery {
  name?: string
  parentId?: number
  status?: number
}

// 分页查询分类列表
export function getCategoryPage(params: CategoryQuery) {
  return request<Result<PageResult<JobCategory>>>({
    url: '/admin/job-categories',
    method: 'get',
    params
  })
}

// 创建分类
export function createCategory(data: JobCategory) {
  return request<Result<void>>({
    url: '/admin/job-categories',
    method: 'post',
    data
  })
}

// 更新分类
export function updateCategory(id: number, data: JobCategory) {
  return request<Result<void>>({
    url: `/admin/job-categories/${id}`,
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id: number) {
  return request<Result<void>>({
    url: `/admin/job-categories/${id}`,
    method: 'delete'
  })
}

// 批量删除分类
export function batchDeleteCategories(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/job-categories/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改分类状�?
export function batchUpdateCategoryStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/job-categories/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出分类数据
export function exportCategories(params?: CategoryQuery & { ids?: string }) {
  return request({
    url: '/admin/job-categories/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入分类数据
export function importCategories(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/job-categories/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载分类导入模板
export function downloadCategoryTemplate() {
  return request({
    url: '/admin/job-categories/template',
    method: 'get',
    responseType: 'blob'
  })
}

// ==================== 投递记录相�?API ====================

// 分页查询投递记�?
export function getApplicationPage(params: PageQuery) {
  return request<Result<PageResult<JobApplication>>>({
    url: '/admin/job-applications',
    method: 'get',
    params
  })
}

// 创建投递记�?
export function createApplication(data: JobApplication) {
  return request<Result<void>>({
    url: '/admin/job-applications',
    method: 'post',
    data
  })
}

// 更新投递记�?
export function updateApplication(id: number, data: JobApplication) {
  return request<Result<void>>({
    url: `/admin/job-applications/${id}`,
    method: 'put',
    data
  })
}

// 删除投递记�?
export function deleteApplication(id: number) {
  return request<Result<void>>({
    url: `/admin/job-applications/${id}`,
    method: 'delete'
  })
}

// 批量删除投递记�?
export function batchDeleteApplications(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/job-applications/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改投递状�?
export function batchUpdateApplicationStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/job-applications/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出投递记录数�?
export function exportApplications(params?: { jobId?: number; userId?: number; status?: number; ids?: string }) {
  return request({
    url: '/admin/job-applications/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入投递记录数�?
export function importApplications(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/job-applications/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载投递记录导入模�?
export function downloadApplicationTemplate() {
  return request({
    url: '/admin/job-applications/template',
    method: 'get',
    responseType: 'blob'
  })
}
