<template>
  <div class="admin-users-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>用户管理</h1>
      </div>
      
      <div class="card">
        <el-table :data="users" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="email" label="邮箱" width="200" />
          <el-table-column prop="role" label="角色" width="120">
            <template #default="{ row }">
              <el-tag :type="getRoleType(row.role)" size="small">
                {{ getRoleText(row.role) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="注册时间" width="120">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'ACTIVE'"
                text
                type="warning"
                @click="updateStatus(row.id, 'BANNED')"
              >
                禁用
              </el-button>
              <el-button
                v-else-if="row.status === 'BANNED'"
                text
                type="success"
                @click="updateStatus(row.id, 'ACTIVE')"
              >
                启用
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
            @current-change="loadUsers"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await userApi.getAllUsers({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    users.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('Load users failed:', error)
  } finally {
    loading.value = false
  }
}

const updateStatus = async (id, status) => {
  try {
    await userApi.updateUserStatus(id, status)
    ElMessage.success('状态已更新')
    loadUsers()
  } catch (error) {
    console.error('Update status failed:', error)
  }
}

const getRoleType = (role) => {
  const types = { ADMIN: 'danger', EMPLOYER: 'warning', JOB_SEEKER: '' }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = { ADMIN: '管理员', EMPLOYER: '雇主', JOB_SEEKER: '求职者' }
  return texts[role] || role
}

const getStatusType = (status) => {
  const types = { ACTIVE: 'success', INACTIVE: 'info', BANNED: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { ACTIVE: '正常', INACTIVE: '未激活', BANNED: '已禁用' }
  return texts[status] || status
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : ''
}

onMounted(() => {
  loadUsers()
})
</script>

<style lang="scss" scoped>
.admin-users-page {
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
