<template>
  <div class="admin-jobs-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>职位管理</h1>
      </div>
      
      <div class="card">
        <el-table :data="jobs" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="职位名称" min-width="200" />
          <el-table-column prop="company.name" label="公司" width="150" />
          <el-table-column prop="location" label="地点" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="发布时间" width="120">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button text type="primary" @click="viewJob(row.id)">
                查看
              </el-button>
              <el-button
                v-if="row.status === 'ACTIVE'"
                text
                type="warning"
                @click="updateStatus(row.id, 'CLOSED')"
              >
                关闭
              </el-button>
              <el-button
                v-else-if="row.status === 'CLOSED'"
                text
                type="success"
                @click="updateStatus(row.id, 'ACTIVE')"
              >
                开放
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination">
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
import { jobApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const loadJobs = async () => {
  loading.value = true
  try {
    const res = await jobApi.search({ page: currentPage.value - 1, size: pageSize.value })
    jobs.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load jobs failed:', error)
  } finally {
    loading.value = false
  }
}

const viewJob = (id) => {
  router.push(`/jobs/${id}`)
}

const updateStatus = async (id, status) => {
  try {
    await jobApi.updateStatus(id, status)
    ElMessage.success('状态已更新')
    loadJobs()
  } catch (error) {
    console.error('Update status failed:', error)
  }
}

const getStatusType = (status) => {
  const types = { ACTIVE: 'success', CLOSED: 'info', DRAFT: 'warning' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { ACTIVE: '招聘中', CLOSED: '已关闭', DRAFT: '草稿' }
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
.admin-jobs-page {
  .page-header {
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
