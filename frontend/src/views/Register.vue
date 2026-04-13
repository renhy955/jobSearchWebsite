<template>
  <div class="auth-page">
    <div class="auth-container">
      <div class="auth-card">
        <h1>注册</h1>
        <p class="subtitle">创建账户，开启您的职业之旅</p>
        
        <el-form :model="registerForm" :rules="rules" ref="formRef" @submit.prevent="handleRegister">
          <el-row :gutter="15">
            <el-col :span="12">
              <el-form-item prop="firstName">
                <el-input
                  v-model="registerForm.firstName"
                  placeholder="名"
                  size="large"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="lastName">
                <el-input
                  v-model="registerForm.lastName"
                  placeholder="姓"
                  size="large"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              type="email"
              placeholder="邮箱地址"
              size="large"
              prefix-icon="Message"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="phone">
            <el-input
              v-model="registerForm.phone"
              placeholder="手机号码"
              size="large"
              prefix-icon="Phone"
            />
          </el-form-item>
          
          <el-form-item prop="userRole">
            <el-radio-group v-model="registerForm.userRole" size="large">
              <el-radio value="JOB_SEEKER">求职者</el-radio>
              <el-radio value="EMPLOYER">雇主</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" size="large" style="width: 100%" @click="handleRegister" :loading="loading">
              注册
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="auth-footer">
          已有账户？<router-link to="/login">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref()
const loading = ref(false)
const registerForm = ref({
  firstName: '',
  lastName: '',
  email: '',
  password: '',
  phone: '',
  userRole: 'JOB_SEEKER'
})

const rules = {
  firstName: [{ required: true, message: '请输入名', trigger: 'blur' }],
  lastName: [{ required: true, message: '请输入姓', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  userRole: [{ required: true, message: '请选择用户角色', trigger: 'change' }]
}

const handleRegister = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    await authStore.register(registerForm.value)
    ElMessage.success('注册成功！')
    router.push('/')
  } catch (error) {
    ElMessage.error('注册失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - 144px);
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  padding: 40px 0;
}

.auth-container {
  width: 100%;
  max-width: 500px;
  padding: 0 20px;
}

.auth-card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.auth-card h1 {
  text-align: center;
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.subtitle {
  text-align: center;
  color: #909399;
  margin-bottom: 30px;
}

.auth-footer {
  text-align: center;
  margin-top: 20px;
  color: #606266;
}

.auth-footer a {
  color: #409eff;
  text-decoration: none;
}
</style>
