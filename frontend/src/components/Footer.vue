<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-content">
        <div class="footer-section">
          <h3>JobSearch</h3>
          <p>您的职业发展伙伴，连接优秀人才与理想工作。</p>
        </div>
        <div class="footer-section">
          <h4>求职者</h4>
          <ul>
            <li><a href="#">浏览职位</a></li>
            <li><a href="#">创建简历</a></li>
            <li><a href="#">职业建议</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h4>雇主</h4>
          <ul>
            <li><a href="#">发布职位</a></li>
            <li><a href="#">人才搜索</a></li>
            <li><a href="#">招聘方案</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h4>关于我们</h4>
          <ul>
            <li><a href="#">关于JobSearch</a></li>
            <li><a href="#">联系我们</a></li>
            <li><a href="#">隐私政策</a></li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <p>&copy; 2024 JobSearch. All rights reserved.</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #303133;
  color: white;
  padding: 40px 0 20px;
  margin-top: auto;
}

.footer-content {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 40px;
  margin-bottom: 30px;
}

.footer-section h3 {
  color: #409eff;
  font-size: 22px;
  margin-bottom: 15px;
}

.footer-section h4 {
  font-size: 16px;
  margin-bottom: 15px;
}

.footer-section p {
  color: #909399;
  line-height: 1.6;
}

.footer-section ul {
  list-style: none;
}

.footer-section ul li {
  margin-bottom: 10px;
}

.footer-section ul li a {
  color: #909399;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-section ul li a:hover {
  color: #409eff;
}

.footer-bottom {
  border-top: 1px solid #444;
  padding-top: 20px;
  text-align: center;
  color: #909399;
}

@media (max-width: 768px) {
  .footer-content {
    grid-template-columns: 1fr;
  }
}
</style>
