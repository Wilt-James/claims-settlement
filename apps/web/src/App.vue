<template>
  <div id="app">
    <!-- 导航栏 -->
    <nav v-if="authStore.isAuthenticated" class="navbar">
      <div class="nav-brand">
        <RouterLink to="/" class="brand-link">
          <h3>索赔结算系统</h3>
        </RouterLink>
      </div>
      
      <div class="nav-links">
        <RouterLink to="/" class="nav-link">首页</RouterLink>
        <RouterLink to="/claims/new" class="nav-link">提交索赔</RouterLink>
        <RouterLink to="/claims" class="nav-link">查询索赔</RouterLink>
        
        <!-- 经理功能 -->
        <RouterLink v-if="authStore.isManager" to="/payments" class="nav-link">支付管理</RouterLink>
        <RouterLink v-if="authStore.isManager" to="/notifications" class="nav-link">通知系统</RouterLink>
        
        <!-- 管理员功能 -->
        <RouterLink v-if="authStore.isAdmin" to="/admin" class="nav-link">系统管理</RouterLink>
      </div>
      
      <div class="nav-user">
        <div class="user-info">
          <span class="user-name">{{ authStore.user?.displayName }}</span>
          <span class="user-role">{{ getRoleText(authStore.user?.role) }}</span>
        </div>
        <button @click="handleLogout" class="logout-btn">退出</button>
      </div>
    </nav>

    <!-- 主内容区 -->
    <main :class="{ 'with-nav': authStore.isAuthenticated }">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

onMounted(async () => {
  // 初始化认证状态
  await authStore.initAuth()
})

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}

const getRoleText = (role?: string) => {
  const roleMap: Record<string, string> = {
    'ADMIN': '管理员',
    'MANAGER': '经理',
    'AGENT': '专员',
    'USER': '用户'
  }
  return roleMap[role || ''] || role
}
</script>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.nav-brand .brand-link {
  color: white;
  text-decoration: none;
}

.nav-brand h3 {
  margin: 0;
  font-weight: 600;
}

.nav-links {
  display: flex;
  gap: 2rem;
  flex: 1;
  justify-content: center;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  transition: background-color 0.3s;
  font-weight: 500;
}

.nav-link:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-link.router-link-active {
  background-color: rgba(255, 255, 255, 0.2);
}

.nav-user {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
}

.user-name {
  font-weight: 600;
  font-size: 0.9rem;
}

.user-role {
  font-size: 0.75rem;
  opacity: 0.8;
  background: rgba(255, 255, 255, 0.2);
  padding: 0.125rem 0.5rem;
  border-radius: 12px;
}

.logout-btn {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.3);
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

main {
  min-height: 100vh;
}

main.with-nav {
  min-height: calc(100vh - 80px);
  padding: 2rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .nav-links {
    justify-content: center;
    flex-wrap: wrap;
    gap: 1rem;
  }
  
  .nav-user {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .user-info {
    align-items: center;
  }
}
</style>