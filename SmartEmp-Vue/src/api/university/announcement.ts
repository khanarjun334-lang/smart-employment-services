import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'

// ==================== 类型定义 ====================

/**
 * 公告资讯
 */
export interface Announcement {
  id?: number
  title: string
  content: string
  type: number  // 1-就业政策 2-行业动态 3-招聘会 4-就业指导
  coverImage?: string
  source?: string
  author?: string
  publisherId?: number
  publisherType?: number  // 1-管理员 2-高校
  viewCount?: number
  isTop?: number  // 0-不置顶 1-置顶
  status?: number  // 0-草稿 1-已发布 2-已下架
  publishTime?: string
  createTime?: string
  updateTime?: string
}

/**
 * 公告查询参数
 */
export interface AnnouncementQuery extends PageQuery {
  title?: string
  type?: number
  status?: number
}

/**
 * 公告类型枚举
 */
export const AnnouncementType = {
  POLICY: 1,        // 就业政策
  INDUSTRY: 2,      // 行业动态
  JOB_FAIR: 3,      // 招聘会
  GUIDANCE: 4       // 就业指导
} as const

/**
 * 公告类型选项
 */
export const AnnouncementTypeOptions = [
  { label: '就业政策', value: AnnouncementType.POLICY },
  { label: '行业动态', value: AnnouncementType.INDUSTRY },
  { label: '招聘会', value: AnnouncementType.JOB_FAIR },
  { label: '就业指导', value: AnnouncementType.GUIDANCE }
]

/**
 * 公告状态枚举
 */
export const AnnouncementStatus = {
  DRAFT: 0,         // 草稿
  PUBLISHED: 1,     // 已发布
  OFFLINE: 2        // 已下架
} as const

/**
 * 公告状态选项
 */
export const AnnouncementStatusOptions = [
  { label: '草稿', value: AnnouncementStatus.DRAFT },
  { label: '已发布', value: AnnouncementStatus.PUBLISHED },
  { label: '已下架', value: AnnouncementStatus.OFFLINE }
]

// ==================== API函数 ====================

/**
 * 获取高校发布的资讯列表
 * 注意：高校端使用此接口只能看到自己发布的资讯
 */
export function getMyAnnouncements(params: AnnouncementQuery) {
  return request<Result<PageResult<Announcement>>>({
    url: '/university/announcements',
    method: 'get',
    params
  })
}

/**
 * 获取资讯详情
 */
export function getAnnouncementDetail(id: number) {
  return request<Result<Announcement>>({
    url: `/university/announcements/${id}`,
    method: 'get'
  })
}

/**
 * 创建资讯
 */
export function createAnnouncement(data: Announcement) {
  return request<Result<void>>({
    url: '/university/announcements',
    method: 'post',
    data
  })
}

/**
 * 更新资讯
 */
export function updateAnnouncement(id: number, data: Announcement) {
  return request<Result<void>>({
    url: `/university/announcements/${id}`,
    method: 'put',
    data
  })
}

/**
 * 更新资讯状态（发布/下架）
 */
export function updateAnnouncementStatus(id: number, status: number) {
  return request<Result<void>>({
    url: `/university/announcements/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 删除资讯
 */
export function deleteAnnouncement(id: number) {
  return request<Result<void>>({
    url: `/university/announcements/${id}`,
    method: 'delete'
  })
}
