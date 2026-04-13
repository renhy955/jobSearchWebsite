<template>
  <div class="job-manage">
    <h1 class="page-title">职位管理</h1>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="职位状态" clearable @change="fetchJobs">
        <el-option label="招聘中" value="ACTIVE" />
        <el-option label="已暂停" value="PAUSED" />
        <el-option label="已结束" value="CLOSED" />
      </el-select>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索职位名称或公司"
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
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="职位名称" min-width="150" />
      <el-table-column prop="companyName" label="公司名称" min-width="120" />
      <el-table-column prop="location" label="工作地点" width="100" />
      <el-table-column prop="salaryRange" label="薪资" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="160">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="viewDetail(row)">
            查看
          </el-button>
          <el-button type="danger" size="small" @click="deleteJobHandler(row)">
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="职位详情" width="700px">
      <div v-if="selectedJob" class="job-detail">
        <h2>{{ selectedJob.title }}</h2>
        <p><strong>公司：</strong>{{ selectedJob.companyName }}</p>
        <p><strong>地点：</strong>{{ selectedJob.location }}</p>
        <p><strong>薪资：</strong>{{ selectedJob.salaryRange }}</p>
        <p><strong>类型：</strong>{{ selectedJob.jobType }}</p>
        <p><strong>经验要求：</strong>{{ selectedJob.experienceRequired }}</p>
        <p><strong>学历要求：</strong>{{ selectedJob.educationRequired }}</p>
        <div class="detail-section">
          <h3>职位描述</h3>
          <p>{{ selectedJob.description }}</p>
        </div>
        <div class="detail-section">
          <h3>任职要求</h3>
          <p>{{ selectedJob.requirements }}</p>
        </div>
        <div class="detail-section">
          <h3>福利待遇</h3>
          <p>{{ selectedJob.benefits }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllJobs, adminDeleteJob } from '@/api/admin'

const jobs = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const searchKeyword = ref('')

const detailDialogVisible = ref(false)
const selectedJob = ref(null)

const statusMap = {
  'ACTIVE': { text: '招聘中', type: 'success' },
  'PAUSED': { text: '已暂停', type: 'warning' },
  'CLOSED': { text: '已结束', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const fetchJobs = async () => {
  loading.value = true
  try {
    const response = await getAllJobs({
      page: currentPage.value - 1,
      size: pageSize.value,
      status: filterStatus.value,
      keyword: searchKeyword.value
    })
    jobs.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    console.error('获取职位列表失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  selectedJob.value = row
  detailDialogVisible.value = true
}

const deleteJobHandler = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该职位吗？此操作不可恢复', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminDeleteJob(row.id)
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

.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 25px;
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

.job-detail h2 {
  margin-bottom: 20px;
  color: #303133;
}

.job-detail p {
  margin-bottom: 10px;
  color: #606266;
}

.detail-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.detail-section h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 10px;
}

.detail-section p {
  line-height: 1.8;
}
</style>
