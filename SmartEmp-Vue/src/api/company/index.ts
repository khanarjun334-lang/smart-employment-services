import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { Company } from '@/types/business'

export interface CompanyQuery extends PageQuery {
  companyName?: string
  city?: string
  verifyStatus?: number
}

export function getCompanyPage(params: CompanyQuery) {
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

// 批量删除企业
export function batchDeleteCompanies(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/companies/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改企业状�?
export function batchUpdateCompanyStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/companies/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出企业数据
export function exportCompanies(params: CompanyQuery & { ids?: string }) {
  return request({
    url: '/admin/companies/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入企业数据
export function importCompanies(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/companies/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载导入模板
export function downloadCompanyTemplate() {
  return request({
    url: '/admin/companies/template',
    method: 'get',
    responseType: 'blob'
  })
}
