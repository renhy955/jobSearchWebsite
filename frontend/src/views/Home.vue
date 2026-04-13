<template>
  <div class="home">
    <section class="hero">
      <div class="container">
        <div class="hero-content">
          <h1>发现您的理想工作</h1>
          <p>连接优秀人才与卓越企业，开启您的职业新篇章</p>
          <div class="search-box">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索职位、公司或关键词"
              size="large"
              class="search-input"
            >
              <template #append>
                <el-button type="primary" @click="searchJobs">搜索</el-button>
              </template>
            </el-input>
          </div>
          <div class="stats">
            <div class="stat-item">
              <span class="number">10,000+</span>
              <span class="label">活跃职位</span>
            </div>
            <div class="stat-item">
              <span class="number">5,000+</span>
              <span class="label">合作企业</span>
            </div>
            <div class="stat-item">
              <span class="number">50,000+</span>
              <span class="label">求职者</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="featured-jobs">
      <div class="container">
        <h2 class="section-title">热门职位</h2>
        <div class="jobs-grid">
          <div v-for="job in featuredJobs" :key="job.id" class="job-card" @click="viewJob(job.id)">
            <h3>{{ job.title }}</h3>
            <div class="company-info">
              <span class="location">{{ job.location }}</span>
              <span class="job-type">{{ formatJobType(job.jobType) }}</span>
            </div>
            <p class="salary">{{ job.salaryMin }}k - {{ job.salaryMax }}k</p>
            <div class="footer">
              <span>{{ formatDate(job.createdAt) }}</span>
            </div>
          </div>
        </div>
        <div class="text-center mt-20">
          <el-button type="primary" size="large" @click="$router.push('/jobs')">查看全部职位</el-button>
        </div>
      </div>
    </section>

    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <h2>准备好开始您的职业之旅了吗？</h2>
          <div class="cta-buttons">
            <el-button size="large" type="primary" @click="$router.push('/jobs')">立即求职</el-button>
            <el-button size="large" @click="$router.push('/register')">创建账号</el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import jobsApi from '@/api/jobs'

const router = useRouter()
const searchKeyword = ref('')
const featuredJobs = ref([])

const loadFeaturedJobs = async () => {
  try {
    const response = await jobsApi.getAll({ page: 0, size: 6 })
    featuredJobs.value = response.data.content
  } catch (error) {
    console.error('Failed to load jobs:', error)
    featuredJobs.value = mockJobs
  }
}

const mockJobs = [
  { id: 1, title: '高级前端开发工程师', location: '北京', jobType: 'FULL_TIME', salaryMin: 25, salaryMax: 40, createdAt: '2024-01-15' },
  { id: 2, title: 'Java后端开发工程师', location: '上海', jobType: 'FULL_TIME', salaryMin: 20, salaryMax: 35, createdAt: '2024-01-14' },
  { id: 3, title: '产品经理', location: '深圳', jobType: 'FULL_TIME', salaryMin: 30, salaryMax: 50, createdAt: '2024-01-13' },
  { id: 4, title: 'UI/UX设计师', location: '杭州', jobType: 'FULL_TIME', salaryMin: 15, salaryMax: 25, createdAt: '2024-01-12' },
  { id: 5, title: '数据分析师', location: '北京', jobType: 'FULL_TIME', salaryMin: 18, salaryMax: 30, createdAt: '2024-01-11' },
  { id: 6, title: '运维工程师', location: '广州', jobType: 'FULL_TIME', salaryMin: 15, salaryMax: 25, createdAt: '2024-01-10' }
]

const searchJobs = () => {
  router.push({ path: '/jobs', query: { keyword: searchKeyword.value } })
}

const viewJob = (id) => {
  router.push(`/jobs/${id}`)
}

const formatJobType = (type) => {
  const types = { FULL_TIME: '全职', PART_TIME: '兼职', CONTRACT: '合同', INTERNSHIP: '实习', REMOTE: '远程' }
  return types[type] || type
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadFeaturedJobs()
})
</script>

<style scoped>
.hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 80px 0;
  text-align: center;
}

.hero-content h1 {
  font-size: 48px;
  margin-bottom: 20px;
}

.hero-content p {
  font-size: 18px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.search-box {
  max-width: 600px;
  margin: 0 auto 40px;
}

.stats {
  display: flex;
  justify-content: center;
  gap: 60px;
}

.stat-item {
  text-align: center;
}

.stat-item .number {
  display: block;
  font-size: 36px;
  font-weight: 700;
}

.stat-item .label {
  opacity: 0.9;
}

.featured-jobs {
  padding: 60px 0;
}

.jobs-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.job-card {
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.job-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.job-card h3 {
  font-size: 18px;
  margin-bottom: 12px;
  color: #303133;
}

.company-info {
  display: flex;
  gap: 15px;
  margin-bottom: 12px;
  color: #909399;
  font-size: 14px;
}

.salary {
  color: #67c23a;
  font-weight: 600;
  font-size: 16px;
}

.job-card .footer {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  color: #909399;
  font-size: 14px;
}

.cta-section {
  background: #f5f7fa;
  padding: 60px 0;
}

.cta-content {
  text-align: center;
}

.cta-content h2 {
  font-size: 32px;
  margin-bottom: 30px;
}

.cta-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
}

@media (max-width: 768px) {
  .jobs-grid {
    grid-template-columns: 1fr;
  }
  
  .stats {
    flex-direction: column;
    gap: 20px;
  }
}
</style>
