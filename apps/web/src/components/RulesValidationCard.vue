<template>
  <div class="card">
    <div class="card-header">
      <h3>规则验证</h3>
      <button 
        @click="runValidation" 
        :disabled="loading"
        class="btn btn-primary"
      >
        {{ loading ? '验证中...' : '重新验证' }}
      </button>
    </div>

    <div v-if="validationResult" class="validation-result">
      <div class="result-summary">
        <div :class="`status-badge ${validationResult.valid ? 'success' : 'error'}`">
          {{ validationResult.valid ? '验证通过' : '验证失败' }}
        </div>
        <div class="score">
          总分: {{ validationResult.score }}/{{ validationResult.maxScore }}
        </div>
      </div>

      <div class="rules-list">
        <div 
          v-for="rule in validationResult.rules" 
          :key="rule.name"
          :class="`rule-item ${rule.passed ? 'passed' : 'failed'}`"
        >
          <div class="rule-header">
            <span class="rule-name">{{ rule.name }}</span>
            <span :class="`rule-status ${rule.passed ? 'success' : 'error'}`">
              {{ rule.passed ? '✓' : '✗' }}
            </span>
          </div>
          <div class="rule-message">{{ rule.message }}</div>
          <div v-if="rule.details" class="rule-details">
            <small>{{ rule.details }}</small>
          </div>
        </div>
      </div>
    </div>

    <div v-else-if="!loading" class="no-result">
      <p>点击"重新验证"按钮运行规则验证</p>
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>正在验证规则...</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface RuleResult {
  name: string
  passed: boolean
  message: string
  details?: string
}

interface ValidationResult {
  valid: boolean
  score: number
  maxScore: number
  rules: RuleResult[]
}

const props = defineProps<{
  claimId: string
}>()

const loading = ref(false)
const validationResult = ref<ValidationResult | null>(null)

const runValidation = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/claims/${props.claimId}/validate`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })

    if (!response.ok) {
      throw new Error('验证失败')
    }

    validationResult.value = await response.json()
  } catch (error) {
    console.error('Validation failed:', error)
    alert('规则验证失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e1e5e9;
}

.card-header h3 {
  margin: 0;
  color: #333;
}

.btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
}

.btn-primary {
  background: #667eea;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #5a6fd8;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.validation-result {
  padding: 1.5rem;
}

.result-summary {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 6px;
}

.status-badge {
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-weight: 600;
  font-size: 0.9rem;
}

.status-badge.success {
  background: #d4edda;
  color: #155724;
}

.status-badge.error {
  background: #f8d7da;
  color: #721c24;
}

.score {
  font-weight: 600;
  color: #495057;
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.rule-item {
  padding: 1rem;
  border-radius: 6px;
  border-left: 4px solid;
}

.rule-item.passed {
  background: #f8fff9;
  border-left-color: #28a745;
}

.rule-item.failed {
  background: #fff8f8;
  border-left-color: #dc3545;
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.rule-name {
  font-weight: 600;
  color: #333;
}

.rule-status {
  font-weight: bold;
  font-size: 1.2rem;
}

.rule-status.success {
  color: #28a745;
}

.rule-status.error {
  color: #dc3545;
}

.rule-message {
  color: #666;
  margin-bottom: 0.5rem;
}

.rule-details {
  color: #999;
  font-size: 0.85rem;
}

.no-result {
  padding: 2rem;
  text-align: center;
  color: #666;
}

.loading {
  padding: 2rem;
  text-align: center;
  color: #666;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>