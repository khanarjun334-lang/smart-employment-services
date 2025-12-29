import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'
import axios from 'axios'
import {
  getStatisticsOverview,
  getApplicationTrend,
  getPositionStats,
  getStatusDistribution
} from './statistics'

// Mock the request module
vi.mock('@/utils/request', () => ({
  default: vi.fn()
}))

// Mock axios
vi.mock('axios', () => ({
  default: {
    get: vi.fn()
  }
}))

describe('Statistics API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    // Mock localStorage
    vi.spyOn(Storage.prototype, 'getItem').mockReturnValue('test-token')
  })

  describe('getStatisticsOverview', () => {
    it('should call axios with correct endpoint and headers', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: {
            totalJobs: 10,
            activeJobs: 5,
            closedJobs: 5,
            totalApplications: 100,
            pendingApplications: 20,
            passedApplications: 50,
            rejectedApplications: 30,
            todayApplications: 5,
            weekApplications: 25,
            monthApplications: 80
          }
        }
      }
      vi.mocked(axios.get).mockResolvedValue(mockResponse)

      const result = await getStatisticsOverview()

      expect(axios.get).toHaveBeenCalledWith(
        'http://localhost:8080/api/company/statistics/overview',
        expect.objectContaining({
          headers: expect.objectContaining({
            Authorization: 'Bearer test-token'
          })
        })
      )
      expect(result.code).toBe(200)
    })

    it('should return error response when company not verified', async () => {
      const mockError = {
        response: {
          data: {
            code: 500,
            message: '企业信息不存在'
          }
        }
      }
      vi.mocked(axios.get).mockRejectedValue(mockError)

      const result = await getStatisticsOverview()

      expect(result.code).toBe(500)
      expect(result.message).toBe('企业信息不存在')
    })
  })

  describe('getApplicationTrend', () => {
    it('should call request with default days parameter', async () => {
      const mockResponse = {
        code: 200,
        data: [
          { date: '2024-01-01', count: 10 },
          { date: '2024-01-02', count: 15 }
        ]
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getApplicationTrend()

      expect(request).toHaveBeenCalledWith({
        url: '/company/statistics/trend',
        method: 'get',
        params: { days: 30 }
      })
    })

    it('should call request with custom days parameter', async () => {
      const mockResponse = { code: 200, data: [] }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getApplicationTrend(7)

      expect(request).toHaveBeenCalledWith({
        url: '/company/statistics/trend',
        method: 'get',
        params: { days: 7 }
      })
    })
  })

  describe('getPositionStats', () => {
    it('should call request with correct endpoint', async () => {
      const mockResponse = {
        code: 200,
        data: [
          { positionId: 1, title: 'Developer', viewCount: 100, applyCount: 20 }
        ]
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getPositionStats()

      expect(request).toHaveBeenCalledWith({
        url: '/company/statistics/positions',
        method: 'get'
      })
    })
  })

  describe('getStatusDistribution', () => {
    it('should call request with correct endpoint', async () => {
      const mockResponse = {
        code: 200,
        data: [
          { status: 0, statusName: 'Pending', count: 20, percentage: 20 },
          { status: 1, statusName: 'Passed', count: 50, percentage: 50 }
        ]
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getStatusDistribution()

      expect(request).toHaveBeenCalledWith({
        url: '/company/statistics/status-distribution',
        method: 'get'
      })
    })
  })
})
