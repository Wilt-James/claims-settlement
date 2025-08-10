import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface ClaimCreateRequest {
  policyNo: string
  channel: string
  accidentAt?: string
  description?: string
}

export interface ClaimDetail {
  id: string
  policyNo: string
  channel: string
  status: string
  createdAt: string
  updatedAt: string
  attachments?: any[]
  assessment?: any
  payout?: any
  fraud?: any
}

export interface ClaimEvent {
  id: string
  eventType: string
  payload?: any
  operator?: string
  ts: string
}

export const useClaimsStore = defineStore('claims', () => {
  const claims = ref<ClaimDetail[]>([])
  const loading = ref(false)

  const createClaim = async (request: ClaimCreateRequest) => {
    loading.value = true
    try {
      const response = await fetch('/api/claims', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${getToken()}`
        },
        body: JSON.stringify(request)
      })
      
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }
      
      return await response.json()
    } finally {
      loading.value = false
    }
  }

  const getClaim = async (id: string): Promise<ClaimDetail> => {
    loading.value = true
    try {
      const response = await fetch(`/api/claims/${id}`, {
        headers: {
          'Authorization': `Bearer ${getToken()}`
        }
      })
      
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }
      
      return await response.json()
    } finally {
      loading.value = false
    }
  }

  const getClaimEvents = async (id: string): Promise<ClaimEvent[]> => {
    const response = await fetch(`/api/claims/${id}/events`, {
      headers: {
        'Authorization': `Bearer ${getToken()}`
      }
    })
    
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`)
    }
    
    return await response.json()
  }

  const uploadAttachment = async (claimId: string, file: File, type: string) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', type)

    const response = await fetch(`/api/claims/${claimId}/attachments`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${getToken()}`
      },
      body: formData
    })

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`)
    }

    return await response.json()
  }

  const searchClaims = async (policyNo?: string, status?: string) => {
    loading.value = true
    try {
      const params = new URLSearchParams()
      if (policyNo) params.append('policyNo', policyNo)
      if (status) params.append('status', status)
      
      const response = await fetch(`/api/claims/search?${params}`, {
        headers: {
          'Authorization': `Bearer ${getToken()}`
        }
      })
      
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }
      
      const result = await response.json()
      claims.value = result
      return result
    } finally {
      loading.value = false
    }
  }

  const getClaimsByPolicy = async (policyNo: string) => {
    loading.value = true
    try {
      const response = await fetch(`/api/claims/policy/${policyNo}`, {
        headers: {
          'Authorization': `Bearer ${getToken()}`
        }
      })
      
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }
      
      const result = await response.json()
      claims.value = result
      return result
    } finally {
      loading.value = false
    }
  }

  const getAllClaims = async (page = 0, size = 10) => {
    loading.value = true
    try {
      const response = await fetch(`/api/claims?page=${page}&size=${size}`, {
        headers: {
          'Authorization': `Bearer ${getToken()}`
        }
      })
      
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }
      
      const result = await response.json()
      claims.value = result
      return result
    } finally {
      loading.value = false
    }
  }

  const getToken = () => {
    return localStorage.getItem('token')
  }

  return {
    claims,
    loading,
    createClaim,
    getClaim,
    getClaimEvents,
    uploadAttachment,
    searchClaims,
    getClaimsByPolicy,
    getAllClaims
  }
})