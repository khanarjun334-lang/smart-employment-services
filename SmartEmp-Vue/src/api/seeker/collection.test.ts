import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'
import {
  collectJob,
  uncollectJob,
  getMyCollections,
  checkCollected
} from './collection'

// Mock the request module
vi.mock('@/utils/request', () => ({
  default: vi.fn()
}))

describe('Collection API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('collectJob', () => {
    it('should call request with correct job id', async () => {
      const mockResponse = { code: 200, data: 'success' }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await collectJob(123)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/jobs/123/collect',
        method: 'post'
      })
    })
  })

  describe('uncollectJob', () => {
    it('should call request with correct job id and delete method', async () => {
      const mockResponse = { code: 200, data: 'success' }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await uncollectJob(123)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/jobs/123/collect',
        method: 'delete'
      })
    })
  })

  describe('getMyCollections', () => {
    it('should call request with pagination parameters', async () => {
      const mockResponse = {
        code: 200,
        data: {
          records: [],
          total: 0,
          size: 10,
          current: 1,
          pages: 0
        }
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      const params = { page: 1, size: 10 }
      await getMyCollections(params)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/jobs/collections',
        method: 'get',
        params
      })
    })
  })

  describe('checkCollected', () => {
    it('should call request with correct job id', async () => {
      const mockResponse = { code: 200, data: true }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await checkCollected(123)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/jobs/123/collected',
        method: 'get'
      })
    })
  })
})
