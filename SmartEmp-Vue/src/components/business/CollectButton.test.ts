import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import CollectButton from './CollectButton.vue'
import * as collectionApi from '@/api/seeker/collection'

// Mock the collection API
vi.mock('@/api/seeker/collection', () => ({
  collectJob: vi.fn(),
  uncollectJob: vi.fn(),
  checkCollected: vi.fn()
}))

describe('CollectButton', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('should render with uncollected state by default', () => {
    vi.mocked(collectionApi.checkCollected).mockResolvedValue({
      code: 200,
      message: 'success',
      data: false
    })

    const wrapper = mount(CollectButton, {
      props: {
        jobId: 1,
        collected: false
      }
    })

    expect(wrapper.find('.icon').text()).toBe('☆')
    expect(wrapper.find('.text').text()).toBe('收藏')
    expect(wrapper.classes()).not.toContain('collected')
  })

  it('should render with collected state when collected prop is true', () => {
    const wrapper = mount(CollectButton, {
      props: {
        jobId: 1,
        collected: true
      }
    })

    expect(wrapper.find('.icon').text()).toBe('★')
    expect(wrapper.find('.text').text()).toBe('已收藏')
    expect(wrapper.find('.collect-btn').classes()).toContain('collected')
  })

  it('should call collectJob when clicking uncollected button', async () => {
    vi.mocked(collectionApi.collectJob).mockResolvedValue({
      code: 200,
      message: 'success',
      data: 'success'
    })

    const wrapper = mount(CollectButton, {
      props: {
        jobId: 123,
        collected: false
      }
    })

    await wrapper.find('.collect-btn').trigger('click')
    await flushPromises()

    expect(collectionApi.collectJob).toHaveBeenCalledWith(123)
  })

  it('should call uncollectJob when clicking collected button', async () => {
    vi.mocked(collectionApi.uncollectJob).mockResolvedValue({
      code: 200,
      message: 'success',
      data: 'success'
    })

    const wrapper = mount(CollectButton, {
      props: {
        jobId: 123,
        collected: true
      }
    })

    await wrapper.find('.collect-btn').trigger('click')
    await flushPromises()

    expect(collectionApi.uncollectJob).toHaveBeenCalledWith(123)
  })

  it('should emit change event after successful collect', async () => {
    vi.mocked(collectionApi.collectJob).mockResolvedValue({
      code: 200,
      message: 'success',
      data: 'success'
    })

    const wrapper = mount(CollectButton, {
      props: {
        jobId: 123,
        collected: false
      }
    })

    await wrapper.find('.collect-btn').trigger('click')
    await flushPromises()

    expect(wrapper.emitted('change')).toBeTruthy()
    expect(wrapper.emitted('change')![0]).toEqual([true])
  })

  it('should emit update:collected event after successful uncollect', async () => {
    vi.mocked(collectionApi.uncollectJob).mockResolvedValue({
      code: 200,
      message: 'success',
      data: 'success'
    })

    const wrapper = mount(CollectButton, {
      props: {
        jobId: 123,
        collected: true
      }
    })

    await wrapper.find('.collect-btn').trigger('click')
    await flushPromises()

    expect(wrapper.emitted('update:collected')).toBeTruthy()
    expect(wrapper.emitted('update:collected')![0]).toEqual([false])
  })

  it('should be disabled while loading', async () => {
    // Create a promise that we can control
    let resolvePromise: (value: any) => void
    const pendingPromise = new Promise((resolve) => {
      resolvePromise = resolve
    })
    vi.mocked(collectionApi.collectJob).mockReturnValue(pendingPromise as any)

    const wrapper = mount(CollectButton, {
      props: {
        jobId: 123,
        collected: false
      }
    })

    // Trigger click
    await wrapper.find('.collect-btn').trigger('click')
    
    // Check loading state
    expect(wrapper.find('.collect-btn').classes()).toContain('loading')
    expect(wrapper.find('.collect-btn').attributes('disabled')).toBeDefined()

    // Resolve the promise
    resolvePromise!({ code: 200, message: 'success', data: 'success' })
    await flushPromises()

    // Check loading state is cleared
    expect(wrapper.find('.collect-btn').classes()).not.toContain('loading')
  })

  it('should default to uncollected state when collected prop is not passed', async () => {
    vi.mocked(collectionApi.checkCollected).mockResolvedValue({
      code: 200,
      message: 'success',
      data: false
    })

    // When collected prop is not passed, the component should default to uncollected state
    const wrapper = mount(CollectButton, {
      props: {
        jobId: 123
        // Note: collected is intentionally not passed
      }
    })

    // Wait for any async operations
    await flushPromises()
    await wrapper.vm.$nextTick()

    // Verify the component renders in uncollected state by default
    expect(wrapper.find('.icon').text()).toBe('☆')
    expect(wrapper.find('.text').text()).toBe('收藏')
  })
})
