import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'
import {
  getMyAnnouncements,
  getAnnouncementDetail,
  createAnnouncement,
  updateAnnouncement,
  updateAnnouncementStatus,
  deleteAnnouncement,
  type AnnouncementQuery,
  type Announcement
} from './announcement'

// Mock the request module
vi.mock('@/utils/request', () => ({
  default: vi.fn()
}))

describe('Announcement API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getMyAnnouncements', () => {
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

      const params: AnnouncementQuery = { page: 1, size: 10 }
      await getMyAnnouncements(params)

      expect(request).toHaveBeenCalledWith({
        url: '/university/announcements',
        method: 'get',
        params
      })
    })

    it('should handle filter parameters', async () => {
      const mockResponse = { code: 200, data: { records: [], total: 0 } }
      vi.mocked(request).mockResolvedValue(mockResponse)

      const params: AnnouncementQuery = { page: 1, size: 10, type: 1, status: 1 }
      await getMyAnnouncements(params)

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          params: expect.objectContaining({ type: 1, status: 1 })
        })
      )
    })
  })

  describe('getAnnouncementDetail', () => {
    it('should call request with correct id', async () => {
      const mockResponse = {
        code: 200,
        data: {
          id: 1,
          title: 'Test Announcement',
          content: 'Test content'
        }
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getAnnouncementDetail(1)

      expect(request).toHaveBeenCalledWith({
        url: '/university/announcements/1',
        method: 'get'
      })
    })
  })

  describe('createAnnouncement', () => {
    it('should call request with announcement data', async () => {
      const mockResponse = { code: 200, data: null }
      vi.mocked(request).mockResolvedValue(mockResponse)

      const announcement: Announcement = {
        title: 'New Announcement',
        content: 'Announcement content',
        type: 1
      }

      await createAnnouncement(announcement)

      expect(request).toHaveBeenCalledWith({
        url: '/university/announcements',
        method: 'post',
        data: announcement
      })
    })
  })

  describe('updateAnnouncement', () => {
    it('should call request with id and updated data', async () => {
      const mockResponse = { code: 200, data: null }
      vi.mocked(request).mockResolvedValue(mockResponse)

      const announcement: Announcement = {
        id: 1,
        title: 'Updated Announcement',
        content: 'Updated content',
        type: 2
      }

      await updateAnnouncement(1, announcement)

      expect(request).toHaveBeenCalledWith({
        url: '/university/announcements/1',
        method: 'put',
        data: announcement
      })
    })
  })

  describe('updateAnnouncementStatus', () => {
    it('should call request with id and status', async () => {
      const mockResponse = { code: 200, data: null }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await updateAnnouncementStatus(1, 2)

      expect(request).toHaveBeenCalledWith({
        url: '/university/announcements/1/status',
        method: 'put',
        data: { status: 2 }
      })
    })
  })

  describe('deleteAnnouncement', () => {
    it('should call request with correct id', async () => {
      const mockResponse = { code: 200, data: null }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await deleteAnnouncement(1)

      expect(request).toHaveBeenCalledWith({
        url: '/university/announcements/1',
        method: 'delete'
      })
    })
  })
})
