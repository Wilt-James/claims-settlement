<template>
  <div class="home">
    <h1>索赔结算系统</h1>
    <div class="features">
      <div class="feature-card">
        <h3>快速提交</h3>
        <p>支持多渠道提交索赔申请，自动生成案件号</p>
        <RouterLink to="/claims/new" class="btn">立即提交</RouterLink>
      </div>
      <div class="feature-card">
        <h3>进度查询</h3>
        <p>实时查看案件处理状态和进度</p>
        <RouterLink to="/claims" class="btn">查询进度</RouterLink>
      </div>
      <div class="feature-card">
        <h3>材料上传</h3>
        <p>支持图片、PDF等格式，单文件最大50MB</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<style scoped>
.home {
  text-align: center;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
  margin-top: 2rem;
}

.feature-card {
  padding: 2rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: white;
}

.btn {
  display: inline-block;
  padding: 0.5rem 1rem;
  background: #42b983;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  margin-top: 1rem;
}

.btn:hover {
  background: #369870;
}
</style>