<template>
  <div class="company-manage-page">
    <div class="container page-container">
      <div class="page-header">
        <h1>公司信息管理</h1>
      </div>
      
      <div class="card">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          style="max-width: 600px"
        >
          <el-form-item label="公司名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入公司名称" />
          </el-form-item>
          
          <el-form-item label="所属行业" prop="industry">
            <el-select v-model="form.industry" placeholder="请选择行业" style="width: 100%">
              <el-option label="互联网/IT" value="互联网/IT" />
              <el-option label="金融" value="金融" />
              <el-option label="教育" value="教育" />
              <el-option label="医疗健康" value="医疗健康" />
              <el-option label="电子商务" value="电子商务" />
              <el-option label="制造业" value="制造业" />
              <el-option label="房地产" value="房地产" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="公司规模">
            <el-select v-model="form.size" placeholder="请选择规模" style="width: 100%">
              <el-option label="0-20人" value="0-20人" />
              <el-option label="20-99人" value="20-99人" />
              <el-option label="100-499人" value="100-499人" />
              <el-option label="500-999人" value="500-999人" />
              <el-option label="1000人以上" value="1000人以上" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="公司地点" prop="location">
            <el-input v-model="form.location" placeholder="请输入公司地址" />
          </el-form-item>
          
          <el-form-item label="公司官网">
            <el-input v-model="form.website" placeholder="请输入官网地址" />
          </el-form-item>
          
          <el-form-item label="成立年份">
            <el-date-picker
              v-model="form.foundedYear"
              type="year"
              placeholder="选择年份"
              value-format="YYYY"
            />
          </el-form-item>
          
          <el-form-item label="公司简介">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="6"
              placeholder="请介绍公司情况..."
            />
          </el-form-item>
          
          <el-form-item label="公司Logo">
            <el-input v-model="form.logo" placeholder="请输入Logo图片URL" />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="saveCompany" :loading="loading">
              {{ isEdit ? '保存修改' : '创建公司' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { companyApi } from '@/api'
import { ElMessage } from 'element-plus'

const formRef = ref()
const loading = ref(false)
const companyId = ref(null)
const isEdit = computed(() => !!companyId.value)

const form = reactive({
  name: '',
  industry: '',
  size: '',
  location: '',
  website: '',
  foundedYear: null,
  description: '',
  logo: ''
})

const rules = {
  name: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  industry: [{ required: true, message: '请选择所属行业', trigger: 'change' }],
  location: [{ required: true, message: '请输入公司地点', trigger: 'blur' }]
}

const loadCompany = async () => {
  try {
    const res = await companyApi.getMyCompany()
    if (res.data) {
      companyId.value = res.data.id
      Object.assign(form, {
        name: res.data.name,
        industry: res.data.industry,
        size: res.data.size,
        location: res.data.location,
        website: res.data.website,
        foundedYear: res.data.foundedYear?.toString(),
        description: res.data.description,
        logo: res.data.logo
      })
    }
  } catch (error) {
    console.log('No company yet')
  }
}

const saveCompany = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      const data = {
        ...form,
        foundedYear: form.foundedYear ? parseInt(form.foundedYear) : null
      }
      
      if (isEdit.value) {
        await companyApi.update(companyId.value, data)
        ElMessage.success('保存成功')
      } else {
        const res = await companyApi.create(data)
        companyId.value = res.data?.id
        ElMessage.success('创建成功')
      }
    } catch (error) {
      console.error('Save company failed:', error)
    } finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  loadCompany()
})
</script>

<style lang="scss" scoped>
.company-manage-page {
  .page-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
    }
  }
}
</style>
