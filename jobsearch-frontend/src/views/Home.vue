<template>
  <div class="home">
    <NavBar />
    
    <!-- Hero Section -->
    <section class="hero">
      <div class="hero-content">
        <h1>发现你的理想工作</h1>
        <p>连接优秀人才与优质企业，开启职业新篇章</p>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索职位、公司"
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
        <div class="hot-keywords">
          <span>热门搜索：</span>
          <el-tag
            v-for="keyword in hotKeywords"
            :key="keyword"
            class="keyword-tag"
            @click="searchKeyword = keyword; handleSearch()"
          >
            {{ keyword }}
          </el-tag>
        </div>
      </div>
    </section>

    <!-- Stats Section -->
    <section class="stats">
      <div class="stats-container">
        <div class="stat-item">
          <el-icon size="48" color="#409EFF"><OfficeBuilding /></el-icon>
          <div class="stat-number">10,000+</div>
          <div class="stat-label">入驻企业</div>
        </div>
        <div class="stat-item">
          <el-icon size="48" color="#67C23A"><Document /></el-icon>
          <div class="stat-number">50,000+</div>
          <div class="stat-label">在招职位</div>
        </div>
        <div class="stat-item">
          <el-icon size="48" color="#E6A23C"><User /></el-icon>
          <div class="stat-number">100,000+</div>
          <div class="stat-label">求职者</div>
        </div>
        <div class="stat-item">
          <el-icon size="48" color="#F56C6C"><CircleCheck /></el-icon>
          <div class="stat-number">20,000+</div>
          <div class="stat-label">成功入职</div>
        </div>
      </div>
    </section>

    <!-- Latest Jobs Section -->
    <section class="section">
      <div class="section-container">
        <div class="section-header">
          <h2>最新职位</h2>
          <router-link to="/jobs" class="view-more">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" v-for="job in latestJobs" :key="job.id">
            <JobCard :job="job" />
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- Hot Jobs Section -->
    <section class="section bg-gray">
      <div class="section-container">
        <div class="section-header">
          <h2>热门职位</h2>
          <router-link to="/jobs" class="view-more">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" v-for="job in hotJobs" :key="job.id">
            <JobCard :job="job" />
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- Industries Section -->
    <section class="section">
      <div class="section-container">
        <div class="section-header">
          <h2>热门行业</h2>
        </div>
        <el-row :gutter="20">
          <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="industry in industries" :key="industry.name">
            <div class="industry-card" @click="searchByIndustry(industry.name)">
              <el-icon size="32" :color="industry.color">
                <component :is="industry.icon" />
              </el-icon>
              <div class="industry-name">{{ industry.name }}</div>
              <div class="industry-count">{{ industry.count }}个职位</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import JobCard from '@/components/JobCard.vue'
import { getLatestJobs, getHotJobs } from '@/api/jobs'

const router = useRouter()
const searchKeyword = ref('')
const latestJobs = ref([])
const hotJobs = ref([])

const hotKeywords = ['Java开发', '前端工程师', '产品经理', 'UI设计', '数据分析', '运营']

const industries = [
  { name: '互联网', icon: 'Monitor', color: '#409EFF', count: '12,580' },
  { name: '金融', icon: 'Money', color: '#67C23A', count: '8,320' },
  { name: '教育', icon: 'Reading', color: '#E6A23C', count: '5,680' },
  { name: '医疗', icon: 'FirstAidKit', color: '#F56C6C', count: '4,520' },
  { name: '制造', icon: 'SetUp', color: '#909399', count: '6,890' },
  { name: '房地产', icon: 'OfficeBuilding', color: '#409EFF', count: '3,450' }
]

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/jobs',
      query: { keyword: searchKeyword.value }
    })
  }
}

const searchByIndustry = (industry) => {
  router.push({
    path: '/jobs',
    query: { industry }
  })
}

const fetchJobs = async () => {
  try {
    const [latestRes, hotRes] = await Promise.all([
      getLatestJobs(6),
      getHotJobs(6)
    ])
    latestJobs.value = latestRes.data
    hotJobs.value = hotRes.data
  } catch (error) {
    console.error('获取职位列表失败:', error)
  }
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.home {
  padding-top: 60px;
}

.hero {
  background: linear-gradient(135deg, #409EFF 0%, #36cfc9 100%);
  padding: 80px 20px;
  text-align: center;
  color: #fff;
}

.hero-content h1 {
  font-size: 48px;
  margin-bottom: 20px;
  font-weight: 600;
}

.hero-content p {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.search-box {
  max-width: 600px;
  margin: 0 auto 30px;
}

.search-box :deep(.el-input__wrapper) {
  padding: 4px;
}

.search-box :deep(.el-input__inner) {
  height: 50px;
  font-size: 16px;
}

.hot-keywords {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}

.keyword-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.keyword-tag:hover {
  transform: translateY(-2px);
}

.stats {
  background: #fff;
  padding: 60px 20px;
  border-bottom: 1px solid #ebeef5;
}

.stats-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin: 15px 0 5px;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

.section {
  padding: 60px 20px;
}

.bg-gray {
  background: #f5f7fa;
}

.section-container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-header h2 {
  font-size: 28px;
  color: #303133;
}

.view-more {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #409EFF;
  text-decoration: none;
  font-size: 14px;
}

.view-more:hover {
  color: #66b1ff;
}

.industry-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.industry-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.industry-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-top: 15px;
  margin-bottom: 5px;
}

.industry-count {
  font-size: 13px;
  color: #909399;
}

@media (max-width: 768px) {
  .hero-content h1 {
    font-size: 32px;
  }
  
  .stats-container {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
