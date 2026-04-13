<template>
  <div class="system-settings">
    <h1 class="page-title">系统设置</h1>

    <el-form
      ref="formRef"
      :model="form"
      label-width="150px"
      class="settings-form"
    >
      <el-card class="form-card">
        <template #header>
          <span>网站信息</span>
        </template>
        
        <el-form-item label="网站名称">
          <el-input v-model="form.siteName" placeholder="请输入网站名称" />
        </el-form-item>

        <el-form-item label="网站Logo">
          <el-upload
            class="avatar-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
          >
            <img v-if="form.siteLogo" :src="form.siteLogo" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="网站描述">
          <el-input
            v-model="form.siteDescription"
            type="textarea"
            :rows="3"
            placeholder="请输入网站描述"
          />
        </el-form-item>

        <el-form-item label="联系邮箱">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>功能设置</span>
        </template>

        <el-form-item label="用户注册">
          <el-switch
            v-model="form.allowRegistration"
            active-text="允许"
            inactive-text="禁止"
          />
        </el-form-item>

        <el-form-item label="企业认证">
          <el-switch
            v-model="form.requireCompanyVerification"
            active-text="需要认证"
            inactive-text="无需认证"
          />
        </el-form-item>

        <el-form-item label="职位审核">
          <el-switch
            v-model="form.requireJobApproval"
            active-text="需要审核"
            inactive-text="无需审核"
          />
        </el-form-item>

        <el-form-item label="每日申请限制">
          <el-input-number v-model="form.dailyApplyLimit" :min="1" :max="100" />
        </el-form-item>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>邮件设置</span>
        </template>

        <el-form-item label="SMTP服务器">
          <el-input v-model="form.smtpHost" placeholder="如：smtp.example.com" />
        </el-form-item>

        <el-form-item label="SMTP端口">
          <el-input-number v-model="form.smtpPort" :min="1" :max="65535" />
        </el-form-item>

        <el-form-item label="发件人邮箱">
          <el-input v-model="form.smtpUsername" placeholder="请输入发件人邮箱" />
        </el-form-item>

        <el-form-item label="发件人密码">
          <el-input v-model="form.smtpPassword" type="password" placeholder="请输入发件人密码" />
        </el-form-item>

        <el-form-item label="启用SSL">
          <el-switch v-model="form.smtpSsl" />
        </el-form-item>
      </el-card>

      <div class="form-actions">
        <el-button type="primary" size="large" @click="saveSettings" :loading="saving">
          保存设置
        </el-button>
        <el-button size="large" @click="resetSettings">重置</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSettings, updateSettings } from '@/api/admin'

const formRef = ref(null)
const saving = ref(false)

const form = reactive({
  siteName: '求职招聘网',
  siteLogo: '',
  siteDescription: '',
  contactEmail: '',
  allowRegistration: true,
  requireCompanyVerification: true,
  requireJobApproval: false,
  dailyApplyLimit: 10,
  smtpHost: '',
  smtpPort: 587,
  smtpUsername: '',
  smtpPassword: '',
  smtpSsl: true
})

const handleLogoSuccess = (response) => {
  form.siteLogo = response.data
  ElMessage.success('Logo上传成功')
}

const fetchSettings = async () => {
  try {
    const response = await getSettings()
    if (response.data) {
      Object.keys(form).forEach(key => {
        if (response.data[key] !== undefined) {
          form[key] = response.data[key]
        }
      })
    }
  } catch (error) {
    console.error('获取设置失败:', error)
  }
}

const saveSettings = async () => {
  saving.value = true
  try {
    await updateSettings(form)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const resetSettings = () => {
  fetchSettings()
}

onMounted(() => {
  fetchSettings()
})
</script>

<style scoped>
.system-settings {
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

.form-card {
  margin-bottom: 20px;
}

.form-card :deep(.el-card__header) {
  font-weight: bold;
  color: #303133;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 120px;
  height: 120px;
}

.avatar-uploader:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: cover;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
