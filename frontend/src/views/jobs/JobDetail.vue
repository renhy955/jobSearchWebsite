<template>
  <div class="job-detail-page">
    <div class="container page-container" v-loading="loading">
      <template v-if="job">
        <div class="job-header card">
          <div class="header-top">
            <div class="job-info">
              <h1>{{ job.title }}</h1>
              <div class="salary" v-if="job.salaryRange">{{ job.salaryRange }}</div>
            </div>
            <div class="actions">
              <el-button
                :type="isSaved ? 'warning' : 'default'"
                @click="toggleSave"
                :loading="saveLoading"
              >
                <el-icon><Star /></el-icon>
                {{ isSaved ? '已收藏' : '收藏' }}
              </el-button>
              <el-button
                type="primary"
                @click="handleApply"
                :disabled="hasApplied"
              >
                {{ hasApplied ? '已申请' : '立即申请' }}
              </el-button>
            </div>
          </div>
          
          <div class="job-tags">
            <el-tag v-if="job.location">{{ job.location }}</el-tag>
            <el-tag type="info" v-if="job.jobType">{{ job.jobType }}</el-tag>
            <el-tag type="warning" v-if="job.experienceLevel">{{ job.experienceLevel }}</el-tag>
            <el-tag type="danger" v-if="job.isUrgent">急聘</el-tag>
            <el-tag type="success" v-if="job.isFeatured">推荐</el-tag>
          </div>
          
          <div class="job-stats">
            <span><el-icon><View /></el-icon> {{ job.viewsCount || 0 }} 次浏览</span>
            <span><el-icon><Document /></el-icon> {{ job.applicationsCount || 0 }} 人申请</span>
            <span><el-icon><Clock /></el-icon> 发布于 {{ formatTime(job.createdAt) }}</span>
          </div>
        </div>
        
        <div class="content-grid">
          <div class="main-content">
            <div class="card section">
              <h2>职位描述</h2>
              <div class="content" v-html="formatContent(job.description)"></div>
            </div>
            
            <div class="card section" v-if="job.requirements">
              <h2>任职要求</h2>
              <div class="content" v-html="formatContent(job.requirements)"></div>
            </div>
            
            <div class="card section" v-if="job.responsibilities">
              <h2>工作职责</h2>
              <div class="content" v-html="formatContent(job.responsibilities)"></div>
            </div>
            
            <div class="card section" v-if="job.skills?.length">
              <h2>技能要求</h2>
              <div class="skills">
                <el-tag
                  v-for="skill in job.skills"
                  :key="skill.id"
                  class="skill-tag"
                >
                  {{ skill.name }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <div class="side-content">
            <div class="card company-card" v-if="job.company">
              <h3>公司信息</h3>
              <div class="company-info" @click="goToCompany">
                <el-avatar :size="60" :src="job.company.logo" class="company-logo">
                  {{ job.company.name?.[0] }}
                </el-avatar>
                <div class="company-details">
                  <h4>{{ job.company.name }}</h4>
                  <p v-if="job.company.industry">{{ job.company.industry }}</p>
                  <p v-if="job.company.location">{{ job.company.location }}</p>
                </div>
              </div>
              <el-button type="primary" plain block @click="goToCompany">
                查看公司详情
              </el-button>
            </div>
            
            <div class="card">
              <h3>申请截止</h3>
              <p v-if="job.applicationDeadline">
                {{ formatDate(job.applicationDeadline) }}
              </p>
              <p v-else>长期有效</p>
            </div>
            
            <div class="card">
              <h3>招聘人数</h3>
              <p>{{ job.vacancies || 1 }} 人</p>
            </div>
          </div>
        </div>
      </template>
    </div>
    
    <el-dialog
      v-model="applyDialogVisible"
      title="申请职位"
      width="500px"
    >
      <el-form :model="applyForm" label-width="80px">
        <el-form-item label="求职信">
          <el-input
            v-model="applyForm.coverLetter"
            type="textarea"
            :rows="4"
            placeholder="简单介绍一下自己..."
          />
        </el-form-item>
        <el-form-item label="简历链接">
          <el-input
            v-model="applyForm.resumeUrl"
            placeholder="请输入在线简历链接"
          />
        </el-form-item>
        <el-form-item label="期望薪资">
          <el-input-number
            v-model="applyForm.expectedSalary"
            :min="0"
            :step="1000"
            placeholder="期望月薪"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApply" :loading="applyLoading">
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { jobApi, applicationApi, savedJobApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const job = ref(null)
const isSaved = ref(false)
const hasApplied = ref(false)
const saveLoading = ref(false)

const applyDialogVisible = ref(false)
const applyLoading = ref(false)
const applyForm = reactive({
  coverLetter: '',
  resumeUrl: '',
  expectedSalary: null
})

const loadJob = async () => {
  const id = route.params.id
  loading.value = true
  
  try {
    const res = await jobApi.getById(id)
    job.value = res.data
    
    if (userStore.isLoggedIn) {
      const [savedRes, appliedRes] = await Promise.all([
        savedJobApi.isSaved(id),
        applicationApi.hasApplied(id)
      ])
      isSaved.value = savedRes.data
      hasApplied.value = appliedRes.data
    }
  } catch (error) {
    ElMessage.error('加载职位失败')
    router.push('/jobs')
  } finally {
    loading.value = false
  }
}

const toggleSave = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  
  saveLoading.value = true
  try {
    if (isSaved.value) {
      await savedJobApi.unsave(job.value.id)
      isSaved.value = false
      ElMessage.success('已取消收藏')
    } else {
      await savedJobApi.save(job.value.id)
      isSaved.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('Toggle save failed:', error)
  } finally {
    saveLoading.value = false
  }
}

const handleApply = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  
  if (!userStore.isJobSeeker) {
    ElMessage.warning('只有求职者可以申请职位')
    return
  }
  
  applyDialogVisible.value = true
}

const submitApply = async () => {
  applyLoading.value = true
  try {
    await applicationApi.apply({
      jobId: job.value.id,
      ...applyForm
    })
    
    ElMessage.success('申请提交成功')
    hasApplied.value = true
    applyDialogVisible.value = false
  } catch (error) {
    console.error('Apply failed:', error)
  } finally {
    applyLoading.value = false
  }
}

const goToCompany = () => {
  if (job.value?.company?.id) {
    router.push(`/companies/${job.value.company.id}`)
  }
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD') : ''
}

const formatDate = (time) => {
  return time ? dayjs(time).format('YYYY年MM月DD日') : ''
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

onMounted(() => {
  loadJob()
})
</script>

<style lang="scss" scoped>
.job-detail-page {
  .job-header {
    .header-top {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 20px;
      
      .job-info {
        h1 {
          font-size: 24px;
          margin-bottom: 8px;
        }
        
        .salary {
          font-size: 24px;
          color: var(--primary-color);
          font-weight: 600;
        }
      }
      
      .actions {
        display: flex;
        gap: 12px;
      }
    }
    
    .job-tags {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
      margin-bottom: 16px;
    }
    
    .job-stats {
      display: flex;
      gap: 24px;
      color: var(--text-secondary);
      font-size: 14px;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
  
  .content-grid {
    display: grid;
    grid-template-columns: 1fr 320px;
    gap: 24px;
    margin-top: 24px;
    
    .section {
      h2 {
        font-size: 18px;
        margin-bottom: 16px;
        padding-bottom: 12px;
        border-bottom: 1px solid var(--border-color);
      }
      
      .content {
        color: var(--text-regular);
        line-height: 1.8;
      }
      
      .skills {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
        
        .skill-tag {
          background: #f0f2f5;
          border: none;
          color: var(--text-regular);
        }
      }
    }
    
    .company-card {
      .company-info {
        display: flex;
        gap: 16px;
        margin-bottom: 16px;
        cursor: pointer;
        
        .company-logo {
          background: var(--primary-color);
          color: #fff;
          flex-shrink: 0;
        }
        
        .company-details {
          h4 {
            font-size: 16px;
            margin-bottom: 4px;
          }
          
          p {
            color: var(--text-secondary);
            font-size: 13px;
            margin: 2px 0;
          }
        }
      }
      
      h3 {
        font-size: 16px;
        margin-bottom: 16px;
      }
    }
  }
}

@media (max-width: 992px) {
  .job-detail-page .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
