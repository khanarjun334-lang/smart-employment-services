import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { Company } from '@/types/business'

export function getCompanyPage(params: PageQuery & { companyName?: string }) {
  return request<Result<PageResult<Company>>>({
    url: '/admin/companies',
    method: 'get',
    params
  })
}

export function createCompany(data: Company) {
  return request<Result<void>>({
    url: '/admin/companies',
    method: 'post',
    data
  })
}

export function updateCompany(id: number, data: Company) {
  return request<Result<void>>({
    url: `/admin/companies/${id}`,
    method: 'put',
    data
  })
}

export function deleteCompany(id: number) {
  return request<Result<void>>({
    url: `/admin/companies/${id}`,
    method: 'delete'
  })
}
