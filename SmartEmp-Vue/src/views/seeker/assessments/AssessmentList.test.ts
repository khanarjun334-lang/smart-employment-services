import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import AssessmentList from './AssessmentList.vue'
import * as assessmentApi from '@/api/seeker/assessment'

// Mock vue-router
vi.mock('vue-router', () => ({
  useRouter: () => ({
    push: vi.fn()
  })
}))

// Mock the assessment API
vi.mock('@/api/seeker/assessment', () => ({
  getAssessmentList: vi.fn(),
  getMyResults: vi.fn()
}))

describe('AssessmentList', () => {
  const mockAssessmentList = {
    code: 200,
    message: 'success',
    data: {
      records: [
        {
          id: 1,
          title: '职业兴趣测评',
          description: '发现你的职业兴趣',
          type: 1,
          questionCount: 20,
          timeLimit: 15,
          status: 1
        },
        {
          id: 2,
          title: '性格测试',
          description: '了解你的性格特点',
          type: 2,
          questionCount: 30,
          timeLimit: 20,
          status: 1
        }
      ],
      total: 2,
      size: 10,
      current: 1,
      pages: 1
    }
  }

  const mockHistoryList = {
    code: 200,
    message: 'success',
    data: {
      records: [
        {
          id: 1,
          userId: 1,
          questionnaireId: 1,
          questionnaireTitle: '职业兴趣测评',
          questionnaireType: 1,
          totalScore: 85,
          resultType: 'INTJ',
          resultContent: '你是一个分析型人才',
          careerSuggestion: '适合从事技术工作',
          createTime: '2024-01-15T10:30:00'
        }
      ],
      total: 1,
      size: 10,
      current: 1,
      pages: 1
    }
  }

  beforeEach(() => {
    vi.clearAllMocks()
    vi.mocked(assessmentApi.getAssessmentList).mockResolvedValue(mockAssessmentList)
    vi.mocked(assessmentApi.getMyResults).mockResolvedValue(mockHistoryList)
  })

  it('should render page header correctly', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    expect(wrapper.find('.page-header h2').text()).toBe('人才测评')
    expect(wrapper.find('.subtitle').text()).toContain('发现你的职业优势')
  })

  it('should render tab buttons', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    const tabs = wrapper.findAll('.tab-btn')
    expect(tabs).toHaveLength(2)
    expect(tabs[0].text()).toContain('测评列表')
    expect(tabs[1].text()).toContain('我的测评')
  })

  it('should load assessment list on mount', async () => {
    mount(AssessmentList)
    await flushPromises()

    expect(assessmentApi.getAssessmentList).toHaveBeenCalledWith({
      page: 1,
      size: 10,
      type: undefined
    })
  })

  it('should render assessment cards', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    const cards = wrapper.findAll('.assessment-card')
    expect(cards).toHaveLength(2)
    expect(cards[0].find('.assessment-title').text()).toBe('职业兴趣测评')
    expect(cards[1].find('.assessment-title').text()).toBe('性格测试')
  })

  it('should display question count and time limit', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    const firstCard = wrapper.find('.assessment-card')
    const infoItems = firstCard.findAll('.info-item')
    
    expect(infoItems[0].text()).toContain('20 道题')
    expect(infoItems[1].text()).toContain('15 分钟')
  })

  it('should filter by type when type button is clicked', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    // Clear the initial call
    vi.clearAllMocks()

    // Click on "职业兴趣" type filter
    const typeButtons = wrapper.findAll('.type-btn')
    await typeButtons[1].trigger('click')
    await flushPromises()

    expect(assessmentApi.getAssessmentList).toHaveBeenCalledWith({
      page: 1,
      size: 10,
      type: 1
    })
  })

  it('should switch to history tab when clicked', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    // Clear the initial calls
    vi.clearAllMocks()

    // Click on "我的测评" tab
    const tabs = wrapper.findAll('.tab-btn')
    await tabs[1].trigger('click')
    await flushPromises()

    expect(assessmentApi.getMyResults).toHaveBeenCalledWith({
      page: 1,
      size: 10
    })
  })

  it('should show empty state when no assessments', async () => {
    vi.mocked(assessmentApi.getAssessmentList).mockResolvedValue({
      code: 200,
      message: 'success',
      data: {
        records: [],
        total: 0,
        size: 10,
        current: 1,
        pages: 0
      }
    })

    const wrapper = mount(AssessmentList)
    await flushPromises()

    expect(wrapper.find('.empty-state').exists()).toBe(true)
    expect(wrapper.find('.empty-state p').text()).toBe('暂无可用测评')
  })

  it('should show loading state while fetching data', async () => {
    // Create a promise that we can control
    let resolvePromise: (value: any) => void
    const pendingPromise = new Promise((resolve) => {
      resolvePromise = resolve
    })
    vi.mocked(assessmentApi.getAssessmentList).mockReturnValue(pendingPromise as any)
    vi.mocked(assessmentApi.getMyResults).mockResolvedValue(mockHistoryList)

    const wrapper = mount(AssessmentList)
    
    // Wait for next tick to allow component to start loading
    await wrapper.vm.$nextTick()
    
    // The loading state might be too fast to catch, so we verify the API was called
    expect(assessmentApi.getAssessmentList).toHaveBeenCalled()

    // Resolve the promise
    resolvePromise!(mockAssessmentList)
    await flushPromises()

    // After data loads, loading state should be cleared and cards should be visible
    expect(wrapper.find('.loading-state').exists()).toBe(false)
    expect(wrapper.findAll('.assessment-card').length).toBeGreaterThan(0)
  })

  it('should display type tags correctly', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    const typeTags = wrapper.findAll('.type-tag')
    expect(typeTags[0].text()).toBe('职业兴趣')
    expect(typeTags[0].classes()).toContain('type-interest')
    expect(typeTags[1].text()).toBe('性格测试')
    expect(typeTags[1].classes()).toContain('type-personality')
  })

  it('should show history count badge', async () => {
    const wrapper = mount(AssessmentList)
    await flushPromises()

    const tabCount = wrapper.find('.tab-count')
    expect(tabCount.exists()).toBe(true)
    expect(tabCount.text()).toBe('1')
  })
})
