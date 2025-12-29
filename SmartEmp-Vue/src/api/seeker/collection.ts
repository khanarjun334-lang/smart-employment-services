import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { JobPosition } from '@/types/business'

// ==================== 类型定义 ====================

/**
 * 职位收藏
 */
export interface JobCollection {
  id: number
  userId: number
  jobId: number
  createTime: string
  job?: JobPosition  // 关联的职位信息
}

/**
 * 收藏的职位（带收藏信息）
 */
export interface CollectedJobPosition extends JobPosition {
  collectTime?: string  // 收藏时间
  isExpired?: boolean   // 职位是否已过期/下架
}

// ==================== API函数 ====================

/**
 * 收藏职位
 */
export function collectJob(jobId: number) {
  return request<Result<string>>({
    url: `/seeker/jobs/${jobId}/collect`,
    method: 'post'
  })
}

/**
 * 取消收藏
 */
export function uncollectJob(jobId: number) {
  return request<Result<string>>({
    url: `/seeker/jobs/${jobId}/collect`,
    method: 'delete'
  })
}

/**
 * 获取我的收藏列表
 */
export function getMyCollections(params: PageQuery) {
  return request<Result<PageResult<JobPosition>>>({
    url: '/seeker/jobs/collections',
    method: 'get',
    params
  })
}

/**
 * 检查职位是否已收藏
 * 注意：此功能可能需要后端支持，如果后端未实现，可在职位详情中返回收藏状态
 */
export function checkCollected(jobId: number) {
  return request<Result<boolean>>({
    url: `/seeker/jobs/${jobId}/collected`,
    method: 'get'
  })
}
