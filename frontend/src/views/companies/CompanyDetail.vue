<template>
  <div class="company-detail-page">
    <div class="container page-container" v-loading="loading">
      <template v-if="company">
        <div class="company-header card">
          <div class="header-content">
            <el-avatar :size="80" :src="company.logo" class="company-logo">
              {{ company.name?.[0] }}
            </el-avatar>
            <div class="company-info">
              <div class="title-row">
                <h1>{{ company.name }}</h1>
                <el-tag v-if="company.isVerified" type="success">已认证</el-tag>
              </div>
              <div class="meta">
                <span v-if="company.industry">
                  <el-icon><OfficeBuilding /></el-icon>
                  {{ company.industry }}
                </span>
                <span v-if="company.location">
                  <el-icon><Location /></el-icon>
                  {{ company.location }}
                </span>
                <span v-if="company.size">
                  <el-icon><User /></el-icon>
                  {{ company.size }}
                </span>
              </div>
              <div class="website" v-if="company.website">
                <el-icon><Link /></el-icon>
                <a :href="company.website" target="_blank">{{ company.website }}</a>
              </div>
            </div>
          </div>
        </div>
        
        <div class="content-grid">
          <div class="main-content">
            <div class="card section" v-if="company.description">
              <h2>公司简介</h2>
              <p class="description">{{ company.description }}</p>
            </div>
            
            <div class="card section">
              <div class="section-header">
                <h2>在招职位</h2>
                <span class="count">{{ jobs.length }} 个职位</span>
              </div>
              
              <div class="job-list" v-if="jobs.length">
                <div
                  v-for="job in jobs"
                  :key="job.id"
                  class="job-item"
                  @click="goToJob(job.id)"
                >
                  <div class="job-info">
                    <h4>{{ job.title }}</h4>
                    <div class="job-meta">
                      <span>{{ job.location }}</span>
                      <span>{{ job.jobType }}</span>
                    </div>
                  </div>
                  <div class="salary">{{ job.salaryRange || '面议' }}</div>
                </div>
              </div>
              
              <el-empty v-else description="暂无在招职位" :image-size="80" />
            </div>
          </div>
          
          <div class="side-content">
            <div class="card">
              <h3>基本信息</h3>
              <div class="info-item" v-if="company.foundedYear">
                <span class="label">成立年份</span>
                <span class="value">{{ company.foundedYear }}年</span>
              </div>
              <div class="info-item" v-if="company.industry">
                <span class="label">所属行业</span>
                <span class="value">{{ company.industry }}</span>
              </div>
              <div class="info-item" v-if="company.size">
                <span class="label">公司规模</span>
                <span class="value">{{ company.size }}</span>
              </div>
              <div class="info-item" v-if="company.location">
                <span class="label">公司地址</span>
                <span class="value">{{ company.location }}</span>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { companyApi, jobApi } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const company = ref(null)
const jobs = ref([])

const loadCompany = async () => {
  const id = route.params.id
  
  try {
    const [companyRes, jobsRes] = await Promise.all([
      companyApi.getById(id),
      jobApi.getByCompany(id, { page: 0, size: 20 })
    ])
    
    company.value = companyRes.data
    jobs.value = jobsRes.data?.content || []
  } catch (error) {
    ElMessage.error('加载公司信息失败')
    router.push('/companies')
  } finally {
    loading.value = false
  }
}

const goToJob = (jobId) => {
  router.push(`/jobs/${jobId}`)
}

onMounted(() => {
  loadCompany()
})
</script>

<style lang="scss" scoped>
.company-detail-page {
  .company-header {
    .header-content {
      display: flex;
      gap: 24px;
      
      .company-logo {
        background: var(--primary-color);
        color: #fff;
        flex-shrink: 0;
      }
      
      .company-info {
        .title-row {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 12px;
          
          h1 {
            font-size: 24px;
            margin: 0;
          }
        }
        
        .meta {
          display: flex;
          gap: 24px;
          color: var(--text-secondary);
          margin-bottom: 8px;
          
          span {
            display: flex;
            align-items: center;
            gap: 4px;
          }
        }
        
        .website {
          display: flex;
          align-items: center;
          gap: 4px;
          color: var(--primary-color);
          
          a {
            color: var(--primary-color);
            &:hover {
              text-decoration: underline;
            }
          }
        }
      }
    }
  }
  
  .content-grid {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 24px;
    margin-top: 24px;
    
    .section {
      h2 {
        font-size: 18px;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid var(--border-color);
      }
      
      .section-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid var(--border-color);
        
        h2 {
          margin: 0;
          padding: 0;
          border: none;
        }
        
        .count {
          color: var(--text-secondary);
          font-size: 14px;
        }
      }
      
      .description {
        color: var(--text-regular);
        line-height: 1.8;
      }
      
      .job-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px;
        border-radius: 8px;
        cursor: pointer;
        transition: background 0.3s;
        
        &:hover {
          background: #f5f7fa;
        }
        
        .job-info {
          h4 {
            font-size: 15px;
            margin-bottom: 4px;
          }
          
          .job-meta {
            display: flex;
            gap: 12px;
            color: var(--text-secondary);
            font-size: 13px;
          }
        }
        
        .salary {
          color: var(--primary-color);
          font-weight: 500;
        }
      }
    }
    
    .info-item {
      display: flex;
      justify-content: space-between;
      padding: 12px 0;
      border-bottom: 1px solid var(--border-color);
      
      &:last-child {
        border: none;
      }
      
      .label {
        color: var(--text-secondary);
      }
      
      .value {
        color: var(--text-primary);
      }
    }
  }
}

@media (max-width: 992px) {
  .company-detail-page .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
