<template>
  <div class="company-verify">
    <h1 class="page-title">企业审核</h1>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="filterStatus" placeholder="认证状态" clearable @change="fetchCompanies">
        <el-option label="待审核" value="PENDING" />
        <el-option label="已认证" value="VERIFIED" />
        <el-option label="未通过" value="REJECTED" />
      </el-select>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索公司名称"
        clearable
        style="width: 250px"
        @keyup.enter="fetchCompanies"
      >
        <template #append>
          <el-button @click="fetchCompanies">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 企业列表 -->
    <el-table :data="companies" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="companyName" label="公司名称" min-width="150" />
      <el-table-column prop="industry" label="行业" width="100" />
      <el-table-column prop="companySize" label="规模" width="120" />
      <el-table-column prop="location" label="所在地" width="100" />
      <el-table-column prop="verificationStatus" label="认证状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.verificationStatus)">
            {{ getStatusText(row.verificationStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="160">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="viewDetail(row)">
            查看
          </el-button>
          <template v-if="row.verificationStatus === 'PENDING'">
            <el-button type="success" size="small" @click="verifyCompany(row, 'VERIFIED')">
              通过
            </el-button>
            <el-button type="danger" size="small" @click="verifyCompany(row, 'REJECTED')">
              拒绝
            </el-button>
          </template>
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
    <el-dialog v-model="detailDialogVisible" title="企业详情" width="700px">
      <div v-if="selectedCompany" class="company-detail">
        <div class="detail-header">
          <el-avatar :size="80" :src="selectedCompany.companyLogo">
            <el-icon size="40"><OfficeBuilding /></el-icon>
          </el-avatar>
          <div class="header-info">
            <h2>{{ selectedCompany.companyName }}</h2>
            <el-tag :type="getStatusType(selectedCompany.verificationStatus)">
              {{ getStatusText(selectedCompany.verificationStatus) }}
            </el-tag>
          </div>
        </div>
        
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <p><strong>行业领域：</strong>{{ selectedCompany.industry || '未填写' }}</p>
            </el-col>
            <el-col :span="12">
              <p><strong>公司规模：</strong>{{ selectedCompany.companySize || '未填写' }}</p>
            </el-col>
            <el-col :span="12">
              <p><strong>公司类型：</strong>{{ selectedCompany.companyType || '未填写' }}</p>
            </el-col>
            <el-col :span="12">
              <p><strong>所在地：</strong>{{ selectedCompany.location || '未填写' }}</p>
            </el-col>
          </el-row>
        </div>

        <div class="detail-section">
          <h3>联系信息</h3>
          <p><strong>联系人：</strong>{{ selectedCompany.contactName || '未填写' }}</p>
          <p><strong>联系电话：</strong>{{ selectedCompany.contactPhone || '未填写' }}</p>
          <p><strong>联系邮箱：</strong>{{ selectedCompany.contactEmail || '未填写' }}</p>
          <p><strong>详细地址：</strong>{{ selectedCompany.address || '未填写' }}</p>
        </div>

        <div class="detail-section">
          <h3>公司介绍</h3>
          <p>{{ selectedCompany.companyDescription || '暂无介绍' }}</p>
        </div>

        <div class="detail-section" v-if="selectedCompany.businessLicense">
          <h3>营业执照</h3>
          <el-image
            :src="selectedCompany.businessLicense"
            :preview-src-list="[selectedCompany.businessLicense]"
            fit="contain"
            style="max-width: 100%; max-height: 300px;"
          />
        </div>

        <div class="detail-actions" v-if="selectedCompany.verificationStatus === 'PENDING'">
          <el-button type="success" size="large" @click="verifyCompany(selectedCompany, 'VERIFIED')">
            通过认证
          </el-button>
          <el-button type="danger" size="large" @click="verifyCompany(selectedCompany, 'REJECTED')">
            拒绝认证
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCompanies, verifyCompany as verifyCompanyApi } from '@/api/admin'

const companies = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const searchKeyword = ref('')

const detailDialogVisible = ref(false)
const selectedCompany = ref(null)

const statusMap = {
  'PENDING': { text: '待审核', type: 'warning' },
  'VERIFIED': { text: '已认证', type: 'success' },
  'REJECTED': { text: '未通过', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const fetchCompanies = async () => {
  loading.value = true
  try {
    const response = await getCompanies({
      page: currentPage.value - 1,
      size: pageSize.value,
      status: filterStatus.value,
      keyword: searchKeyword.value
    })
    companies.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    console.error('获取企业列表失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  selectedCompany.value = row
  detailDialogVisible.value = true
}

const verifyCompany = async (row, status) => {
  const action = status === 'VERIFIED' ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定要${action}该企业的认证申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await verifyCompanyApi(row.id, status)
    ElMessage.success(`${action}成功`)
    detailDialogVisible.value = false
    fetchCompanies()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
    }
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchCompanies()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchCompanies()
}

onMounted(() => {
  fetchCompanies()
})
</script>

<style scoped>
.company-verify {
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

.company-detail .detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 25px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.company-detail .header-info h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.company-detail .detail-section {
  margin-bottom: 25px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.company-detail .detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.company-detail h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 15px;
}

.company-detail p {
  color: #606266;
  margin-bottom: 10px;
}

.detail-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
