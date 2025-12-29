import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'
import {
  getAssessmentList,
  getAssessmentDetail,
  submitAssessment,
  getMyResults,
  getResultDetail,
  type AssessmentQuery,
  type AssessmentSubmitDTO
} from './assessment'

// Mock the request module
vi.mock('@/utils/request', () => ({
  default: vi.fn()
}))

describe('Assessment API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getAssessmentList', () => {
    it('should call request with correct parameters', async () => {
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

      const params: AssessmentQuery = { page: 1, size: 10, type: 1 }
      await getAssessmentList(params)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/assessments',
        method: 'get',
        params
      })
    })

    it('should handle type filter parameter', async () => {
      const mockResponse = { code: 200, data: { records: [], total: 0 } }
      vi.mocked(request).mockResolvedValue(mockResponse)

      const params: AssessmentQuery = { page: 1, size: 10, type: 2 }
      await getAssessmentList(params)

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          params: expect.objectContaining({ type: 2 })
        })
      )
    })
  })

  describe('getAssessmentDetail', () => {
    it('should call request with correct id parameter', async () => {
      const mockResponse = {
        code: 200,
        data: {
          id: 1,
          title: 'Test Assessment',
          questions: []
        }
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getAssessmentDetail(1)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/assessments/1',
        method: 'get'
      })
    })
  })

  describe('submitAssessment', () => {
    it('should call request with correct data', async () => {
      const mockResponse = {
        code: 200,
        data: {
          id: 1,
          totalScore: 85,
          resultContent: 'Test result'
        }
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      const submitData: AssessmentSubmitDTO = {
        questionnaireId: 1,
        answers: [
          { questionId: 1, answer: 'A' },
          { questionId: 2, answer: 'B' }
        ],
        completeTime: 300
      }

      await submitAssessment(1, submitData)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/assessments/1/submit',
        method: 'post',
        data: submitData
      })
    })
  })

  describe('getMyResults', () => {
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
      await getMyResults(params)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/assessments/results',
        method: 'get',
        params
      })
    })
  })

  describe('getResultDetail', () => {
    it('should call request with correct result id', async () => {
      const mockResponse = {
        code: 200,
        data: {
          id: 1,
          totalScore: 85,
          resultContent: 'Test result',
          careerSuggestion: 'Career suggestion'
        }
      }
      vi.mocked(request).mockResolvedValue(mockResponse)

      await getResultDetail(1)

      expect(request).toHaveBeenCalledWith({
        url: '/seeker/assessments/results/1',
        method: 'get'
      })
    })
  })
})
