<template>
  <div class="jobs-page">
    <div class="container">
      <h1 class="page-title">职位搜索</h1>
      
      <div class="search-filters card">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="filters.keyword"
              placeholder="关键词"
              clearable
              @input="search"
            />
          </el-col>
          <el-col :span="5">
            <el-select
              v-model="filters.location"
              placeholder="地点"
              clearable
              style="width: 100%"
              @change="search"
            >
              <el-option v-for="loc in locations" :key="loc" :label="loc" :value="loc" />
            </el-select>
          </el-col>
          <el-col :span="5">
            <el-select
              v-model="filters.industry"
              placeholder="行业"
              clearable
              style="width: 100%"
              @change="search"
            >
              <el-option v-for="ind in industries" :key="ind" :label="ind" :value="ind" />
            </el-select>
          </el-col>
          <el-col :span="5">
            <el-select
              v-model="filters.jobType"
              placeholder="工作类型"
              clearable
              style="width: 100%"
              @change="search"
            >
              <el-option label="全职" value="FULL_TIME" />
              <el-option label="兼职" value="PART_TIME" />
              <el-option label="合同" value="CONTRACT" />
              <el-option label="实习" value="INTERNSHIP" />
              <el-option label="远程" value="REMOTE" />
            </el-select>
          </el-col>
          <el-col :span="3">
            <el-button type="primary" @click="search" style="width: 100%">搜索</el-button>
          </el-col>
        </el-row>
      </div>

      <div class="results-header flex-between">
        <span>共找到 {{ total }} 个职位</span>
      </div>

      <div class="jobs-list">
        <div v-for="job in jobs" :key="job.id" class="job-item card" @click="viewJob(job.id)">
          <div class="job-header flex-between">
            <h3>{{ job.title }}</h3>
            <span class="salary">{{ job.salaryMin }}k - {{ job.salaryMax }}k</span>
          </div>
          <div class="job-meta">
            <el-tag size="small" type="info">{{ job.industry }}</el-tag>
            <el-tag size="small">{{ job.location }}</el-tag>
            <el-tag size="small" type="success">{{ formatJobType(job.jobType) }}</el-tag>
          </div>
          <p class="job-description">{{ truncateText(job.description, 150) }}</p>
          <div class="job-footer flex-between">
            <span class="date">{{ formatDate(job.createdAt) }}</span>
            <el-button type="primary" link @click.stop="viewJob(job.id)">查看详情</el-button>
          </div>
        </div>
      </div>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import jobsApi from '@/api/jobs'

const router = useRouter()
const route = useRoute()

const jobs = ref([])
const locations = ref(['北京', '上海', '深圳', '杭州', '广州', '成都'])
const industries = ref(['互联网', '金融', '教育', '医疗', '制造业', '房地产'])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const filters = ref({
  keyword: route.query.keyword || '',
  location: '',
  industry: '',
  jobType: ''
})

const search = async () => {
  currentPage.value = 1
  await loadJobs()
}

const loadJobs = async () => {
  try {
    const params = {
      ...filters.value,
      page: currentPage.value - 1,
      size: pageSize
    }
    const response = await jobsApi.search(params)
    jobs.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    console.error('Failed to load jobs:', error)
    jobs.value = getMockJobs()
    total.value = 50
  }
}

const getMockJobs = () => {
  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    title: ['高级前端开发工程师', 'Java后端开发工程师', '产品经理', 'UI设计师', '数据分析师'][i % 5],
    industry: ['互联网', '金融', '教育'][i % 3],
    location: locations.value[i % 6],
    jobType: ['FULL_TIME', 'PART_TIME', 'REMOTE'][i % 3],
    salaryMin: 15 + i * 2,
    salaryMax: 30 + i * 2,
    description: '我们正在寻找一位充满激情的专业人士加入我们的团队。您将参与核心产品的开发，与优秀的团队成员一起工作，共同创造价值。',
    createdAt: '2024-01-' + (15 - i)
  }))
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadJobs()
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

const truncateText = (text, maxLength) => {
  if (!text) return ''
  return text.length > maxLength ? text.substring(0, maxLength) + '...' : text
}

onMounted(async () => {
  try {
    const [industriesRes, locationsRes] = await Promise.all([
      jobsApi.getIndustries(),
      jobsApi.getLocations()
    ])
    if (industriesRes.data.length) industries.value = industriesRes.data
    if (locationsRes.data.length) locations.value = locationsRes.data
  } catch (e) {}
  loadJobs()
})
</script>

<style scoped>
.jobs-page {
  padding: 40px 0;
}

.search-filters {
  margin-bottom: 30px;
}

.results-header {
  margin-bottom: 20px;
  color: #606266;
}

.job-item {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  margin-bottom: 15px;
}

.job-item:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.job-header {
  margin-bottom: 12px;
}

.job-header h3 {
  font-size: 18px;
  color: #303133;
}

.salary {
  color: #67c23a;
  font-weight: 600;
  font-size: 16px;
}

.job-meta {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.job-description {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}

.job-footer {
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  color: #909399;
  font-size: 14px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
