import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface User {
  id: string
  username: string
  email: string
  role: 'ADMIN' | 'MANAGER' | 'AGENT' | 'USER'
  displayName: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
  displayName: string
}

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))
  const loading = ref(false)

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isManager = computed(() => user.value?.role === 'MANAGER' || user.value?.role === 'ADMIN')
  const isAgent = computed(() => ['AGENT', 'MANAGER', 'ADMIN'].includes(user.value?.role || ''))

  const login = async (credentials: LoginRequest) => {
    loading.value = true
    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(credentials)
      })

      if (!response.ok) {
        const error = await response.text()
        throw new Error(error || '登录失败')
      }

      const data = await response.json()
      token.value = data.token
      
      // 适配后端返回格式，构造用户对象
      user.value = {
        id: data.username, // 使用 username 作为 id
        username: data.username,
        email: `${data.username}@claims.com`, // 默认邮箱
        role: data.role as 'ADMIN' | 'MANAGER' | 'AGENT' | 'USER',
        displayName: data.fullName || data.username
      }

      // 保存到 localStorage
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(user.value))

      return { token: data.token, user: user.value }
    } finally {
      loading.value = false
    }
  }

  const register = async (userData: RegisterRequest) => {
    loading.value = true
    try {
      const response = await fetch('/api/auth/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(userData)
      })

      if (!response.ok) {
        const error = await response.text()
        throw new Error(error || '注册失败')
      }

      const data = await response.json()
      // 注册成功，返回消息
      return { message: data.message || '注册成功' }
    } finally {
      loading.value = false
    }
  }

  const logout = () => {
    user.value = null
    token.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const validateToken = async () => {
    if (!token.value) return false

    try {
      const response = await fetch('/api/auth/validate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ token: token.value })
      })

      if (!response.ok) {
        logout()
        return false
      }

      const data = await response.json()
      if (data.valid) {
        // 如果 token 有效但没有用户信息，从 localStorage 恢复
        if (!user.value) {
          const savedUser = localStorage.getItem('user')
          if (savedUser) {
            user.value = JSON.parse(savedUser)
          }
        }
        return true
      } else {
        logout()
        return false
      }
    } catch (error) {
      logout()
      return false
    }
  }

  const getCurrentUser = async () => {
    if (!token.value) return null

    // 先尝试从 localStorage 恢复用户信息
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      try {
        user.value = JSON.parse(savedUser)
        return user.value
      } catch (error) {
        console.warn('Failed to parse saved user data')
      }
    }

    // 如果没有保存的用户信息，验证 token
    const isValid = await validateToken()
    return isValid ? user.value : null
  }

  // 初始化时从 localStorage 恢复用户信息
  const initAuth = async () => {
    const savedUser = localStorage.getItem('user')
    if (savedUser && token.value) {
      try {
        user.value = JSON.parse(savedUser)
        // 验证 token 是否仍然有效
        await validateToken()
      } catch (error) {
        logout()
      }
    }
  }

  return {
    user,
    token,
    loading,
    isAuthenticated,
    isAdmin,
    isManager,
    isAgent,
    login,
    register,
    logout,
    validateToken,
    getCurrentUser,
    initAuth
  }
})