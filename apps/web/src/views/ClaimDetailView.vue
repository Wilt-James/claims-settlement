<template>
  <div class="claim-detail">
    <div v-if="loading" class="loading">加载中...</div>
    
    <div v-else-if="claim" class="detail-container">
      <!-- 基本信息 -->
      <div class="card">
        <h2>案件详情</h2>
        <div class="info-grid">
          <div class="info-item">
            <label>案件号:</label>
            <span>{{ claim.id }}</span>
          </div>
          <div class="info-item">
            <label>保单号:</label>
            <span>{{ claim.policyNo }}</span>
          </div>
          <div class="info-item">
            <label>状态:</label>
            <span :class="`status-badge status-${claim.status.toLowerCase()}`">
              {{ getStatusText(claim.status) }}
            </span>
          </div>
          <div class="info-item">
            <label>提交渠道:</label>
            <span>{{ getChannelText(claim.channel) }}</span>
          </div>
          <div class="info-item">
            <label>事故时间:</label>
            <span>{{ claim.accidentAt ? formatDate(claim.accidentAt) : '未填写' }}</span>
          </div>
          <div class="info-item">
            <label>创建时间:</label>
            <span>{{ formatDate(claim.createdAt) }}</span>
          </div>
        </div>
        
        <div v-if="claim.description" class="description">
          <label>事故描述:</label>
          <p>{{ claim.description }}</p>
        </div>
      </div>

      <!-- 材料上传 -->
      <div class="card">
        <h3>材料上传</h3>
        <div class="upload-section">
          <div class="upload-form">
            <select v-model="uploadType" class="upload-type">
              <option value="">选择材料类型</option>
              <option value="ACCIDENT_PHOTO">事故照片</option>
              <option value="INVOICE">发票</option>
              <option value="MEDICAL_REPORT">医疗报告</option>
              <option value="POLICE_REPORT">交警报告</option>
              <option value="OTHER">其他</option>
            </select>
            <input
              ref="fileInput"
              type="file"
              @change="handleFileSelect"
              accept="image/*,.pdf"
              class="file-input"
            />
            <button
              @click="uploadFile"
              :disabled="!selectedFile || !uploadType || uploading"
              class="btn"
            >
              {{ uploading ? '上传中...' : '上传文件' }}
            </button>
          </div>
          <p class="upload-hint">支持图片和PDF格式，单文件最大50MB</p>
        </div>

        <!-- 已上传材料列表 -->
        <div v-if="claim.attachments && claim.attachments.length > 0" class="attachments">
          <h4>已上传材料</h4>
          <div class="attachment-list">
            <div v-for="attachment in claim.attachments" :key="attachment.id" class="attachment-item">
              <div class="attachment-info">
                <span class="attachment-type">{{ getAttachmentTypeText(attachment.type) }}</span>
                <span class="attachment-size">{{ formatFileSize(attachment.size) }}</span>
              </div>
              <div class="attachment-actions">
                <button class="btn btn-secondary" @click="downloadAttachment(attachment)">
                  下载
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 规则验证 -->
      <RulesValidationCard :claim-id="claim.id" />

      <!-- 欺诈检测 -->
      <FraudDetectionCard :claim-id="claim.id" />

      <!-- 定损评估 -->
      <div v-if="authStore.isAgent" class="card">
        <div class="card-header">
          <h3>定损评估</h3>
          <button 
            @click="startAssessment" 
            class="btn btn-primary"
            :disabled="assessmentLoading"
          >
            {{ assessmentLoading ? '处理中...' : '开始定损' }}
          </button>
        </div>
        <div v-if="claim.assessment" class="assessment-info">
          <div class="info-grid">
            <div class="info-item">
              <label>定损金额:</label>
              <span class="amount">¥{{ claim.assessment.amount?.toLocaleString() }}</span>
            </div>
            <div class="info-item">
              <label>定损师:</label>
              <span>{{ claim.assessment.assessor }}</span>
            </div>
            <div class="info-item">
              <label>定损时间:</label>
              <span>{{ formatDate(claim.assessment.ts) }}</span>
            </div>
          </div>
          <div v-if="claim.assessment.notes" class="assessment-notes">
            <label>定损说明:</label>
            <p>{{ claim.assessment.notes }}</p>
          </div>
        </div>
        <div v-else class="no-assessment">
          <p>尚未进行定损评估</p>
        </div>
      </div>

      <!-- 案件审核 -->
      <div v-if="authStore.isManager" class="card">
        <div class="card-header">
          <h3>案件审核</h3>
          <button 
            @click="startReview" 
            class="btn btn-primary"
            :disabled="reviewLoading"
          >
            {{ reviewLoading ? '处理中...' : '审核案件' }}
          </button>
        </div>
        <div v-if="claim.review" class="review-info">
          <div class="info-grid">
            <div class="info-item">
              <label>审核结果:</label>
              <span :class="`status-badge ${claim.review.approved ? 'success' : 'error'}`">
                {{ claim.review.approved ? '通过' : '拒绝' }}
              </span>
            </div>
            <div class="info-item">
              <label>审核人:</label>
              <span>{{ claim.review.reviewer }}</span>
            </div>
            <div class="info-item">
              <label>审核时间:</label>
              <span>{{ formatDate(claim.review.ts) }}</span>
            </div>
          </div>
          <div v-if="claim.review.notes" class="review-notes">
            <label>审核意见:</label>
            <p>{{ claim.review.notes }}</p>
          </div>
        </div>
        <div v-else class="no-review">
          <p>尚未进行审核</p>
        </div>
      </div>

      <!-- 支付信息 -->
      <div v-if="claim.payout" class="card">
        <h3>支付信息</h3>
        <div class="payout-info">
          <div class="info-grid">
            <div class="info-item">
              <label>支付金额:</label>
              <span class="amount">¥{{ claim.payout.amount?.toLocaleString() }}</span>
            </div>
            <div class="info-item">
              <label>支付方式:</label>
              <span>{{ getPaymentMethodText(claim.payout.method) }}</span>
            </div>
            <div class="info-item">
              <label>支付状态:</label>
              <span :class="`status-badge ${getPaymentStatusClass(claim.payout.status)}`">
                {{ getPaymentStatusText(claim.payout.status) }}
              </span>
            </div>
            <div class="info-item">
              <label>支付时间:</label>
              <span>{{ formatDate(claim.payout.createdAt) }}</span>
            </div>
          </div>
          <div v-if="claim.payout.transferRef" class="transfer-ref">
            <label>转账参考号:</label>
            <span class="ref-number">{{ claim.payout.transferRef }}</span>
          </div>
        </div>
      </div>

      <!-- 处理进度 -->
      <div class="card">
        <h3>处理进度</h3>
        <div v-if="events.length > 0" class="timeline">
          <div v-for="event in events" :key="event.id" class="timeline-item">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="event-type">{{ getEventTypeText(event.eventType) }}</div>
              <div class="event-time">{{ formatDate(event.ts) }}</div>
              <div v-if="event.operator" class="event-operator">操作人: {{ event.operator }}</div>
              <div v-if="event.payload" class="event-payload">
                <pre>{{ JSON.stringify(event.payload, null, 2) }}</pre>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="no-events">暂无处理记录</div>
      </div>
    </div>
    
    <div v-else class="error">
      案件不存在或加载失败
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useClaimsStore, type ClaimDetail } from '@/stores/claims'
import { useAuthStore } from '@/stores/auth'
import RulesValidationCard from '@/components/RulesValidationCard.vue'
import FraudDetectionCard from '@/components/FraudDetectionCard.vue'

const route = useRoute()
const claimsStore = useClaimsStore()
const authStore = useAuthStore()

const claim = ref<ClaimDetail | null>(null)
const events = ref<any[]>([])
const loading = ref(true)

const uploadType = ref('')
const selectedFile = ref<File | null>(null)
const uploading = ref(false)
const fileInput = ref<HTMLInputElement>()

const assessmentLoading = ref(false)
const reviewLoading = ref(false)

onMounted(async () => {
  await loadClaimDetail()
})

const loadClaimDetail = async () => {
  try {
    const claimId = route.params.id as string
    claim.value = await claimsStore.getClaim(claimId)
    events.value = await claimsStore.getClaimEvents(claimId)
  } catch (error) {
    console.error('Failed to load claim:', error)
  } finally {
    loading.value = false
  }
}

const handleFileSelect = (event: Event) => {
  const target = event.target as HTMLInputElement
  selectedFile.value = target.files?.[0] || null
}

const uploadFile = async () => {
  if (!selectedFile.value || !uploadType.value || !claim.value) return
  
  uploading.value = true
  try {
    await claimsStore.uploadAttachment(claim.value.id, selectedFile.value, uploadType.value)
    
    // Reset form
    selectedFile.value = null
    uploadType.value = ''
    if (fileInput.value) {
      fileInput.value.value = ''
    }
    
    // Reload claim detail
    await loadClaimDetail()
    
    alert('文件上传成功')
  } catch (error) {
    console.error('Upload failed:', error)
    alert('上传失败，请重试')
  } finally {
    uploading.value = false
  }
}

const downloadAttachment = (attachment: any) => {
  // Mock download - in real implementation, create download endpoint
  console.log('Download attachment:', attachment)
  alert('下载功能待实现')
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

const getAttachmentTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'ACCIDENT_PHOTO': '事故照片',
    'INVOICE': '发票',
    'MEDICAL_REPORT': '医疗报告',
    'POLICE_REPORT': '交警报告',
    'OTHER': '其他'
  }
  return typeMap[type] || type
}

const getEventTypeText = (eventType: string) => {
  const eventMap: Record<string, string> = {
    'CLAIM_CREATED': '案件创建',
    'ATTACHMENT_UPLOADED': '材料上传',
    'RULES_REVIEW_STARTED': '规则审核开始',
    'MANUAL_REVIEW_STARTED': '人工审核开始',
    'ASSESSMENT_COMPLETED': '定损完成',
    'PAYMENT_INITIATED': '支付发起'
  }
  return eventMap[eventType] || eventType
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}

const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const getPaymentMethodText = (method: string) => {
  const methodMap: Record<string, string> = {
    'BANK_TRANSFER': '银行转账',
    'ALIPAY': '支付宝',
    'WECHAT_PAY': '微信支付',
    'CHECK': '支票'
  }
  return methodMap[method] || method
}

const getPaymentStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'SUCCESS': '成功',
    'FAILED': '失败',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getPaymentStatusClass = (status: string) => {
  const classMap: Record<string, string> = {
    'PENDING': 'warning',
    'PROCESSING': 'info',
    'SUCCESS': 'success',
    'FAILED': 'error',
    'CANCELLED': 'secondary'
  }
  return classMap[status] || 'secondary'
}

const startAssessment = async () => {
  if (!claim.value) return
  
  const amount = prompt('请输入定损金额:')
  if (!amount || isNaN(Number(amount))) {
    alert('请输入有效的金额')
    return
  }
  
  const notes = prompt('请输入定损说明:') || ''
  
  assessmentLoading.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/claims/${claim.value.id}/assess`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        amount: Number(amount),
        assessor: authStore.user?.displayName || 'Unknown',
        notes: notes
      })
    })

    if (!response.ok) {
      throw new Error('定损失败')
    }

    alert('定损完成')
    await loadClaimDetail()
  } catch (error) {
    console.error('Assessment failed:', error)
    alert('定损失败，请重试')
  } finally {
    assessmentLoading.value = false
  }
}

const startReview = async () => {
  if (!claim.value) return
  
  const approved = confirm('是否批准此案件？\n点击"确定"批准，点击"取消"拒绝')
  const notes = prompt('请输入审核意见:') || ''
  
  reviewLoading.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/claims/${claim.value.id}/review`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        approved: approved,
        notes: notes
      })
    })

    if (!response.ok) {
      throw new Error('审核失败')
    }

    alert(`案件已${approved ? '批准' : '拒绝'}`)
    await loadClaimDetail()
  } catch (error) {
    console.error('Review failed:', error)
    alert('审核失败，请重试')
  } finally {
    reviewLoading.value = false
  }
}
</script>

<style scoped>
.detail-container {
  max-width: 1000px;
  margin: 0 auto;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
  margin-bottom: 1rem;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.info-item label {
  font-weight: bold;
  color: #666;
  font-size: 0.9rem;
}

.description {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #eee;
}

.description label {
  font-weight: bold;
  color: #666;
  display: block;
  margin-bottom: 0.5rem;
}

.upload-section {
  margin-bottom: 2rem;
}

.upload-form {
  display: flex;
  gap: 1rem;
  align-items: center;
  margin-bottom: 0.5rem;
}

.upload-type {
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.file-input {
  flex: 1;
}

.upload-hint {
  color: #666;
  font-size: 0.9rem;
  margin: 0;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.attachment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 4px;
}

.attachment-info {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.attachment-type {
  font-weight: bold;
}

.attachment-size {
  color: #666;
  font-size: 0.9rem;
}

.timeline {
  position: relative;
  padding-left: 2rem;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 0.75rem;
  top: 0;
  bottom: 0;
  width: 2px;
  background: #ddd;
}

.timeline-item {
  position: relative;
  margin-bottom: 1.5rem;
}

.timeline-dot {
  position: absolute;
  left: -2rem;
  top: 0.25rem;
  width: 12px;
  height: 12px;
  background: #42b983;
  border-radius: 50%;
  border: 2px solid white;
  box-shadow: 0 0 0 2px #ddd;
}

.timeline-content {
  background: #f8f9fa;
  padding: 1rem;
  border-radius: 4px;
}

.event-type {
  font-weight: bold;
  margin-bottom: 0.25rem;
}

.event-time {
  color: #666;
  font-size: 0.9rem;
}

.event-operator {
  color: #666;
  font-size: 0.9rem;
  margin-top: 0.25rem;
}

.no-events {
  text-align: center;
  color: #999;
  padding: 2rem;
}

.loading, .error {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
  padding: 1.5rem;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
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
  text-decoration: none;
  display: inline-block;
  transition: background-color 0.3s;
}

.btn-primary {
  background: #667eea;
  color: white;
}

.btn-primary:hover {
  background: #5a6fd8;
}

.amount {
  font-weight: bold;
  color: #28a745;
  font-size: 1.1rem;
}

.status-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-badge.success {
  background: #d4edda;
  color: #155724;
}

.status-badge.error {
  background: #f8d7da;
  color: #721c24;
}

.status-badge.warning {
  background: #fff3cd;
  color: #856404;
}

.status-badge.info {
  background: #d1ecf1;
  color: #0c5460;
}

.status-badge.secondary {
  background: #e2e3e5;
  color: #383d41;
}

.assessment-notes,
.review-notes {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #e1e5e9;
}

.assessment-notes label,
.review-notes label {
  font-weight: bold;
  color: #666;
  display: block;
  margin-bottom: 0.5rem;
}

.assessment-notes p,
.review-notes p {
  margin: 0;
  color: #333;
  line-height: 1.5;
}

.no-assessment,
.no-review {
  text-align: center;
  color: #666;
  padding: 2rem;
}

.transfer-ref {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #e1e5e9;
}

.transfer-ref label {
  font-weight: bold;
  color: #666;
  display: block;
  margin-bottom: 0.5rem;
}

.ref-number {
  font-family: monospace;
  background: #f8f9fa;
  padding: 0.5rem;
  border-radius: 4px;
  font-weight: bold;
}

.event-payload {
  margin-top: 0.5rem;
  background: #f8f9fa;
  border-radius: 4px;
  overflow: hidden;
}

.event-payload pre {
  margin: 0;
  padding: 0.75rem;
  font-size: 0.8rem;
  color: #666;
  overflow-x: auto;
}
</style>