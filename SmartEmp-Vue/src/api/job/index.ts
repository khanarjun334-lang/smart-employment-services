import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { JobPosition, JobCategory, JobApplication } from '@/types/business'

// 职位
export function getPositionPage(params: PageQuery & { positionName?: string }) {
  return request<Result<PageResult<JobPosition>>>({
    url: '/admin/job-positions',
    method: 'get',
    params
  })
}

export function createPosition(data: JobPosition) {
  return request<Result<void>>({
    url: '/admin/job-positions',
    method: 'post',
    data
  })
}

export function updatePosition(id: number, data: JobPosition) {
  return request<Result<void>>({
    url: `/admin/job-positions/${id}`,
    method: 'put',
    data
  })
}

export function deletePosition(id: number) {
  return request<Result<void>>({
    url: `/admin/job-positions/${id}`,
    method: 'delete'
  })
}

// 职位分类
export function getCategoryPage(params: PageQuery & { categoryName?: string }) {
  return request<Result<PageResult<JobCategory>>>({
    url: '/admin/job-categories',
    method: 'get',
    params
  })
}

export function createCategory(data: JobCategory) {
  return request<Result<void>>({
    url: '/admin/job-categories',
    method: 'post',
    data
  })
}

export function updateCategory(id: number, data: JobCategory) {
  return request<Result<void>>({
    url: `/admin/job-categories/${id}`,
    method: 'put',
    data
  })
}

export function deleteCategory(id: number) {
  return request<Result<void>>({
    url: `/admin/job-categories/${id}`,
    method: 'delete'
  })
}

// 投递记录
export function getApplicationPage(params: PageQuery) {
  return request<Result<PageResult<JobApplication>>>({
    url: '/admin/job-applications',
    method: 'get',
    params
  })
}

export function createApplication(data: JobApplication) {
  return request<Result<void>>({
    url: '/admin/job-applications',
    method: 'post',
    data
  })
}

export function updateApplication(id: number, data: JobApplication) {
  return request<Result<void>>({
    url: `/admin/job-applications/${id}`,
    method: 'put',
    data
  })
}

export function deleteApplication(id: number) {
  return request<Result<void>>({
    url: `/admin/job-applications/${id}`,
    method: 'delete'
  })
}
