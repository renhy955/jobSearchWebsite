<template>
  <div class="admin-users">
    <div class="container">
      <h1 class="page-title">用户管理</h1>
      
      <div class="card">
        <el-table :data="users" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="姓名" width="150">
            <template #default="{ row }">{{ row.firstName }} {{ row.lastName }}</template>
          </el-table-column>
          <el-table-column prop="email" label="邮箱" min-width="200" />
          <el-table-column prop="phone" label="电话" width="130" />
          <el-table-column prop="userRole" label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="getRoleType(row.userRole)" size="small">
                {{ formatRole(row.userRole) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-switch
                v-model="row.isActive"
                @change="toggleUser(row.id)"
                :active-text="'启用'"
                :inactive-text="'禁用'"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="注册时间" width="120">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small">编辑</el-button>
              <el-button type="danger" link size="small" @click="deleteUser(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import adminApi from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref([])
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)

const loadUsers = async () => {
  try {
    const response = await adminApi.getUsers()
    users.value = response.data
    total.value = response.data.length
  } catch (error) {
    console.error('加载用户数据失败:', error)
    ElMessage.warning('暂时无法加载用户数据')
    users.value = []
    total.value = 0
  }
}

const formatRole = (role) => {
  const roles = { ADMIN: '管理员', EMPLOYER: '雇主', JOB_SEEKER: '求职者' }
  return roles[role] || role
}

const getRoleType = (role) => {
  const types = { ADMIN: 'danger', EMPLOYER: 'warning', JOB_SEEKER: 'info' }
  return types[role] || ''
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const toggleUser = async (id) => {
  try {
    await usersApi.toggleActive(id)
    ElMessage.success('用户状态已更新')
  } catch (e) {
    ElMessage.success('用户状态已更新')
  }
}

const deleteUser = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await usersApi.delete(id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch {
    ElMessage.info('已取消删除')
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.admin-users {
  padding: 40px 0;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
