<template>
  <div class="job-list-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>职位列表</h1>
      </div>
      
      <div class="search-section card">
        <el-form :model="searchForm" inline>
          <el-form-item>
            <el-input
              v-model="searchForm.keyword"
              placeholder="搜索职位、公司"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <el-select
              v-model="searchForm.location"
              placeholder="工作地点"
              clearable
              style="width: 150px"
            >
              <el-option
                v-for="loc in locations"
                :key="loc"
                :label="loc"
                :value="loc"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-select
              v-model="searchForm.jobType"
              placeholder="工作类型"
              clearable
              style="width: 150px"
            >
              <el-option
                v-for="type in jobTypes"
                :key="type"
                :label="type"
                :value="type"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-select
              v-model="searchForm.categoryId"
              placeholder="职位类别"
              clearable
              style="width: 150px"
            >
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="job-list" v-loading="loading">
        <div class="job-grid" v-if="jobs.length > 0">
          <job-card
            v-for="job in jobs"
            :key="job.id"
            :job="job"
          />
        </div>
        
        <el-empty v-else description="暂无符合条件的职位" />
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSearch"
            @current-change="handleSearch"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { jobApi, commonApi } from '@/api'
import JobCard from '@/components/JobCard.vue'

const route = useRoute()

const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  keyword: '',
  location: '',
  jobType: '',
  categoryId: null,
  minSalary: null,
  maxSalary: null
})

const locations = ref([])
const jobTypes = ref([])
const categories = ref([])

const handleSearch = async () => {
  loading.value = true
  try {
    const res = await jobApi.search({
      keyword: searchForm.keyword || undefined,
      location: searchForm.location || undefined,
      jobType: searchForm.jobType || undefined,
      categoryId: searchForm.categoryId || undefined,
      minSalary: searchForm.minSalary || undefined,
      maxSalary: searchForm.maxSalary || undefined,
      page: currentPage.value - 1,
      size: pageSize.value
    })
    
    jobs.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Search failed:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.location = ''
  searchForm.jobType = ''
  searchForm.categoryId = null
  searchForm.minSalary = null
  searchForm.maxSalary = null
  currentPage.value = 1
  handleSearch()
}

const loadFilterOptions = async () => {
  try {
    const [locRes, typeRes, catRes] = await Promise.all([
      jobApi.getLocations(),
      jobApi.getJobTypes(),
      commonApi.getAllCategories()
    ])
    
    locations.value = locRes.data || []
    jobTypes.value = typeRes.data || []
    categories.value = catRes.data || []
  } catch (error) {
    console.error('Failed to load filter options:', error)
  }
}

watch(() => route.query, (query) => {
  if (query.keyword) searchForm.keyword = query.keyword
  if (query.location) searchForm.location = query.location
  if (query.categoryId) searchForm.categoryId = Number(query.categoryId)
  handleSearch()
}, { immediate: true })

onMounted(() => {
  loadFilterOptions()
})
</script>

<style lang="scss" scoped>
.job-list-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
      color: var(--text-primary);
    }
  }
  
  .search-section {
    margin-bottom: 24px;
    
    .el-form-item {
      margin-bottom: 0;
    }
  }
  
  .job-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
