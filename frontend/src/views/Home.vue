<template>
  <div class="home">
    <section class="hero">
      <div class="container">
        <h1>找到理想工作</h1>
        <p>探索数千个优质职位，开启职业新篇章</p>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索职位、公司或关键词"
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" @click="handleSearch">
            搜索职位
          </el-button>
        </div>
        <div class="quick-filters">
          <el-tag
            v-for="location in popularLocations"
            :key="location"
            @click="searchByLocation(location)"
            class="filter-tag"
          >
            {{ location }}
          </el-tag>
        </div>
      </div>
    </section>
    
    <section class="featured-jobs section">
      <div class="container">
        <div class="section-header">
          <h2>推荐职位</h2>
          <router-link to="/jobs" class="view-all">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        <div class="job-grid" v-loading="loading">
          <job-card
            v-for="job in featuredJobs"
            :key="job.id"
            :job="job"
          />
        </div>
      </div>
    </section>
    
    <section class="categories section">
      <div class="container">
        <h2>热门行业</h2>
        <div class="category-grid">
          <div
            v-for="category in categories"
            :key="category.id"
            class="category-card"
            @click="searchByCategory(category)"
          >
            <el-icon size="32"><component :is="getCategoryIcon(category.icon)" /></el-icon>
            <h3>{{ category.name }}</h3>
            <p>{{ category.description }}</p>
          </div>
        </div>
      </div>
    </section>
    
    <section class="stats section">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-number">10,000+</div>
            <div class="stat-label">活跃职位</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">5,000+</div>
            <div class="stat-label">优质企业</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">100,000+</div>
            <div class="stat-label">注册用户</div>
          </div>
          <div class="stat-item">
            <div class="stat-number">50,000+</div>
            <div class="stat-label">成功入职</div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { jobApi, commonApi } from '@/api'
import JobCard from '@/components/JobCard.vue'

const router = useRouter()

const searchKeyword = ref('')
const loading = ref(false)
const featuredJobs = ref([])
const categories = ref([])
const popularLocations = ref(['北京', '上海', '深圳', '杭州', '广州'])

const handleSearch = () => {
  router.push({
    path: '/jobs',
    query: { keyword: searchKeyword.value }
  })
}

const searchByLocation = (location) => {
  router.push({
    path: '/jobs',
    query: { location }
  })
}

const searchByCategory = (category) => {
  router.push({
    path: '/jobs',
    query: { categoryId: category.id }
  })
}

const getCategoryIcon = (icon) => {
  const icons = {
    code: 'Monitor',
    design: 'Picture',
    marketing: 'TrendCharts',
    operation: 'Operation',
    sales: 'Goods',
    hr: 'UserFilled',
    finance: 'Wallet',
    admin: 'OfficeBuilding'
  }
  return icons[icon] || 'Document'
}

onMounted(async () => {
  loading.value = true
  try {
    const [jobsRes, categoriesRes] = await Promise.all([
      jobApi.getFeatured(),
      commonApi.getAllCategories()
    ])
    featuredJobs.value = jobsRes.data?.slice(0, 8) || []
    categories.value = categoriesRes.data || []
  } catch (error) {
    console.error('Failed to load data:', error)
  } finally {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
.home {
  .hero {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    padding: 80px 0;
    text-align: center;
    
    h1 {
      font-size: 48px;
      margin-bottom: 16px;
    }
    
    p {
      font-size: 18px;
      opacity: 0.9;
      margin-bottom: 32px;
    }
    
    .search-box {
      display: flex;
      gap: 12px;
      max-width: 600px;
      margin: 0 auto 24px;
      
      :deep(.el-input__wrapper) {
        background: #fff;
        border-radius: 8px;
      }
      
      .el-button {
        padding: 0 32px;
      }
    }
    
    .quick-filters {
      display: flex;
      justify-content: center;
      gap: 12px;
      flex-wrap: wrap;
      
      .filter-tag {
        cursor: pointer;
        background: rgba(255, 255, 255, 0.2);
        border: none;
        color: #fff;
        
        &:hover {
          background: rgba(255, 255, 255, 0.3);
        }
      }
    }
  }
  
  .section {
    padding: 60px 0;
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
      
      h2 {
        font-size: 24px;
        color: var(--text-primary);
      }
      
      .view-all {
        display: flex;
        align-items: center;
        gap: 4px;
        color: var(--primary-color);
        font-size: 14px;
      }
    }
  }
  
  .job-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 20px;
  }
  
  .categories {
    background: #fff;
    
    h2 {
      text-align: center;
      margin-bottom: 32px;
      font-size: 24px;
    }
    
    .category-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
      
      .category-card {
        background: #f5f7fa;
        border-radius: 12px;
        padding: 24px;
        text-align: center;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          background: var(--primary-color);
          color: #fff;
          transform: translateY(-4px);
          
          p {
            color: rgba(255, 255, 255, 0.8);
          }
        }
        
        .el-icon {
          color: var(--primary-color);
          margin-bottom: 12px;
        }
        
        h3 {
          font-size: 16px;
          margin-bottom: 8px;
        }
        
        p {
          font-size: 13px;
          color: var(--text-secondary);
          margin: 0;
        }
      }
    }
  }
  
  .stats {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 40px;
      text-align: center;
      
      .stat-item {
        .stat-number {
          font-size: 36px;
          font-weight: 600;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          opacity: 0.8;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .home {
    .hero {
      padding: 40px 0;
      
      h1 {
        font-size: 32px;
      }
      
      .search-box {
        flex-direction: column;
      }
    }
    
    .stats .stats-grid {
      grid-template-columns: repeat(2, 1fr);
      gap: 24px;
    }
  }
}
</style>
