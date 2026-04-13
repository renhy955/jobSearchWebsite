<template>
  <div class="job-list-page">
    <NavBar />
    
    <div class="page-container">
      <!-- 搜索筛选区域 -->
      <div class="search-section">
        <div class="search-box">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索职位名称、公司名称"
            size="large"
            clearable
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
        
        <div class="filter-bar">
          <el-select v-model="searchForm.location" placeholder="工作地点" clearable @change="handleSearch">
            <el-option
              v-for="city in cities"
              :key="city"
              :label="city"
              :value="city"
            />
          </el-select>
          
          <el-select v-model="searchForm.industry" placeholder="行业领域" clearable @change="handleSearch">
            <el-option
              v-for="industry in industries"
              :key="industry"
              :label="industry"
              :value="industry"
            />
          </el-select>
          
          <el-select v-model="searchForm.jobType" placeholder="职位类型" clearable @change="handleSearch">
            <el-option label="全职" value="全职" />
            <el-option label="兼职" value="兼职" />
            <el-option label="实习" value="实习" />
            <el-option label="远程" value="远程" />
          </el-select>
          
          <el-select v-model="searchForm.experience" placeholder="工作经验" clearable @change="handleSearch">
            <el-option label="应届生" value="应届生" />
            <el-option label="1年以内" value="1年以内" />
            <el-option label="1-3年" value="1-3年" />
            <el-option label="3-5年" value="3-5年" />
            <el-option label="5-10年" value="5-10年" />
            <el-option label="10年以上" value="10年以上" />
          </el-select>
          
          <el-select v-model="searchForm.education" placeholder="学历要求" clearable @change="handleSearch">
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
            <el-option label="不限" value="不限" />
          </el-select>
          
          <el-button @click="resetFilters">重置筛选</el-button>
        </div>
      </div>

      <!-- 职位列表 -->
      <div class="content-section">
        <div class="result-header">
          <span class="result-count">共找到 {{ total }} 个职位</span>
          <el-radio-group v-model="sortBy" size="small" @change="handleSort">
            <el-radio-button label="newest">最新发布</el-radio-button>
            <el-radio-button label="hot">最热职位</el-radio-button>
          </el-radio-group>
        </div>

        <div class="job-list">
          <JobCard v-for="job in jobList" :key="job.id" :job="job" />
        </div>

        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import JobCard from '@/components/JobCard.vue'
import { searchJobs } from '@/api/jobs'

const route = useRoute()
const router = useRouter()

const searchForm = reactive({
  keyword: '',
  location: '',
  industry: '',
  jobType: '',
  experience: '',
  education: ''
})

const cities = ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '西安', '南京', '苏州']
const industries = ['互联网', '金融', '教育', '医疗', '制造', '房地产', '零售', '物流', '餐饮', '娱乐']

const jobList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('newest')
const loading = ref(false)

const fetchJobs = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value,
      ...searchForm
    }
    const response = await searchJobs(params)
    jobList.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    console.error('搜索职位失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchJobs()
  updateUrlQuery()
}

const resetFilters = () => {
  searchForm.keyword = ''
  searchForm.location = ''
  searchForm.industry = ''
  searchForm.jobType = ''
  searchForm.experience = ''
  searchForm.education = ''
  currentPage.value = 1
  fetchJobs()
  updateUrlQuery()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchJobs()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchJobs()
}

const handleSort = () => {
  fetchJobs()
}

const updateUrlQuery = () => {
  const query = {}
  Object.keys(searchForm).forEach(key => {
    if (searchForm[key]) {
      query[key] = searchForm[key]
    }
  })
  router.replace({ query })
}

// 从URL参数初始化搜索条件
const initFromQuery = () => {
  const { keyword, location, industry, jobType, experience, education } = route.query
  if (keyword) searchForm.keyword = keyword
  if (location) searchForm.location = location
  if (industry) searchForm.industry = industry
  if (jobType) searchForm.jobType = jobType
  if (experience) searchForm.experience = experience
  if (education) searchForm.education = education
}

watch(() => route.query, () => {
  initFromQuery()
  fetchJobs()
}, { immediate: true })

onMounted(() => {
  initFromQuery()
  fetchJobs()
})
</script>

<style scoped>
.job-list-page {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.search-section {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.search-box {
  max-width: 600px;
  margin: 0 auto 20px;
}

.search-box :deep(.el-input__inner) {
  height: 50px;
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
}

.filter-bar .el-select {
  width: 140px;
}

.content-section {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.result-count {
  color: #606266;
  font-size: 14px;
}

.job-list {
  min-height: 400px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-bar .el-select {
    width: 100%;
  }
  
  .result-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
}
</style>
