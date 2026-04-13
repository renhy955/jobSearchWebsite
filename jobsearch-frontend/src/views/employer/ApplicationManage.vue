<template>
  <div class="application-manage">
    <h1 class="page-title">申请管理</h1>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="申请状态" clearable @change="fetchApplications">
        <el-option label="待处理" value="PENDING" />
        <el-option label="审核中" value="REVIEWING" />
        <el-option label="面试邀请" value="INTERVIEW" />
        <el-option label="已录用" value="OFFER" />
        <el-option label="未通过" value="REJECTED" />
      </el-select>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索求职者姓名"
        clearable
        style="width: 250px"
        @keyup.enter="fetchApplications"
      >
        <template #append>
          <el-button @click="fetchApplications">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 申请列表 -->
    <el-table :data="applications" v-loading="loading" style="width: 100%">
      <el-table-column prop="applicantName" label="求职者" width="120" />
      <el-table-column prop="jobTitle" label="申请职位" min-width="150" />
      <el-table-column prop="applicantEducation" label="学历" width="100" />
      <el-table-column prop="applicantExperience" label="经验" width="100" />
      <el-table-column prop="createdAt" label="申请时间" width="160">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="viewDetail(row)">
            查看
          </el-button>
          <el-button type="success" size="small" @click="updateStatus(row)" v-if="row.status === 'PENDING'">
            处理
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
    <el-dialog
      v-model="detailDialogVisible"
      title="申请详情"
      width="600px"
    >
      <div v-if="selectedApplication" class="application-detail">
        <div class="detail-section">
          <h3>求职者信息</h3>
          <p><strong>姓名：</strong>{{ selectedApplication.applicantName }}</p>
          <p><strong>邮箱：</strong>{{ selectedApplication.applicantEmail }}</p>
          <p><strong>电话：</strong>{{ selectedApplication.applicantPhone || '未填写' }}</p>
          <p><strong>学历：</strong>{{ selectedApplication.applicantEducation || '未填写' }}</p>
          <p><strong>经验：</strong>{{ selectedApplication.applicantExperience || '未填写' }}</p>
        </div>
        <div class="detail-section">
          <h3>申请职位</h3>
          <p><strong>职位名称：</strong>{{ selectedApplication.jobTitle }}</p>
        </div>
        <div class="detail-section" v-if="selectedApplication.coverLetter">
          <h3>求职信</h3>
          <p class="cover-letter">{{ selectedApplication.coverLetter }}</p>
        </div>
        <div class="detail-section" v-if="selectedApplication.resumeUrl">
          <h3>简历</h3>
          <el-button type="primary" link @click="downloadResume">
            <el-icon><Download /></el-icon> 下载简历
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog
      v-model="statusDialogVisible"
      title="处理申请"
      width="500px"
    >
      <el-form :model="statusForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="statusForm.status">
            <el-radio label="REVIEWING">进入审核</el-radio>
            <el-radio label="INTERVIEW">邀请面试</el-radio>
            <el-radio label="OFFER">录用</el-radio>
            <el-radio label="REJECTED">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="反馈信息">
          <el-input
            v-model="statusForm.feedback"
            type="textarea"
            :rows="4"
            placeholder="请输入反馈信息（可选）..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStatus" :loading="updating">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getReceivedApplications, updateApplicationStatus } from '@/api/applications'

const applications = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const searchKeyword = ref('')

const detailDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const selectedApplication = ref(null)
const updating = ref(false)

const statusForm = reactive({
  status: '',
  feedback: ''
})

const statusMap = {
  'PENDING': { text: '待处理', type: 'warning' },
  'REVIEWING': { text: '审核中', type: 'primary' },
  'INTERVIEW': { text: '面试邀请', type: 'success' },
  'OFFER': { text: '已录用', type: 'success' },
  'REJECTED': { text: '未通过', type: 'danger' },
  'WITHDRAWN': { text: '已撤回', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const fetchApplications = async () => {
  loading.value = true
  try {
    const response = await getReceivedApplications({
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

const viewDetail = (row) => {
  selectedApplication.value = row
  detailDialogVisible.value = true
}

const updateStatus = (row) => {
  selectedApplication.value = row
  statusForm.status = 'REVIEWING'
  statusForm.feedback = ''
  statusDialogVisible.value = true
}

const submitStatus = async () => {
  if (!selectedApplication.value) return
  
  updating.value = true
  try {
    await updateApplicationStatus(selectedApplication.value.id, {
      status: statusForm.status,
      employerFeedback: statusForm.feedback
    })
    ElMessage.success('处理成功')
    statusDialogVisible.value = false
    fetchApplications()
  } catch (error) {
    console.error('处理失败:', error)
  } finally {
    updating.value = false
  }
}

const downloadResume = () => {
  if (selectedApplication.value?.resumeUrl) {
    window.open(selectedApplication.value.resumeUrl, '_blank')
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
.application-manage {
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

.application-detail .detail-section {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.application-detail .detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.application-detail h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 15px;
}

.application-detail p {
  color: #606266;
  margin-bottom: 10px;
}

.cover-letter {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  line-height: 1.8;
}
</style>
