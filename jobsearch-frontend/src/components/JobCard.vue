<template>
  <div class="job-card" @click="goToDetail">
    <div class="job-header">
      <h3 class="job-title">{{ job.title }}</h3>
      <span class="job-salary">{{ job.salaryRange || '薪资面议' }}</span>
    </div>
    <div class="job-company">
      <el-icon><OfficeBuilding /></el-icon>
      <span>{{ job.companyName }}</span>
    </div>
    <div class="job-tags">
      <el-tag size="small" type="info">{{ job.location }}</el-tag>
      <el-tag size="small" type="info">{{ job.jobType }}</el-tag>
      <el-tag size="small" type="info">{{ job.experienceRequired }}</el-tag>
      <el-tag size="small" type="info">{{ job.educationRequired }}</el-tag>
    </div>
    <div class="job-footer">
      <span class="apply-count">{{ job.applyCount || 0 }}人申请</span>
      <span class="publish-time">{{ formatTime(job.createdAt) }}</span>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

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
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return minutes + '分钟前'
    }
    return hours + '小时前'
  } else if (days < 30) {
    return days + '天前'
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}
</script>

<style scoped>
.job-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.job-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.job-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-salary {
  color: #f56c6c;
  font-weight: 600;
  font-size: 15px;
  margin-left: 10px;
}

.job-company {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 12px;
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 15px;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #909399;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}
</style>
