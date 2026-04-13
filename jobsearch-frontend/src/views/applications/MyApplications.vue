<template>
  <div class="applications-page">
    <NavBar />
    
    <div class="page-container">
      <div class="page-header">
        <h1>我的申请</h1>
        <p>查看您投递的所有职位申请</p>
      </div>

      <div class="applications-list">
        <el-empty v-if="applications.length === 0" description="暂无申请记录" />
        
        <div v-else class="application-cards">
          <div
            v-for="app in applications"
            :key="app.id"
            class="application-card"
            @click="goToJobDetail(app.jobId)"
          >
            <div class="app-header">
              <h3 class="job-title">{{ app.jobTitle }}</h3>
              <el-tag :type="getStatusType(app.status)">
                {{ getStatusText(app.status) }}
              </el-tag>
            </div>
            <div class="company-info">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ app.companyName }}</span>
            </div>
            <div class="job-info">
              <span><el-icon><Location /></el-icon> {{ app.location }}</span>
              <span><el-icon><Money /></el-icon> {{ app.salaryRange }}</span>
            </div>
            <div class="app-footer">
              <span class="apply-time">申请时间：{{ formatDate(app.createdAt) }}</span>
              <el-button
                v-if="app.status === 'PENDING'"
                type="danger"
                size="small"
                @click.stop="withdrawApp(app.id)"
              >
                撤回申请
              </el-button>
            </div>
          </div>
        </div>

        <div class="pagination" v-if="total > 0">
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
    </div>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import { getMyApplications, withdrawApplication } from '@/api/applications'

const router = useRouter()
const applications = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

const statusMap = {
  'PENDING': { text: '待处理', type: 'warning' },
  'REVIEWING': { text: '审核中', type: 'primary' },
  'INTERVIEW': { text: '面试邀请', type: 'success' },
  'OFFER': { text: '已录用', type: 'success' },
  'REJECTED': { text: '未通过', type: 'danger' },
  'WITHDRAWN': { text: '已撤回', type: 'info' }
}

const getStatusText = (status) => {
  return statusMap[status]?.text || status
}

const getStatusType = (status) => {
  return statusMap[status]?.type || 'info'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const fetchApplications = async () => {
  loading.value = true
  try {
    const response = await getMyApplications({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    applications.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    console.error('获取申请列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToJobDetail = (jobId) => {
  router.push(`/jobs/${jobId}`)
}

const withdrawApp = async (id) => {
  try {
    await ElMessageBox.confirm('确定要撤回此申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await withdrawApplication(id)
    ElMessage.success('申请已撤回')
    fetchApplications()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤回失败:', error)
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchApplications()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchApplications()
}

onMounted(() => {
  fetchApplications()
})
</script>

<style scoped>
.applications-page {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  color: #909399;
}

.applications-list {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.application-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.application-card:hover {
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  border-color: #409EFF;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.job-title {
  font-size: 18px;
  color: #303133;
  margin: 0;
}

.company-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  margin-bottom: 10px;
}

.job-info {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 15px;
}

.job-info span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.app-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.apply-time {
  color: #909399;
  font-size: 13px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
