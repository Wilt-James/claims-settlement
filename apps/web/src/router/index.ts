import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { requiresGuest: true }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { requiresGuest: true }
    },
    {
      path: '/',
      name: 'home',
      component: HomeView,
      meta: { requiresAuth: true }
    },
    {
      path: '/claims/new',
      name: 'new-claim',
      component: () => import('../views/NewClaimView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/claims',
      name: 'claims-list',
      component: () => import('../views/ClaimsListView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/claims/:id',
      name: 'claim-detail',
      component: () => import('../views/ClaimDetailView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('../views/AdminView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/payments',
      name: 'payments',
      component: () => import('../views/PaymentManagementView.vue'),
      meta: { requiresAuth: true, requiresManager: true }
    },
    {
      path: '/notifications',
      name: 'notifications',
      component: () => import('../views/NotificationView.vue'),
      meta: { requiresAuth: true, requiresManager: true }
    }
  ]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore()
  
  // 初始化认证状态
  if (!authStore.user && authStore.token) {
    await authStore.initAuth()
  }

  // 检查是否需要认证
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
    return
  }

  // 检查是否需要游客状态（已登录用户不能访问登录/注册页）
  if (to.meta.requiresGuest && authStore.isAuthenticated) {
    next('/')
    return
  }

  // 检查角色权限
  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    alert('需要管理员权限')
    next('/')
    return
  }

  if (to.meta.requiresManager && !authStore.isManager) {
    alert('需要经理权限')
    next('/')
    return
  }

  if (to.meta.requiresAgent && !authStore.isAgent) {
    alert('需要专员权限')
    next('/')
    return
  }

  next()
})

export default router