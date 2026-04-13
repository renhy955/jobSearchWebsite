import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import JobCard from '@/components/JobCard.vue'

const mockJob = {
  id: 1,
  title: 'Java Developer',
  company: {
    id: 1,
    name: 'Test Company',
    logo: null
  },
  location: 'Beijing',
  jobType: '全职',
  salaryRange: '20k-30k',
  experienceLevel: '3-5年',
  status: 'ACTIVE',
  isFeatured: true,
  isUrgent: false,
  viewsCount: 100,
  applicationsCount: 10,
  createdAt: '2024-01-01T00:00:00'
}

describe('JobCard', () => {
  let router

  beforeEach(() => {
    router = createRouter({
      history: createWebHistory(),
      routes: [
        { path: '/jobs/:id', name: 'JobDetail', component: { template: '<div></div>' } }
      ]
    })
  })

  it('renders job information correctly', async () => {
    const wrapper = mount(JobCard, {
      props: { job: mockJob },
      global: {
        plugins: [router]
      }
    })

    await router.isReady()

    expect(wrapper.text()).toContain('Java Developer')
    expect(wrapper.text()).toContain('Test Company')
    expect(wrapper.text()).toContain('Beijing')
    expect(wrapper.text()).toContain('全职')
    expect(wrapper.text()).toContain('20k-30k')
  })

  it('shows featured badge when job is featured', async () => {
    const wrapper = mount(JobCard, {
      props: { job: mockJob },
      global: {
        plugins: [router]
      }
    })

    await router.isReady()

    expect(wrapper.text()).toContain('推荐')
  })

  it('shows urgent badge when job is urgent', async () => {
    const urgentJob = { ...mockJob, isFeatured: false, isUrgent: true }
    
    const wrapper = mount(JobCard, {
      props: { job: urgentJob },
      global: {
        plugins: [router]
      }
    })

    await router.isReady()

    expect(wrapper.text()).toContain('急聘')
  })

  it('navigates to job detail on click', async () => {
    const push = vi.spyOn(router, 'push')

    const wrapper = mount(JobCard, {
      props: { job: mockJob },
      global: {
        plugins: [router]
      }
    })

    await router.isReady()

    await wrapper.find('.job-card').trigger('click')

    expect(push).toHaveBeenCalledWith('/jobs/1')
  })
})
