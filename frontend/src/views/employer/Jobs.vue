<template>
  <div class="employer-jobs-page">
    <div class="container">
      <div class="page-header flex-between">
        <h1 class="page-title">我的职位</h1>
        <el-button type="primary" size="large" @click="$router.push('/employer/job/create')">
          <el-icon><Plus /></el-icon> 发布新职位
        </el-button>
      </div>
      
      <div class="jobs-table card">
        <el-table :data="jobs" stripe>
          <el-table-column prop="title" label="职位名称" min-width="200" />
          <el-table-column prop="location" label="地点" width="120" />
          <el-table-column prop="jobType" label="类型" width="100">
            <template #default="{ row }">{{ formatJobType(row.jobType) }}</template>
          </el-table-column>
          <el-table-column label="薪资" width="140">
            <template #default="{ row }">{{ row.salaryMin }}k - {{ row.salaryMax }}k</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">
                {{ row.status === 'ACTIVE' ? '已发布' : '已关闭' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="120">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="viewApplications(row.id)">申请({{ row.applicationCount || 0 }})</el-button>
              <el-button link @click="editJob(row.id)">编辑</el-button>
              <el-button type="danger" link @click="deleteJob(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import jobsApi from '@/api/jobs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()

const jobs = ref([])

const loadJobs = async () => {
  try {
    const response = await jobsApi.getByCompanyId(1)
    jobs.value = response.data
  } catch (error) {
    jobs.value = getMockJobs()
  }
}

const getMockJobs = () => [
  { id: 1, title: '高级前端开发工程师', location: '北京', jobType: 'FULL_TIME', salaryMin: 25, salaryMax: 40, status: 'ACTIVE', createdAt: '2024-01-15', applicationCount: 12 },
  { id: 2, title: 'Java后端开发工程师', location: '上海', jobType: 'FULL_TIME', salaryMin: 20, salaryMax: 35, status: 'ACTIVE', createdAt: '2024-01-14', applicationCount: 8 },
  { id: 3, title: '产品经理', location: '深圳', jobType: 'FULL_TIME', salaryMin: 30, salaryMax: 50, status: 'CLOSED', createdAt: '2024-01-10', applicationCount: 25 }
]

const formatJobType = (type) => {
  const types = { FULL_TIME: '全职', PART_TIME: '兼职', CONTRACT: '合同', INTERNSHIP: '实习', REMOTE: '远程' }
  return types[type] || type
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const editJob = (id) => {
  router.push(`/employer/job/${id}/edit`)
}

const viewApplications = (jobId) => {
  router.push(`/employer/applications/${jobId}`)
}

const deleteJob = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个职位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await jobsApi.delete(id)
    ElMessage.success('删除成功')
    loadJobs()
  } catch {
    ElMessage.info('已取消删除')
  }
}

onMounted(() => {
  loadJobs()
})
</script>

<style scoped>
.employer-jobs-page {
  padding: 40px 0;
}

.page-header {
  margin-bottom: 20px;
}
</style>
