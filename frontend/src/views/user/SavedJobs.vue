<template>
  <div class="saved-jobs-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>收藏职位</h1>
      </div>
      
      <div class="job-list" v-loading="loading">
        <div class="job-grid" v-if="jobs.length > 0">
          <div
            v-for="job in jobs"
            :key="job.id"
            class="job-card-wrapper"
          >
            <job-card :job="job" />
            <el-button
              type="danger"
              text
              class="unsave-btn"
              @click.stop="unsaveJob(job.id)"
            >
              取消收藏
            </el-button>
          </div>
        </div>
        
        <el-empty v-else description="暂无收藏职位" />
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            :total="total"
            :page-size="pageSize"
            layout="prev, pager, next"
            @current-change="loadSavedJobs"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { savedJobApi } from '@/api'
import JobCard from '@/components/JobCard.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const loadSavedJobs = async () => {
  loading.value = true
  try {
    const res = await savedJobApi.getSavedJobs({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    jobs.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load saved jobs failed:', error)
  } finally {
    loading.value = false
  }
}

const unsaveJob = async (jobId) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏该职位吗？', '提示')
    
    await savedJobApi.unsave(jobId)
    ElMessage.success('已取消收藏')
    loadSavedJobs()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Unsave failed:', error)
    }
  }
}

onMounted(() => {
  loadSavedJobs()
})
</script>

<style lang="scss" scoped>
.saved-jobs-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .job-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
  }
  
  .job-card-wrapper {
    position: relative;
    
    .unsave-btn {
      position: absolute;
      top: 12px;
      right: 12px;
      z-index: 10;
    }
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
