<template>
  <div class="card">
    <div class="card-header">
      <h3>欺诈风险评估</h3>
      <button 
        @click="runFraudCheck" 
        :disabled="loading"
        class="btn btn-primary"
      >
        {{ loading ? '检测中...' : '重新检测' }}
      </button>
    </div>

    <div v-if="fraudResult" class="fraud-result">
      <div class="risk-summary">
        <div class="risk-score">
          <div class="score-circle" :class="getRiskLevel(fraudResult.riskScore)">
            <span class="score-value">{{ fraudResult.riskScore }}</span>
            <span class="score-label">风险分</span>
          </div>
          <div class="risk-info">
            <div :class="`risk-level ${getRiskLevel(fraudResult.riskScore)}`">
              {{ getRiskText(fraudResult.riskScore) }}
            </div>
            <div class="risk-description">
              {{ getRiskDescription(fraudResult.riskScore) }}
            </div>
          </div>
        </div>
      </div>

      <div class="risk-factors">
        <h4>风险因素分析</h4>
        <div class="factors-list">
          <div 
            v-for="factor in fraudResult.riskFactors" 
            :key="factor.factor"
            :class="`factor-item ${factor.level}`"
          >
            <div class="factor-header">
              <span class="factor-name">{{ factor.factor }}</span>
              <span :class="`factor-score ${factor.level}`">
                +{{ factor.score }}
              </span>
            </div>
            <div class="factor-description">{{ factor.description }}</div>
            <div v-if="factor.details" class="factor-details">
              <small>{{ factor.details }}</small>
            </div>
          </div>
        </div>
      </div>

      <div v-if="fraudResult.recommendations?.length" class="recommendations">
        <h4>处理建议</h4>
        <ul class="recommendation-list">
          <li v-for="rec in fraudResult.recommendations" :key="rec">
            {{ rec }}
          </li>
        </ul>
      </div>
    </div>

    <div v-else-if="!loading" class="no-result">
      <p>点击"重新检测"按钮运行欺诈风险评估</p>
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>正在分析风险...</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface RiskFactor {
  factor: string
  score: number
  level: 'low' | 'medium' | 'high'
  description: string
  details?: string
}

interface FraudResult {
  riskScore: number
  riskLevel: string
  riskFactors: RiskFactor[]
  recommendations?: string[]
}

const props = defineProps<{
  claimId: string
}>()

const loading = ref(false)
const fraudResult = ref<FraudResult | null>(null)

const runFraudCheck = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/claims/${props.claimId}/fraud-check`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })

    if (!response.ok) {
      throw new Error('欺诈检测失败')
    }

    fraudResult.value = await response.json()
  } catch (error) {
    console.error('Fraud check failed:', error)
    alert('欺诈风险评估失败，请重试')
  } finally {
    loading.value = false
  }
}

const getRiskLevel = (score: number): string => {
  if (score >= 70) return 'high'
  if (score >= 40) return 'medium'
  return 'low'
}

const getRiskText = (score: number): string => {
  if (score >= 70) return '高风险'
  if (score >= 40) return '中风险'
  return '低风险'
}

const getRiskDescription = (score: number): string => {
  if (score >= 70) return '建议人工审核，谨慎处理'
  if (score >= 40) return '需要额外验证材料'
  return '风险较低，可正常处理'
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

.fraud-result {
  padding: 1.5rem;
}

.risk-summary {
  margin-bottom: 2rem;
}

.risk-score {
  display: flex;
  align-items: center;
  gap: 2rem;
  padding: 1.5rem;
  background: #f8f9fa;
  border-radius: 8px;
}

.score-circle {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 4px solid;
  position: relative;
}

.score-circle.low {
  border-color: #28a745;
  background: rgba(40, 167, 69, 0.1);
}

.score-circle.medium {
  border-color: #ffc107;
  background: rgba(255, 193, 7, 0.1);
}

.score-circle.high {
  border-color: #dc3545;
  background: rgba(220, 53, 69, 0.1);
}

.score-value {
  font-size: 1.8rem;
  font-weight: bold;
  color: inherit;
}

.score-label {
  font-size: 0.8rem;
  color: inherit;
}

.risk-info {
  flex: 1;
}

.risk-level {
  font-size: 1.5rem;
  font-weight: bold;
  margin-bottom: 0.5rem;
}

.risk-level.low {
  color: #28a745;
}

.risk-level.medium {
  color: #ffc107;
}

.risk-level.high {
  color: #dc3545;
}

.risk-description {
  color: #666;
  font-size: 1.1rem;
}

.risk-factors h4,
.recommendations h4 {
  margin-bottom: 1rem;
  color: #333;
}

.factors-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.factor-item {
  padding: 1rem;
  border-radius: 6px;
  border-left: 4px solid;
}

.factor-item.low {
  background: #f8fff9;
  border-left-color: #28a745;
}

.factor-item.medium {
  background: #fffbf0;
  border-left-color: #ffc107;
}

.factor-item.high {
  background: #fff8f8;
  border-left-color: #dc3545;
}

.factor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.factor-name {
  font-weight: 600;
  color: #333;
}

.factor-score {
  font-weight: bold;
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  font-size: 0.85rem;
}

.factor-score.low {
  background: #d4edda;
  color: #155724;
}

.factor-score.medium {
  background: #fff3cd;
  color: #856404;
}

.factor-score.high {
  background: #f8d7da;
  color: #721c24;
}

.factor-description {
  color: #666;
  margin-bottom: 0.5rem;
}

.factor-details {
  color: #999;
  font-size: 0.85rem;
}

.recommendations {
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #e1e5e9;
}

.recommendation-list {
  margin: 0;
  padding-left: 1.5rem;
}

.recommendation-list li {
  margin-bottom: 0.5rem;
  color: #666;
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