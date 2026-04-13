<template>
  <div class="job-manage-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>职位管理</h1>
        <el-button type="primary" @click="$router.push('/employer/jobs/create')">
          <el-icon><Plus /></el-icon>发布新职位
        </el-button>
      </div>
      
      <div class="job-list" v-loading="loading">
        <el-table :data="jobs" stripe>
          <el-table-column prop="title" label="职位名称" min-width="200" />
          <el-table-column prop="location" label="地点" width="120" />
          <el-table-column prop="salaryRange" label="薪资" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="applicationsCount" label="申请数" width="80" />
          <el-table-column prop="createdAt" label="发布时间" width="120">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button text type="primary" @click="editJob(row.id)">
                编辑
              </el-button>
              <el-button text @click="viewApplications(row.id)">
                查看申请
              </el-button>
              <el-dropdown @command="(cmd) => handleCommand(cmd, row)">
                <el-button text>
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item :command="'close'" v-if="row.status === 'ACTIVE'">
                      关闭职位
                    </el-dropdown-item>
                    <el-dropdown-item :command="'activate'" v-if="row.status === 'CLOSED'">
                      重新开放
                    </el-dropdown-item>
                    <el-dropdown-item :command="'delete'">
                      删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            :total="total"
            :page-size="pageSize"
            layout="prev, pager, next"
            @current-change="loadJobs"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { companyApi, jobApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const companyId = ref(null)

const loadJobs = async () => {
  if (!companyId.value) {
    try {
      const res = await companyApi.getMyCompany()
      companyId.value = res.data?.id
    } catch (error) {
      ElMessage.warning('请先完善公司信息')
      router.push('/employer/company')
      return
    }
  }
  
  loading.value = true
  try {
    const res = await jobApi.getByCompany(companyId.value, {
      page: currentPage.value - 1,
      size: pageSize.value
    })
    jobs.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load jobs failed:', error)
  } finally {
    loading.value = false
  }
}

const editJob = (id) => {
  router.push(`/employer/jobs/${id}/edit`)
}

const viewApplications = (jobId) => {
  router.push({ path: '/employer/applications', query: { jobId } })
}

const handleCommand = async (command, job) => {
  if (command === 'delete') {
    try {
      await ElMessageBox.confirm('确定要删除该职位吗？', '提示', { type: 'warning' })
      await jobApi.delete(job.id)
      ElMessage.success('删除成功')
      loadJobs()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('Delete failed:', error)
      }
    }
  } else if (command === 'close') {
    await jobApi.updateStatus(job.id, 'CLOSED')
    ElMessage.success('职位已关闭')
    loadJobs()
  } else if (command === 'activate') {
    await jobApi.updateStatus(job.id, 'ACTIVE')
    ElMessage.success('职位已重新开放')
    loadJobs()
  }
}

const getStatusType = (status) => {
  const types = {
    ACTIVE: 'success',
    CLOSED: 'info',
    DRAFT: 'warning',
    ARCHIVED: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    ACTIVE: '招聘中',
    CLOSED: '已关闭',
    DRAFT: '草稿',
    ARCHIVED: '已归档'
  }
  return texts[status] || status
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : ''
}

onMounted(() => {
  loadJobs()
})
</script>

<style lang="scss" scoped>
.job-manage-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
