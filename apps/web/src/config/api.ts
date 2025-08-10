// API配置
export const API_CONFIG = {
  // 开发环境直接使用后端地址，避免代理问题
  BASE_URL: import.meta.env.DEV ? 'http://localhost:8080' : '',
  
  // API端点
  ENDPOINTS: {
    // 认证
    LOGIN: '/api/auth/login',
    
    // 支付
    PAYMENTS: '/api/payments',
    PAYMENT_RECORDS: '/api/payments/records',
    PAYMENT_STATISTICS: '/api/payments/statistics',
    
    // 通知
    NOTIFICATIONS_SEND: '/api/notifications/send',
    NOTIFICATION_RECORDS: '/api/notifications/records',
    NOTIFICATION_STATISTICS: '/api/notifications/records/statistics',
    
    // 案件
    CLAIMS: '/api/claims'
  }
}

// 构建完整的API URL
export function buildApiUrl(endpoint: string, params?: Record<string, string | number>): string {
  let url = `${API_CONFIG.BASE_URL}${endpoint}`
  
  if (params) {
    const searchParams = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => {
      searchParams.append(key, String(value))
    })
    url += `?${searchParams.toString()}`
  }
  
  return url
}

// 通用的API请求函数
export async function apiRequest(
  endpoint: string, 
  options: RequestInit = {},
  params?: Record<string, string | number>
): Promise<Response> {
  const token = localStorage.getItem('token')
  const url = buildApiUrl(endpoint, params)
  
  const defaultHeaders: HeadersInit = {
    'Content-Type': 'application/json',
  }
  
  if (token) {
    defaultHeaders['Authorization'] = `Bearer ${token}`
  }
  
  const requestOptions: RequestInit = {
    ...options,
    headers: {
      ...defaultHeaders,
      ...options.headers,
    },
  }
  
  console.log(`API Request: ${options.method || 'GET'} ${url}`)
  
  return fetch(url, requestOptions)
}