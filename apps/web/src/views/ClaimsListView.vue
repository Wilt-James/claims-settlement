<template>
  <div class="claims-list">
    <h2>索赔查询</h2>
    
    <div class="search-form">
      <div class="form-group">
        <label for="policyNo">保单号查询</label>
        <div class="search-input">
          <input
            id="policyNo"
            v-model="searchPolicyNo"
            type="text"
            placeholder="请输入保单号"
          />
          <button @click="searchClaims" class="btn">查询</button>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading">查询中...</div>
    
    <div v-if="claims.length > 0" class="claims-grid">
      <div v-for="claim in claims" :key="claim.id" class="claim-card">
        <div class="claim-header">
          <h3>案件号: {{ claim.id.substring(0, 8) }}...</h3>
          <span :class="`status-badge status-${claim.status.toLowerCase()}`">
            {{ getStatusText(claim.status) }}
          </span>
        </div>
        <div class="claim-info">
          <p><strong>保单号:</strong> {{ claim.policyNo }}</p>
          <p><strong>提交渠道:</strong> {{ getChannelText(claim.channel) }}</p>
          <p><strong>创建时间:</strong> {{ formatDate(claim.createdAt) }}</p>
        </div>
        <div class="claim-actions">
          <RouterLink :to="`/claims/${claim.id}`" class="btn btn-secondary">
            查看详情
          </RouterLink>
        </div>
      </div>
    </div>
    
    <div v-else-if="!loading && searchPolicyNo" class="no-results">
      未找到相关索赔记录
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useClaimsStore, type ClaimDetail } from '@/stores/claims'

const claimsStore = useClaimsStore()

const searchPolicyNo = ref('')
const claims = ref<ClaimDetail[]>([])
const loading = ref(false)

const searchClaims = async () => {
  if (!searchPolicyNo.value.trim()) {
    alert('请输入保单号')
    return
  }
  
  try {
    const result = await claimsStore.getClaimsByPolicy(searchPolicyNo.value.trim())
    claims.value = result
    
    if (result.length === 0) {
      alert('未找到相关索赔记录')
    }
  } catch (error) {
    console.error('Search failed:', error)
    alert('查询失败，请重试')
  }
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'NEW': '新建',
    'MATERIALS_PENDING': '待补材料',
    'UNDER_RULES_REVIEW': '规则审核中',
    'UNDER_MANUAL_REVIEW': '人工审核中',
    'FRAUD_REVIEW': '欺诈审核',
    'REJECTED': '已拒绝',
    'APPROVED': '已批准',
    'SETTLED': '已结算',
    'CLOSED': '已关闭'
  }
  return statusMap[status] || status
}

const getChannelText = (channel: string) => {
  const channelMap: Record<string, string> = {
    'WEB': '网页',
    'APP': '手机APP',
    'CALL': '电话报案'
  }
  return channelMap[channel] || channel
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.search-form {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.search-input {
  display: flex;
  gap: 1rem;
}

.search-input input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.claims-grid {
  display: grid;
  gap: 1rem;
}

.claim-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.claim-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.claim-header h3 {
  margin: 0;
  color: #2c3e50;
}

.claim-info p {
  margin: 0.5rem 0;
  color: #666;
}

.claim-actions {
  margin-top: 1rem;
  text-align: right;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.no-results {
  text-align: center;
  padding: 2rem;
  color: #999;
  background: white;
  border-radius: 8px;
}
</style>