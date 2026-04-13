<template>
  <div class="job-manage">
    <div class="page-header">
      <h1 class="page-title">职位管理</h1>
      <el-button type="primary" @click="$router.push('/employer/jobs/create')">
        <el-icon><Plus /></el-icon>发布职位
      </el-button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="职位状态" clearable @change="fetchJobs">
        <el-option label="招聘中" value="ACTIVE" />
        <el-option label="已暂停" value="PAUSED" />
        <el-option label="已结束" value="CLOSED" />
      </el-select>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索职位名称"
        clearable
        style="width: 250px"
        @keyup.enter="fetchJobs"
      >
        <template #append>
          <el-button @click="fetchJobs">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 职位列表 -->
    <el-table :data="jobs" v-loading="loading" style="width: 100%">
      <el-table-column prop="title" label="职位名称" min-width="150" />
      <el-table-column prop="location" label="工作地点" width="120" />
      <el-table-column prop="salaryRange" label="薪资范围" width="120" />
      <el-table-column prop="applyCount" label="申请数" width="80" />
      <el-table-column prop="viewCount" label="浏览数" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editJob(row)">
            编辑
          </el-button>
          <el-button type="success" size="small" @click="viewApplications(row)">
            申请
          </el-button>
          <el-button type="danger" size="small" @click="deleteJob(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployerJobs, deleteJob } from '@/api/jobs'

const router = useRouter()

const jobs = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const searchKeyword = ref('')

const statusMap = {
  'ACTIVE': { text: '招聘中', type: 'success' },
  'PAUSED': { text: '已暂停', type: 'warning' },
  'CLOSED': { text: '已结束', type: 'info' },
  'DELETED': { text: '已删除', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const fetchJobs = async () => {
  loading.value = true
  try {
    const response = await getEmployerJobs({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    jobs.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    console.error('获取职位列表失败:', error)
  } finally {
    loading.value = false
  }
}

const editJob = (row) => {
  router.push(`/employer/jobs/${row.id}/edit`)
}

const viewApplications = (row) => {
  router.push(`/employer/jobs/${row.id}/applications`)
}

const deleteJobHandler = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该职位吗？删除后不可恢复', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteJob(row.id)
    ElMessage.success('删除成功')
    fetchJobs()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchJobs()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchJobs()
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.job-manage {
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 140px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.filter-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
