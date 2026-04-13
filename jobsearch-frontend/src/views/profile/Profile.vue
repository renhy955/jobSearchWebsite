<template>
  <div class="profile-page">
    <NavBar />
    
    <div class="page-container">
      <el-row :gutter="30">
        <!-- 左侧菜单 -->
        <el-col :xs="24" :md="6">
          <div class="profile-menu">
            <div class="menu-header">
              <el-avatar :size="64" :src="userStore.userInfo?.avatar">
                <el-icon size="32"><User /></el-icon>
              </el-avatar>
              <h3>{{ userStore.userInfo?.username }}</h3>
              <p>{{ roleText }}</p>
            </div>
            <el-menu
              :default-active="activeMenu"
              class="menu-list"
              @select="handleMenuSelect"
            >
              <el-menu-item index="basic">
                <el-icon><User /></el-icon>
                <span>基本信息</span>
              </el-menu-item>
              <el-menu-item index="profile">
                <el-icon><Document /></el-icon>
                <span>个人资料</span>
              </el-menu-item>
              <el-menu-item index="password">
                <el-icon><Lock /></el-icon>
                <span>修改密码</span>
              </el-menu-item>
            </el-menu>
          </div>
        </el-col>

        <!-- 右侧内容 -->
        <el-col :xs="24" :md="18">
          <div class="profile-content">
            <!-- 基本信息 -->
            <div v-if="activeMenu === 'basic'" class="content-section">
              <h2 class="section-title">基本信息</h2>
              <el-form
                ref="basicFormRef"
                :model="basicForm"
                :rules="basicRules"
                label-width="100px"
              >
                <el-form-item label="用户名">
                  <el-input v-model="basicForm.username" disabled />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="basicForm.email" disabled />
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="basicForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveBasicInfo" :loading="saving">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 个人资料（仅求职者） -->
            <div v-if="activeMenu === 'profile' && userStore.isJobSeeker" class="content-section">
              <h2 class="section-title">个人资料</h2>
              <el-form
                ref="profileFormRef"
                :model="profileForm"
                label-width="100px"
              >
                <el-form-item label="性别">
                  <el-radio-group v-model="profileForm.gender">
                    <el-radio label="男">男</el-radio>
                    <el-radio label="女">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="出生日期">
                  <el-date-picker
                    v-model="profileForm.birthDate"
                    type="date"
                    placeholder="选择日期"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
                <el-form-item label="所在地">
                  <el-input v-model="profileForm.location" placeholder="请输入所在地" />
                </el-form-item>
                <el-form-item label="学历">
                  <el-select v-model="profileForm.education" placeholder="请选择学历">
                    <el-option label="高中及以下" value="高中及以下" />
                    <el-option label="大专" value="大专" />
                    <el-option label="本科" value="本科" />
                    <el-option label="硕士" value="硕士" />
                    <el-option label="博士" value="博士" />
                  </el-select>
                </el-form-item>
                <el-form-item label="毕业院校">
                  <el-input v-model="profileForm.school" placeholder="请输入毕业院校" />
                </el-form-item>
                <el-form-item label="专业">
                  <el-input v-model="profileForm.major" placeholder="请输入专业" />
                </el-form-item>
                <el-form-item label="工作经验">
                  <el-select v-model="profileForm.workExperience" placeholder="请选择工作经验">
                    <el-option label="应届生" value="应届生" />
                    <el-option label="1年以内" value="1年以内" />
                    <el-option label="1-3年" value="1-3年" />
                    <el-option label="3-5年" value="3-5年" />
                    <el-option label="5-10年" value="5-10年" />
                    <el-option label="10年以上" value="10年以上" />
                  </el-select>
                </el-form-item>
                <el-form-item label="技能特长">
                  <el-input
                    v-model="profileForm.skills"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入您的技能特长，如：Java, Python, Vue.js..."
                  />
                </el-form-item>
                <el-form-item label="自我介绍">
                  <el-input
                    v-model="profileForm.selfIntroduction"
                    type="textarea"
                    :rows="4"
                    placeholder="请简要介绍自己..."
                  />
                </el-form-item>
                <el-form-item label="期望职位">
                  <el-input v-model="profileForm.expectedPosition" placeholder="请输入期望职位" />
                </el-form-item>
                <el-form-item label="期望薪资">
                  <el-input v-model="profileForm.expectedSalary" placeholder="如：10K-15K" />
                </el-form-item>
                <el-form-item label="期望城市">
                  <el-input v-model="profileForm.expectedLocation" placeholder="请输入期望工作城市" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveProfile" :loading="saving">
                    保存资料
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 修改密码 -->
            <div v-if="activeMenu === 'password'" class="content-section">
              <h2 class="section-title">修改密码</h2>
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="100px"
              >
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input
                    v-model="passwordForm.oldPassword"
                    type="password"
                    placeholder="请输入原密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="changePassword" :loading="saving">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import AppFooter from '@/components/AppFooter.vue'
import { useUserStore } from '@/stores/user'
import { updateUser, changePassword } from '@/api/auth'
import { getJobSeekerProfile, updateJobSeekerProfile } from '@/api/profile'

const userStore = useUserStore()
const activeMenu = ref('basic')
const saving = ref(false)

const roleText = computed(() => {
  const roles = {
    'JOB_SEEKER': '求职者',
    'EMPLOYER': '企业用户',
    'ADMIN': '管理员'
  }
  return roles[userStore.userRole] || '用户'
})

// 基本信息表单
const basicFormRef = ref(null)
const basicForm = reactive({
  username: '',
  email: '',
  realName: '',
  phone: ''
})

const basicRules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 个人资料表单
const profileFormRef = ref(null)
const profileForm = reactive({
  gender: '',
  birthDate: '',
  location: '',
  education: '',
  school: '',
  major: '',
  workExperience: '',
  skills: '',
  selfIntroduction: '',
  expectedPosition: '',
  expectedSalary: '',
  expectedLocation: ''
})

// 密码表单
const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleMenuSelect = (index) => {
  activeMenu.value = index
}

const initData = async () => {
  // 初始化基本信息
  const userInfo = userStore.userInfo
  if (userInfo) {
    basicForm.username = userInfo.username
    basicForm.email = userInfo.email
    basicForm.realName = userInfo.realName || ''
    basicForm.phone = userInfo.phone || ''
  }

  // 初始化个人资料
  if (userStore.isJobSeeker) {
    try {
      const response = await getJobSeekerProfile()
      if (response.data) {
        Object.assign(profileForm, response.data)
      }
    } catch (error) {
      console.error('获取个人资料失败:', error)
    }
  }
}

const saveBasicInfo = async () => {
  if (!basicFormRef.value) return

  await basicFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        await updateUser({
          realName: basicForm.realName,
          phone: basicForm.phone
        })
        ElMessage.success('保存成功')
        userStore.fetchUserInfo()
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        saving.value = false
      }
    }
  })
}

const saveProfile = async () => {
  saving.value = true
  try {
    await updateJobSeekerProfile(profileForm)
    ElMessage.success('资料保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const changePasswordHandler = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        await changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        ElMessage.success('密码修改成功')
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
      } catch (error) {
        console.error('修改密码失败:', error)
      } finally {
        saving.value = false
      }
    }
  })
}

onMounted(() => {
  initData()
})
</script>

<style scoped>
.profile-page {
  padding-top: 60px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.profile-menu {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.menu-header {
  padding: 30px;
  text-align: center;
  background: linear-gradient(135deg, #409EFF 0%, #36cfc9 100%);
  color: #fff;
}

.menu-header h3 {
  margin: 15px 0 5px;
  font-size: 18px;
}

.menu-header p {
  opacity: 0.9;
  font-size: 14px;
}

.menu-list {
  border: none;
}

.profile-content {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid #409EFF;
}

.content-section :deep(.el-input),
.content-section :deep(.el-select),
.content-section :deep(.el-textarea) {
  width: 100%;
  max-width: 400px;
}

@media (max-width: 768px) {
  .profile-menu {
    margin-bottom: 20px;
  }
}
</style>
