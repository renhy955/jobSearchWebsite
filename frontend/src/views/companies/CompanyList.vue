<template>
  <div class="company-list-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>公司列表</h1>
      </div>
      
      <div class="search-section card">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索公司名称"
          clearable
          @keyup.enter="handleSearch"
          style="max-width: 400px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      
      <div class="company-grid" v-loading="loading">
        <div
          v-for="company in companies"
          :key="company.id"
          class="company-card card"
          @click="goToDetail(company.id)"
        >
          <div class="company-header">
            <el-avatar :size="60" :src="company.logo" class="company-logo">
              {{ company.name?.[0] }}
            </el-avatar>
            <div class="company-info">
              <h3>{{ company.name }}</h3>
              <p class="industry" v-if="company.industry">{{ company.industry }}</p>
            </div>
            <el-tag v-if="company.isVerified" type="success" size="small">已认证</el-tag>
          </div>
          
          <p class="location" v-if="company.location">
            <el-icon><Location /></el-icon>
            {{ company.location }}
          </p>
          
          <p class="description" v-if="company.description">
            {{ company.description }}
          </p>
          
          <div class="company-footer">
            <span v-if="company.size">{{ company.size }}</span>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && !companies.length" description="暂无公司数据" />
      
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          :total="total"
          :page-size="pageSize"
          layout="prev, pager, next"
          @current-change="loadCompanies"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { companyApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const companies = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const searchKeyword = ref('')

const loadCompanies = async () => {
  loading.value = true
  try {
    const res = await companyApi.getAll({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    companies.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load companies failed:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value) {
    loadCompanies()
    return
  }
  
  loading.value = true
  try {
    const res = await companyApi.search(searchKeyword.value)
    companies.value = res.data || []
    total.value = companies.value.length
  } catch (error) {
    console.error('Search failed:', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/companies/${id}`)
}

onMounted(() => {
  loadCompanies()
})
</script>

<style lang="scss" scoped>
.company-list-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .search-section {
    margin-bottom: 24px;
    display: flex;
    gap: 12px;
  }
  
  .company-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 20px;
  }
  
  .company-card {
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }
    
    .company-header {
      display: flex;
      align-items: flex-start;
      gap: 16px;
      margin-bottom: 12px;
      
      .company-logo {
        background: var(--primary-color);
        color: #fff;
        flex-shrink: 0;
      }
      
      .company-info {
        flex: 1;
        
        h3 {
          font-size: 16px;
          margin-bottom: 4px;
        }
        
        .industry {
          color: var(--text-secondary);
          font-size: 13px;
          margin: 0;
        }
      }
    }
    
    .location {
      display: flex;
      align-items: center;
      gap: 4px;
      color: var(--text-secondary);
      font-size: 13px;
      margin-bottom: 8px;
    }
    
    .description {
      color: var(--text-regular);
      font-size: 13px;
      line-height: 1.6;
      margin-bottom: 12px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    
    .company-footer {
      color: var(--text-secondary);
      font-size: 12px;
    }
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
