<template>
  <div class="not-found-page">
    <div class="content">
      <h1>404</h1>
      <h2>页面不存在</h2>
      <p>抱歉，您访问的页面不存在或已被移除</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.not-found-page {
  min-height: calc(100vh - 60px - 200px);
  display: flex;
  align-items: center;
  justify-content: center;
  
  .content {
    text-align: center;
    
    h1 {
      font-size: 120px;
      color: var(--primary-color);
      margin: 0;
      line-height: 1;
    }
    
    h2 {
      font-size: 24px;
      margin: 16px 0;
    }
    
    p {
      color: var(--text-secondary);
      margin-bottom: 24px;
    }
  }
}
</style>
