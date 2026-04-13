<template>
  <div class="company-detail-page">
    <NavBar />
    
    <div class="page-container" v-if="company">
      <!-- 公司头部信息 -->
      <div class="company-header">
        <div class="header-content">
          <el-avatar :size="80" :src="company.companyLogo">
            <el-icon size="40"><OfficeBuilding /></el-icon>
          </el-avatar>
          <div class="company-info">
            <h1 class="company-name">
              {{ company.companyName }}
              <el-tag v-if="company.verificationStatus === 'VERIFIED'" type="success">已认证</el-tag>
            </h1>
            <div class="company-meta">
              <span><el-icon><Location /></el-icon> {{ company.location || '地址未知' }}</span>
              <span><el-icon><Link /></el-icon> {{ company.website || '暂无官网' }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="company-content">
        <el-row :gutter="30">
          <!-- 左侧主要内容 -->
          <el-col :xs="24" :md="16">
            <div class="content-card">
              <h2 class="section-title">公司介绍</h2>
              <div class="section-content">
                {{ company.companyDescription || '暂无公司介绍' }}
              </div>
            </div>

            <div class="content-card">
              <h2 class="section-title">在招职位</h2>
              <el-empty v-if="jobs.length === 0" description="暂无在招职位" />
              <div v-else class="job-list">
                <JobCard v-for="job in jobs" :key="job.id" :job="job" />
              </div>
            </div>
          </el-col>

          <!-- 右侧信息 -->
          <el-col :xs="24" :md="8">
            <div class="info-card">
              <h3 class="card-title">公司信息</h3>
              <div class="info-item">
                <span class="info-label">行业领域</span>
                <span class="info-value">{{ company.industry || '未知' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">公司规模</span>
                <span class="info-value">{{ company.companySize || '未知' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">公司类型</span>
                <span class="info-value">{{ company.companyType || '未知' }}</span>
              </div>
            </div>

            <div class="info-card">
              <h3 class="card-title">联系方式</h3>
              <div class="info-item">
                <span class="info-label">联系人</span>
                <span class="info-value">{{ company.contactName || '未知' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">联系电话</span>
                <span class="info-value">{{ company.contactPhone || '未知' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">联系邮箱</span>
                <span class="info-value">{{ company.contactEmail || '未知' }}</span>
              </div>
            </div>

            <div class="info-card" v-if="company.address">
              <h3 class="card-title">公司地址</h3>
              <p class="address-text">{{ company.address }}</p>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import JobCard from '@/components/JobCard.vue'
import { getCompanyDetail } from '@/api/companies'
import { searchJobs } from '@/api/jobs'

const route = useRoute()
const router = useRouter()

const company = ref(null)
const jobs = ref([])
const loading = ref(false)

const fetchCompanyDetail = async () => {
  loading.value = true
  try {
    const response = await getCompanyDetail(route.params.id)
    company.value = response.data
    // 获取该公司的职位
    fetchCompanyJobs(response.data.userId)
  } catch (error) {
    ElMessage.error('获取企业详情失败')
    router.push('/companies')
  } finally {
    loading.value = false
  }
}

const fetchCompanyJobs = async (employerId) => {
  try {
    // 这里简化处理，实际应该调用专门的接口
    // 暂时使用搜索接口
    const response = await searchJobs({
      page: 0,
      size: 10
    })
    // 过滤出该公司的职位
    jobs.value = response.data.content.filter(job => job.employerId === employerId)
  } catch (error) {
    console.error('获取职位失败:', error)
  }
}

onMounted(() => {
  fetchCompanyDetail()
})
</script>

<style scoped>
.company-detail-page {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.company-header {
  background: linear-gradient(135deg, #409EFF 0%, #36cfc9 100%);
  border-radius: 8px;
  padding: 40px;
  color: #fff;
  margin-bottom: 30px;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 25px;
}

.company-name {
  font-size: 28px;
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.company-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  opacity: 0.9;
}

.company-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.company-content {
  margin-bottom: 30px;
}

.content-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #409EFF;
}

.section-content {
  color: #606266;
  line-height: 1.8;
  font-size: 15px;
}

.job-list {
  margin-top: 20px;
}

.info-card {
  background: #fff;
  border-radius: 8px;
  padding: 25px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.card-title {
  font-size: 18px;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.info-label {
  color: #909399;
}

.info-value {
  color: #606266;
}

.address-text {
  color: #606266;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    text-align: center;
  }
  
  .company-meta {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
