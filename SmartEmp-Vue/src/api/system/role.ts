import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { SysRole } from '@/types/system'

export interface RoleQuery extends PageQuery {
  roleName?: string
  status?: number
}

export function getRolePage(params: RoleQuery) {
  return request<Result<PageResult<SysRole>>>({
    url: '/admin/roles',
    method: 'get',
    params
  })
}

export function getRoleDetail(id: number) {
  return request<Result<SysRole>>({
    url: `/admin/roles/${id}`,
    method: 'get'
  })
}

export function createRole(data: SysRole) {
  return request<Result<void>>({
    url: '/admin/roles',
    method: 'post',
    data
  })
}

export function updateRole(id: number, data: SysRole) {
  return request<Result<void>>({
    url: `/admin/roles/${id}`,
    method: 'put',
    data
  })
}

export function deleteRole(id: number) {
  return request<Result<void>>({
    url: `/admin/roles/${id}`,
    method: 'delete'
  })
}

// 批量删除角色
export function batchDeleteRoles(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/roles/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改角色状�?
export function batchUpdateRoleStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/roles/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出角色数据
export function exportRoles(params: RoleQuery & { ids?: string }) {
  return request({
    url: '/admin/roles/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入角色数据
export function importRoles(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/roles/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载导入模板
export function downloadRoleTemplate() {
  return request({
    url: '/admin/roles/template',
    method: 'get',
    responseType: 'blob'
  })
}
