<template>
  <div class="company-list-page">
    <NavBar />
    
    <div class="page-container">
      <!-- 搜索区域 -->
      <div class="search-section">
        <h1>发现优秀企业</h1>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索公司名称"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
      </div>

      <!-- 公司列表 -->
      <div class="content-section">
        <div class="result-header">
          <span class="result-count">共找到 {{ total }} 家企业</span>
        </div>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" v-for="company in companies" :key="company.id">
            <div class="company-card" @click="goToDetail(company.id)">
              <div class="company-header">
                <el-avatar :size="60" :src="company.companyLogo">
                  <el-icon size="30"><OfficeBuilding /></el-icon>
                </el-avatar>
                <div class="company-info">
                  <h3 class="company-name">{{ company.companyName }}</h3>
                  <el-tag v-if="company.verificationStatus === 'VERIFIED'" type="success" size="small">
                    已认证
                  </el-tag>
                </div>
              </div>
              <div class="company-tags">
                <el-tag size="small" type="info">{{ company.industry || '其他行业' }}</el-tag>
                <el-tag size="small" type="info">{{ company.companySize || '规模未知' }}</el-tag>
                <el-tag size="small" type="info">{{ company.companyType || '其他类型' }}</el-tag>
              </div>
              <div class="company-location">
                <el-icon><Location /></el-icon>
                <span>{{ company.location || '地址未知' }}</span>
              </div>
              <div class="company-desc" v-if="company.companyDescription">
                {{ truncateText(company.companyDescription, 80) }}
              </div>
            </div>
          </el-col>
        </el-row>

        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[9, 18, 36]"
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
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import { getCompanyList } from '@/api/companies'

const router = useRouter()
const companies = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(9)
const total = ref(0)
const loading = ref(false)

const fetchCompanies = async () => {
  loading.value = true
  try {
    const response = await getCompanyList({
      page: currentPage.value - 1,
      size: pageSize.value,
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

const handleSearch = () => {
  currentPage.value = 1
  fetchCompanies()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchCompanies()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchCompanies()
}

const goToDetail = (id) => {
  router.push(`/companies/${id}`)
}

const truncateText = (text, length) => {
  if (!text) return ''
  return text.length > length ? text.substring(0, length) + '...' : text
}

onMounted(() => {
  fetchCompanies()
})
</script>

<style scoped>
.company-list-page {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.search-section {
  background: linear-gradient(135deg, #409EFF 0%, #36cfc9 100%);
  border-radius: 8px;
  padding: 50px 30px;
  text-align: center;
  color: #fff;
  margin-bottom: 30px;
}

.search-section h1 {
  font-size: 32px;
  margin-bottom: 25px;
}

.search-box {
  max-width: 500px;
  margin: 0 auto;
}

.search-box :deep(.el-input__inner) {
  height: 50px;
}

.content-section {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.result-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.result-count {
  color: #606266;
  font-size: 14px;
}

.company-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  height: calc(100% - 20px);
}

.company-card:hover {
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
  border-color: #409EFF;
  transform: translateY(-3px);
}

.company-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.company-name {
  font-size: 18px;
  color: #303133;
  margin: 0 0 5px 0;
}

.company-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.company-location {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 10px;
}

.company-desc {
  color: #909399;
  font-size: 13px;
  line-height: 1.6;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
