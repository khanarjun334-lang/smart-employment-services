import request from '@/utils/request'
import axios from 'axios'
import type { Result } from '@/types/common'

// ==================== 类型定义 ====================

/**
 * 企业统计数据
 */
export interface CompanyStatistics {
  /** 发布职位总数 */
  totalJobs: number
  /** 招聘中职位数 */
  activeJobs: number
  /** 已关闭职位数 */
  closedJobs: number
  /** 收到投递总数 */
  totalApplications: number
  /** 待处理投递数 */
  pendingApplications: number
  /** 已通过投递数 */
  passedApplications: number
  /** 已拒绝投递数 */
  rejectedApplications: number
  /** 今日新增投递 */
  todayApplications: number
  /** 本周新增投递 */
  weekApplications: number
  /** 本月新增投递 */
  monthApplications: number
}

/**
 * 投递趋势数据
 */
export interface TrendData {
  date: string
  count: number
}

/**
 * 职位统计数据
 */
export interface PositionStat {
  positionId: number
  title: string
  viewCount: number
  applyCount: number
}

/**
 * 状态分布数据
 */
export interface StatusDistribution {
  status: number
  statusName: string
  count: number
  percentage: number
}

/**
 * 完整统计数据（包含图表数据）
 */
export interface CompanyStatisticsDetail extends CompanyStatistics {
  /** 投递趋势（近30天） */
  applicationTrend?: TrendData[]
  /** 各职位统计 */
  positionStats?: PositionStat[]
  /** 简历状态分布 */
  statusDistribution?: StatusDistribution[]
}

// ==================== API函数 ====================

/**
 * 获取企业统计概览（静默模式，不显示全局错误提示）
 * 用于检测企业是否已认证
 */
export async function getStatisticsOverview(): Promise<Result<CompanyStatistics>> {
  const token = localStorage.getItem('token')
  try {
    const response = await axios.get<Result<CompanyStatistics>>(
      'http://localhost:8080/api/company/statistics/overview',
      {
        headers: {
          Authorization: token ? `Bearer ${token}` : '',
          'Content-Type': 'application/json'
        }
      }
    )
    return response.data
  } catch (error: any) {
    // 返回错误响应而不是抛出异常
    if (error.response?.data) {
      return error.response.data
    }
    return {
      code: 500,
      message: error.message || '请求失败',
      data: null as any
    }
  }
}

/**
 * 获取投递趋势数据
 * 注意：如果后端未单独实现此接口，可能需要从overview中获取
 */
export function getApplicationTrend(days: number = 30) {
  return request<Result<TrendData[]>>({
    url: '/company/statistics/trend',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取各职位统计数据
 * 注意：如果后端未单独实现此接口，可能需要从overview中获取
 */
export function getPositionStats() {
  return request<Result<PositionStat[]>>({
    url: '/company/statistics/positions',
    method: 'get'
  })
}

/**
 * 获取简历状态分布
 * 注意：如果后端未单独实现此接口，可能需要从overview中获取
 */
export function getStatusDistribution() {
  return request<Result<StatusDistribution[]>>({
    url: '/company/statistics/status-distribution',
    method: 'get'
  })
}
