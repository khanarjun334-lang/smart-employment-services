import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { SysPermission } from '@/types/system'

// 权限查询参数
export interface PermissionQuery extends PageQuery {
  permissionName?: string
  permissionKey?: string
  permissionType?: number
  parentId?: number
  status?: number
}

export function getPermissionPage(params: PageQuery & { permissionName?: string }) {
  return request<Result<PageResult<SysPermission>>>({
    url: '/admin/permissions',
    method: 'get',
    params
  })
}

export function getPermissionDetail(id: number) {
  return request<Result<SysPermission>>({
    url: `/admin/permissions/${id}`,
    method: 'get'
  })
}

export function createPermission(data: SysPermission) {
  return request<Result<void>>({
    url: '/admin/permissions',
    method: 'post',
    data
  })
}

export function updatePermission(id: number, data: SysPermission) {
  return request<Result<void>>({
    url: `/admin/permissions/${id}`,
    method: 'put',
    data
  })
}

export function deletePermission(id: number) {
  return request<Result<void>>({
    url: `/admin/permissions/${id}`,
    method: 'delete'
  })
}

// 批量删除权限
export function batchDeletePermissions(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/permissions/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改权限状�?
export function batchUpdatePermissionStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/permissions/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出权限数据
export function exportPermissions(params?: PermissionQuery & { ids?: string }) {
  return request({
    url: '/admin/permissions/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入权限数据
export function importPermissions(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/permissions/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载导入模板
export function downloadPermissionTemplate() {
  return request({
    url: '/admin/permissions/template',
    method: 'get',
    responseType: 'blob'
  })
}
