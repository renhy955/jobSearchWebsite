<template>
  <div class="profile-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>个人中心</h1>
      </div>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <div class="card">
            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-width="100px"
              style="max-width: 500px"
            >
              <el-form-item label="头像">
                <el-avatar :size="80" :src="form.avatar">
                  {{ userStore.userInitials }}
                </el-avatar>
              </el-form-item>
              
              <el-form-item label="用户名">
                <el-input :value="userStore.user?.username" disabled />
              </el-form-item>
              
              <el-form-item label="邮箱">
                <el-input :value="userStore.user?.email" disabled />
              </el-form-item>
              
              <el-form-item label="姓名" prop="firstName">
                <el-input v-model="form.firstName" placeholder="名" />
              </el-form-item>
              
              <el-form-item prop="lastName">
                <el-input v-model="form.lastName" placeholder="姓" />
              </el-form-item>
              
              <el-form-item label="电话" prop="phone">
                <el-input v-model="form.phone" placeholder="联系电话" />
              </el-form-item>
              
              <el-form-item label="个人简介" prop="bio">
                <el-input
                  v-model="form.bio"
                  type="textarea"
                  :rows="4"
                  placeholder="简单介绍一下自己..."
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="saveProfile" :loading="loading">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="技能标签" name="skills">
          <div class="card">
            <h3>我的技能</h3>
            <div class="skills-section">
              <div class="current-skills">
                <el-tag
                  v-for="skill in selectedSkills"
                  :key="skill.id"
                  closable
                  @close="removeSkill(skill)"
                  class="skill-tag"
                >
                  {{ skill.name }}
                </el-tag>
                <span v-if="!selectedSkills.length" class="empty-text">
                  暂无技能标签
                </span>
              </div>
              
              <el-divider />
              
              <div class="add-skills">
                <el-select
                  v-model="skillToAdd"
                  filterable
                  remote
                  reserve-keyword
                  placeholder="搜索并添加技能"
                  :remote-method="searchSkills"
                  :loading="skillLoading"
                  @change="addSkill"
                >
                  <el-option
                    v-for="skill in skillOptions"
                    :key="skill.id"
                    :label="skill.name"
                    :value="skill.id"
                  />
                </el-select>
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <div class="card">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
              style="max-width: 400px"
            >
              <el-form-item label="原密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="changePassword" :loading="pwdLoading">
                  修改密码
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { userApi, commonApi } from '@/api'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const activeTab = ref('info')
const loading = ref(false)
const pwdLoading = ref(false)
const skillLoading = ref(false)
const formRef = ref()
const passwordFormRef = ref()

const form = reactive({
  firstName: userStore.user?.firstName || '',
  lastName: userStore.user?.lastName || '',
  phone: userStore.user?.phone || '',
  avatar: userStore.user?.avatar || '',
  bio: userStore.user?.bio || ''
})

const rules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  bio: [
    { max: 500, message: '个人简介不能超过500字', trigger: 'blur' }
  ]
}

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

const selectedSkills = ref([])
const skillOptions = ref([])
const skillToAdd = ref(null)

const saveProfile = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await userStore.updateProfile(form)
      ElMessage.success('保存成功')
    } catch (error) {
      console.error('Save profile failed:', error)
    } finally {
      loading.value = false
    }
  })
}

const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    pwdLoading.value = true
    try {
      await userApi.changePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      ElMessage.success('密码修改成功')
      passwordFormRef.value.resetFields()
    } catch (error) {
      console.error('Change password failed:', error)
    } finally {
      pwdLoading.value = false
    }
  })
}

const searchSkills = async (keyword) => {
  if (!keyword) {
    skillOptions.value = []
    return
  }
  
  skillLoading.value = true
  try {
    const res = await commonApi.searchSkills(keyword)
    skillOptions.value = res.data || []
  } catch (error) {
    console.error('Search skills failed:', error)
  } finally {
    skillLoading.value = false
  }
}

const addSkill = async (skillId) => {
  if (!skillId) return
  
  const skill = skillOptions.value.find(s => s.id === skillId)
  if (skill && !selectedSkills.value.find(s => s.id === skillId)) {
    selectedSkills.value.push(skill)
    await updateSkills()
  }
  skillToAdd.value = null
}

const removeSkill = async (skill) => {
  selectedSkills.value = selectedSkills.value.filter(s => s.id !== skill.id)
  await updateSkills()
}

const updateSkills = async () => {
  try {
    await userApi.updateSkills(selectedSkills.value.map(s => s.id))
    ElMessage.success('技能更新成功')
  } catch (error) {
    console.error('Update skills failed:', error)
  }
}

onMounted(() => {
  selectedSkills.value = userStore.user?.skills || []
})
</script>

<style lang="scss" scoped>
.profile-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
  
  .skills-section {
    .current-skills {
      min-height: 40px;
      
      .skill-tag {
        margin-right: 8px;
        margin-bottom: 8px;
      }
      
      .empty-text {
        color: var(--text-secondary);
      }
    }
    
    .add-skills {
      max-width: 300px;
    }
  }
}
</style>
