<template>
  <div class="company-profile">
    <h1 class="page-title">企业资料</h1>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="profile-form"
      v-loading="loading"
    >
      <el-card class="form-card">
        <template #header>
          <span>基本信息</span>
        </template>

        <el-form-item label="公司Logo">
          <el-upload
            class="avatar-uploader"
            action="/api/upload"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
          >
            <img v-if="form.companyLogo" :src="form.companyLogo" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司名称" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="行业领域" prop="industry">
              <el-select v-model="form.industry" placeholder="请选择行业" style="width: 100%">
                <el-option label="互联网" value="互联网" />
                <el-option label="金融" value="金融" />
                <el-option label="教育" value="教育" />
                <el-option label="医疗" value="医疗" />
                <el-option label="制造" value="制造" />
                <el-option label="房地产" value="房地产" />
                <el-option label="零售" value="零售" />
                <el-option label="物流" value="物流" />
                <el-option label="餐饮" value="餐饮" />
                <el-option label="娱乐" value="娱乐" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="公司规模" prop="companySize">
              <el-select v-model="form.companySize" placeholder="请选择规模" style="width: 100%">
                <el-option label="少于15人" value="少于15人" />
                <el-option label="15-50人" value="15-50人" />
                <el-option label="50-150人" value="50-150人" />
                <el-option label="150-500人" value="150-500人" />
                <el-option label="500-1000人" value="500-1000人" />
                <el-option label="1000-5000人" value="1000-5000人" />
                <el-option label="5000-10000人" value="5000-10000人" />
                <el-option label="10000人以上" value="10000人以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="公司类型" prop="companyType">
              <el-select v-model="form.companyType" placeholder="请选择类型" style="width: 100%">
                <el-option label="民营企业" value="民营企业" />
                <el-option label="国有企业" value="国有企业" />
                <el-option label="外资企业" value="外资企业" />
                <el-option label="合资企业" value="合资企业" />
                <el-option label="上市公司" value="上市公司" />
                <el-option label="创业公司" value="创业公司" />
                <el-option label="事业单位" value="事业单位" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="公司官网">
              <el-input v-model="form.website" placeholder="请输入官网地址" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>联系信息</span>
        </template>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="所在地" prop="location">
              <el-input v-model="form.location" placeholder="如：北京市" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="详细地址">
              <el-input v-model="form.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="联系人">
              <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="联系邮箱">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
      </el-card>

      <el-card class="form-card">
        <template #header>
          <span>公司介绍</span>
        </template>

        <el-form-item label="公司简介" prop="companyDescription">
          <el-input
            v-model="form.companyDescription"
            type="textarea"
            :rows="6"
            placeholder="请详细介绍公司的发展历程、业务范围、企业文化等..."
          />
        </el-form-item>

        <el-form-item label="营业执照">
          <el-upload
            action="/api/upload"
            :on-success="handleLicenseSuccess"
            :limit="1"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon> 上传营业执照
            </el-button>
          </el-upload>
          <div v-if="form.businessLicense" class="uploaded-file">
            <el-icon><Document /></el-icon>
            <span>已上传</span>
          </div>
        </el-form-item>
      </el-card>

      <div class="form-actions">
        <el-button type="primary" size="large" @click="submitForm" :loading="submitting">
          保存资料
        </el-button>
        <el-button size="large" @click="resetForm">重置</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getEmployerProfile, updateEmployerProfile } from '@/api/companies'

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

const form = reactive({
  companyName: '',
  companyLogo: '',
  industry: '',
  companySize: '',
  companyType: '',
  website: '',
  location: '',
  address: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  companyDescription: '',
  businessLicense: ''
})

const rules = {
  companyName: [
    { required: true, message: '请输入公司名称', trigger: 'blur' }
  ],
  industry: [
    { required: true, message: '请选择行业领域', trigger: 'change' }
  ]
}

const fetchProfile = async () => {
  loading.value = true
  try {
    const response = await getEmployerProfile()
    if (response.data) {
      Object.keys(form).forEach(key => {
        if (response.data[key] !== undefined && response.data[key] !== null) {
          form[key] = response.data[key]
        }
      })
    }
  } catch (error) {
    console.error('获取企业资料失败:', error)
  } finally {
    loading.value = false
  }
}

const handleLogoSuccess = (response) => {
  form.companyLogo = response.data
  ElMessage.success('Logo上传成功')
}

const handleLicenseSuccess = (response) => {
  form.businessLicense = response.data
  ElMessage.success('营业执照上传成功')
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await updateEmployerProfile(form)
        ElMessage.success('保存成功')
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const resetForm = () => {
  fetchProfile()
}

onMounted(() => {
  fetchProfile()
})
</script>

<style scoped>
.company-profile {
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

.uploaded-file {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #67C23A;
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
