<template>
  <div class="job-card" @click="goToDetail">
    <div class="job-header">
      <h3 class="job-title">{{ job.title }}</h3>
      <span class="salary" v-if="job.salaryRange">{{ job.salaryRange }}</span>
    </div>
    
    <div class="job-company" v-if="job.company">
      <el-avatar :size="40" :src="job.company.logo" class="company-logo">
        {{ job.company.name?.[0] }}
      </el-avatar>
      <div class="company-info">
        <span class="company-name">{{ job.company.name }}</span>
        <span class="company-industry" v-if="job.company.industry">
          {{ job.company.industry }}
        </span>
      </div>
    </div>
    
    <div class="job-tags">
      <el-tag size="small" v-if="job.location">{{ job.location }}</el-tag>
      <el-tag size="small" type="info" v-if="job.jobType">{{ job.jobType }}</el-tag>
      <el-tag size="small" type="warning" v-if="job.experienceLevel">
        {{ job.experienceLevel }}
      </el-tag>
    </div>
    
    <div class="job-footer">
      <div class="job-skills" v-if="job.skills?.length">
        <span
          v-for="skill in job.skills.slice(0, 3)"
          :key="skill.id"
          class="skill-tag"
        >
          {{ skill.name }}
        </span>
        <span v-if="job.skills.length > 3" class="more-skills">
          +{{ job.skills.length - 3 }}
        </span>
      </div>
      <div class="job-time">
        {{ formatTime(job.createdAt) }}
      </div>
    </div>
    
    <div class="job-badges">
      <el-tag type="danger" size="small" v-if="job.isUrgent">急聘</el-tag>
      <el-tag type="warning" size="small" v-if="job.isFeatured">推荐</el-tag>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const props = defineProps({
  job: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const goToDetail = () => {
  router.push(`/jobs/${props.job.id}`)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = dayjs(time)
  const now = dayjs()
  const diffDays = now.diff(date, 'day')
  
  if (diffDays < 7) {
    return date.fromNow()
  } else if (diffDays < 30) {
    return `${Math.floor(diffDays / 7)}周前`
  } else {
    return date.format('MM-DD')
  }
}
</script>

<style lang="scss" scoped>
.job-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  border: 1px solid #ebeef5;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
  
  .job-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
    
    .job-title {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
      flex: 1;
      line-height: 1.4;
    }
    
    .salary {
      color: var(--primary-color);
      font-size: 16px;
      font-weight: 600;
      white-space: nowrap;
      margin-left: 12px;
    }
  }
  
  .job-company {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
    
    .company-logo {
      background: var(--primary-color);
      color: #fff;
      flex-shrink: 0;
    }
    
    .company-info {
      display: flex;
      flex-direction: column;
      gap: 2px;
      
      .company-name {
        font-size: 14px;
        color: var(--text-primary);
      }
      
      .company-industry {
        font-size: 12px;
        color: var(--text-secondary);
      }
    }
  }
  
  .job-tags {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    margin-bottom: 12px;
  }
  
  .job-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .job-skills {
      display: flex;
      gap: 6px;
      flex-wrap: wrap;
      
      .skill-tag {
        background: #f0f2f5;
        color: var(--text-secondary);
        padding: 2px 8px;
        border-radius: 4px;
        font-size: 12px;
      }
      
      .more-skills {
        color: var(--text-secondary);
        font-size: 12px;
      }
    }
    
    .job-time {
      color: var(--text-secondary);
      font-size: 12px;
    }
  }
  
  .job-badges {
    position: absolute;
    top: 12px;
    right: 12px;
    display: flex;
    gap: 4px;
  }
}
</style>
