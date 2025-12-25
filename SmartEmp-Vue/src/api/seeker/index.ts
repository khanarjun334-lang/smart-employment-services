import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { JobSeeker, Resume } from '@/types/business'

// 求职者
export function getSeekerPage(params: PageQuery & { realName?: string }) {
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

// 简历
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
