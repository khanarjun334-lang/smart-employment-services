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
