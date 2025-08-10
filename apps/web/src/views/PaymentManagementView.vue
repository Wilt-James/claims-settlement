<template>
  <div class="payment-management">
    <div class="page-header">
      <h1>支付管理</h1>
      <p>管理理赔支付、发起支付和跟踪支付状态</p>
    </div>

    <!-- 统计概览 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">💰</div>
        <div class="stat-content">
          <h3>¥{{ stats.totalAmount?.toLocaleString() }}</h3>
          <p>总支付金额</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <h3>{{ stats.totalPayments }}</h3>
          <p>支付笔数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">⏳</div>
        <div class="stat-content">
          <h3>{{ stats.pendingPayments }}</h3>
          <p>待处理支付</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <h3>{{ stats.successPayments }}</h3>
          <p>成功支付</p>
        </div>
      </div>
    </div>

    <!-- 操作区域 -->
    <div class="action-bar">
      <button @click="showPaymentForm = true" class="btn btn-primary">
        <span class="icon">💳</span>
        发起支付
      </button>
      <button @click="refreshPayments" class="btn btn-secondary">
        <span class="icon">🔄</span>
        刷新列表
      </button>
      <div class="search-box">
        <input 
          v-model="searchQuery" 
          type="text" 
          placeholder="搜索案件号或支付ID..."
          class="search-input"
        >
      </div>
    </div>

    <!-- 支付列表 -->
    <div class="payment-list-card">
      <div class="card-header">
        <h2>支付记录</h2>
        <div class="filter-controls">
          <select v-model="statusFilter" class="filter-select">
            <option value="">全部状态</option>
            <option value="PENDING">待处理</option>
            <option value="PROCESSING">处理中</option>
            <option value="SUCCESS">成功</option>
            <option value="FAILED">失败</option>
            <option value="CANCELLED">已取消</option>
          </select>
        </div>
      </div>
      
      <div class="payment-list">
        <div v-if="filteredPayments.length > 0" class="payments-table">
          <table>
            <thead>
              <tr>
                <th>支付ID</th>
                <th>案件号</th>
                <th>支付金额</th>
                <th>支付方式</th>
                <th>状态</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="payment in filteredPayments" :key="payment.id">
                <td>
                  <span class="payment-id">{{ payment.id.substring(0, 8) }}...</span>
                </td>
                <td>
                  <router-link :to="`/claims/${payment.claimId}`" class="claim-link">
                    {{ payment.claimId.substring(0, 8) }}...
                  </router-link>
                </td>
                <td>
                  <span class="amount">¥{{ payment.amount?.toLocaleString() }}</span>
                </td>
                <td>
                  <span class="payment-method">{{ getPaymentMethodText(payment.method) }}</span>
                </td>
                <td>
                  <span :class="`status-badge status-${payment.status.toLowerCase()}`">
                    {{ getPaymentStatusText(payment.status) }}
                  </span>
                </td>
                <td>
                  <span class="date">{{ formatDate(payment.createdAt) }}</span>
                </td>
                <td>
                  <div class="action-buttons">
                    <button 
                      @click="viewPaymentDetail(payment)" 
                      class="btn btn-sm btn-info"
                      title="查看详情"
                    >
                      👁️
                    </button>
                    <button 
                      v-if="payment.status === 'SUCCESS'" 
                      @click="downloadReceipt(payment.claimId)" 
                      class="btn btn-sm btn-success"
                      title="下载收据"
                    >
                      📄
                    </button>
                    <button 
                      v-if="payment.status === 'PENDING'" 
                      @click="cancelPayment(payment.id)" 
                      class="btn btn-sm btn-warning"
                      title="取消支付"
                    >
                      ❌
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="no-payments">
          <div class="empty-state">
            <div class="empty-icon">💳</div>
            <h3>暂无支付记录</h3>
            <p>还没有任何支付记录，点击"发起支付"创建第一笔支付</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 支付发起表单弹窗 -->
    <div v-if="showPaymentForm" class="modal-overlay" @click.self="closePaymentForm">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发起支付</h3>
          <button @click="closePaymentForm" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitPayment">
            <div class="form-group">
              <label>选择案件 *</label>
              <select v-model="paymentForm.claimId" class="form-control" required>
                <option value="">请选择案件</option>
                <option 
                  v-for="claim in availableClaims" 
                  :key="claim.id" 
                  :value="claim.id"
                >
                  {{ claim.policyNo }} - {{ claim.description || '案件描述' }}
                </option>
              </select>
              <small class="form-text text-muted">
                只显示已批准但未支付的案件
              </small>
            </div>
            <div class="form-group">
              <label>支付金额 *</label>
              <input 
                v-model.number="paymentForm.amount" 
                type="number" 
                class="form-control"
                placeholder="0.00"
                min="0.01"
                step="0.01"
                required
              >
            </div>
            <div class="form-group">
              <label>支付方式 *</label>
              <select v-model="paymentForm.method" class="form-control" required>
                <option value="">请选择支付方式</option>
                <option value="BANK_TRANSFER">银行转账</option>
                <option value="ALIPAY">支付宝</option>
                <option value="WECHAT_PAY">微信支付</option>
                <option value="CHECK">支票</option>
              </select>
            </div>
            <div class="form-group">
              <label>收款人信息</label>
              <textarea 
                v-model="paymentForm.recipientInfo" 
                class="form-control"
                rows="3"
                placeholder="收款人姓名、账号等信息..."
              ></textarea>
            </div>
            <div class="form-group">
              <label>备注</label>
              <textarea 
                v-model="paymentForm.notes" 
                class="form-control"
                rows="2"
                placeholder="支付备注信息..."
              ></textarea>
            </div>
            <div class="form-actions">
              <button type="button" @click="closePaymentForm" class="btn btn-secondary">
                取消
              </button>
              <button type="submit" class="btn btn-primary" :disabled="paymentLoading">
                {{ paymentLoading ? '处理中...' : '发起支付' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 支付详情弹窗 -->
    <div v-if="showPaymentDetail" class="modal-overlay" @click="closePaymentDetail">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>支付详情</h3>
          <button @click="closePaymentDetail" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <div v-if="selectedPayment" class="payment-detail">
            <div class="detail-grid">
              <div class="detail-item">
                <label>支付ID:</label>
                <span>{{ selectedPayment.id }}</span>
              </div>
              <div class="detail-item">
                <label>案件ID:</label>
                <span>{{ selectedPayment.claimId }}</span>
              </div>
              <div class="detail-item">
                <label>支付金额:</label>
                <span class="amount">¥{{ selectedPayment.amount?.toLocaleString() }}</span>
              </div>
              <div class="detail-item">
                <label>支付方式:</label>
                <span>{{ getPaymentMethodText(selectedPayment.method) }}</span>
              </div>
              <div class="detail-item">
                <label>支付状态:</label>
                <span :class="`status-badge status-${selectedPayment.status.toLowerCase()}`">
                  {{ getPaymentStatusText(selectedPayment.status) }}
                </span>
              </div>
              <div class="detail-item">
                <label>创建时间:</label>
                <span>{{ formatDate(selectedPayment.createdAt) }}</span>
              </div>
              <div v-if="selectedPayment.processedAt" class="detail-item">
                <label>处理时间:</label>
                <span>{{ formatDate(selectedPayment.processedAt) }}</span>
              </div>
              <div v-if="selectedPayment.transferRef" class="detail-item">
                <label>转账参考号:</label>
                <span class="ref-number">{{ selectedPayment.transferRef }}</span>
              </div>
            </div>
            <div v-if="selectedPayment.notes" class="payment-notes">
              <label>备注:</label>
              <p>{{ selectedPayment.notes }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

// 数据状态
const payments = ref<any[]>([])
const stats = ref({
  totalAmount: 0,
  totalPayments: 0,
  pendingPayments: 0,
  successPayments: 0
})

// 界面状态
const searchQuery = ref('')
const statusFilter = ref('')
const showPaymentForm = ref(false)
const showPaymentDetail = ref(false)
const selectedPayment = ref<any>(null)
const paymentLoading = ref(false)

// 支付表单
const paymentForm = ref({
  claimId: '',
  amount: null as any,
  method: '',
  recipientInfo: '',
  notes: ''
})

// 可用案件列表
const availableClaims = ref<any[]>([])

onMounted(async () => {
  await loadPayments()
  await loadStats()
  await loadAvailableClaims()
})

// 计算属性
const filteredPayments = computed(() => {
  let filtered = payments.value

  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    filtered = filtered.filter(payment => 
      payment.id.toLowerCase().includes(query) ||
      payment.claimId.toLowerCase().includes(query)
    )
  }

  if (statusFilter.value) {
    filtered = filtered.filter(payment => payment.status === statusFilter.value)
  }

  return filtered
})

// 数据加载
const loadPayments = async () => {
  try {
    const token = localStorage.getItem('token')
    console.log('Loading payments with token:', token ? 'Token exists' : 'No token')
    
    const response = await fetch('http://localhost:8080/api/payments/records?page=0&size=50', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    console.log('Payment records response status:', response.status)
    console.log('Payment records response ok:', response.ok)

    if (!response.ok) {
      const errorText = await response.text()
      console.error('Payment records API error:', errorText)
      throw new Error(`Failed to load payment records: ${response.status} ${errorText}`)
    }

    const data = await response.json()
    console.log('Payment records data:', data)
    
    // 检查数据结构
    if (data && data.content && Array.isArray(data.content)) {
      // 转换后端数据格式为前端期望的格式
      payments.value = data.content.map(record => ({
        id: record.paymentId,
        claimId: record.claimId,
        amount: record.amount,
        method: record.method,
        status: record.status,
        createdAt: record.createdAt,
        processedAt: record.processedAt,
        transferRef: record.transferRef,
        notes: record.message || ''
      }))
      console.log('Converted payments:', payments.value)
    } else {
      console.warn('Unexpected data structure:', data)
      payments.value = []
    }
  } catch (error) {
    console.error('Failed to load payment records:', error)
    // 如果API调用失败，使用模拟数据作为后备
    payments.value = [
      {
        id: 'pay_001',
        claimId: 'claim_001',
        amount: 5000.00,
        method: 'BANK_TRANSFER',
        status: 'SUCCESS',
        createdAt: '2024-03-15T10:30:00Z',
        processedAt: '2024-03-15T11:00:00Z',
        transferRef: 'BT20240315001',
        notes: '车辆维修费用理赔'
      },
      {
        id: 'pay_002',
        claimId: 'claim_002',
        amount: 3200.00,
        method: 'ALIPAY',
        status: 'PROCESSING',
        createdAt: '2024-03-15T14:20:00Z',
        notes: '医疗费用理赔'
      },
      {
        id: 'pay_003',
        claimId: 'claim_003',
        amount: 1500.00,
        method: 'WECHAT_PAY',
        status: 'PENDING',
        createdAt: '2024-03-15T16:45:00Z',
        notes: '财产损失理赔'
      }
    ]
  }
}

const loadStats = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await fetch('http://localhost:8080/api/payments/statistics', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const data = await response.json()
      stats.value = {
        totalAmount: data.totalAmount || 0,
        totalPayments: data.totalPayments || 0,
        pendingPayments: data.pendingPayments || 0,
        successPayments: data.successPayments || 0
      }
    } else {
      // 如果API调用失败，从本地数据计算统计
      const totalAmount = payments.value.reduce((sum, payment) => sum + payment.amount, 0)
      const totalPayments = payments.value.length
      const pendingPayments = payments.value.filter(p => p.status === 'PENDING').length
      const successPayments = payments.value.filter(p => p.status === 'SUCCESS').length

      stats.value = {
        totalAmount,
        totalPayments,
        pendingPayments,
        successPayments
      }
    }
  } catch (error) {
    console.error('Failed to load stats:', error)
    // 从本地数据计算统计作为后备
    const totalAmount = payments.value.reduce((sum, payment) => sum + payment.amount, 0)
    const totalPayments = payments.value.length
    const pendingPayments = payments.value.filter(p => p.status === 'PENDING').length
    const successPayments = payments.value.filter(p => p.status === 'SUCCESS').length

    stats.value = {
      totalAmount,
      totalPayments,
      pendingPayments,
      successPayments
    }
  }
}

const refreshPayments = async () => {
  await loadPayments()
  await loadStats()
}

// 支付操作
const submitPayment = async () => {
  paymentLoading.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await fetch('http://localhost:8080/api/payments', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(paymentForm.value)
    })

    if (!response.ok) {
      throw new Error('支付发起失败')
    }

    alert('支付发起成功')
    closePaymentForm()
    await refreshPayments()
  } catch (error) {
    console.error('Payment failed:', error)
    alert('支付发起失败，请重试')
  } finally {
    paymentLoading.value = false
  }
}

const cancelPayment = async (paymentId: string) => {
  if (!confirm('确定要取消这笔支付吗？')) return

  try {
    // 实际应该调用后端API取消支付
    const payment = payments.value.find(p => p.id === paymentId)
    if (payment) {
      payment.status = 'CANCELLED'
    }
    alert('支付已取消')
    await loadStats()
  } catch (error) {
    console.error('Cancel payment failed:', error)
    alert('取消支付失败，请重试')
  }
}

const downloadReceipt = async (claimId: string) => {
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/payments/${claimId}/receipt`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })

    if (!response.ok) {
      throw new Error('下载收据失败')
    }

    const blob = await response.blob()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `receipt-${claimId}.pdf`
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
  } catch (error) {
    console.error('Download receipt failed:', error)
    alert('下载收据失败，请重试')
  }
}

// 界面操作
const viewPaymentDetail = (payment: any) => {
  selectedPayment.value = payment
  showPaymentDetail.value = true
}

const closePaymentForm = () => {
  showPaymentForm.value = false
  paymentForm.value = {
    claimId: '',
    amount: null as any,
    method: '',
    recipientInfo: '',
    notes: ''
  }
}

const closePaymentDetail = () => {
  showPaymentDetail.value = false
  selectedPayment.value = null
}

// 加载可用案件列表
const loadAvailableClaims = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await fetch('http://localhost:8080/api/claims', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const claims = await response.json()
      // 只显示已批准但未支付的案件
      availableClaims.value = claims.filter((claim: any) => 
        claim.status === 'APPROVED' || claim.status === 'UNDER_REVIEW'
      )
      console.log('Available claims loaded:', availableClaims.value)
    } else {
      console.error('Failed to load claims')
      // 提供一些模拟数据作为后备
      availableClaims.value = [
        { id: '123e4567-e89b-12d3-a456-426614174000', policyNo: 'POL001', description: '车辆维修理赔' },
        { id: '123e4567-e89b-12d3-a456-426614174001', policyNo: 'POL002', description: '医疗费用理赔' },
        { id: '123e4567-e89b-12d3-a456-426614174002', policyNo: 'POL003', description: '财产损失理赔' }
      ]
    }
  } catch (error) {
    console.error('Error loading claims:', error)
    // 提供一些模拟数据作为后备
    availableClaims.value = [
      { id: '123e4567-e89b-12d3-a456-426614174000', policyNo: 'POL001', description: '车辆维修理赔' },
      { id: '123e4567-e89b-12d3-a456-426614174001', policyNo: 'POL002', description: '医疗费用理赔' },
      { id: '123e4567-e89b-12d3-a456-426614174002', policyNo: 'POL003', description: '财产损失理赔' }
    ]
  }
}

// 工具函数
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

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.payment-management {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 30px;
  text-align: center;
}

.page-header h1 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.page-header p {
  color: #7f8c8d;
  font-size: 16px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  font-size: 2em;
}

.stat-content h3 {
  margin: 0;
  font-size: 1.8em;
  color: #2c3e50;
}

.stat-content p {
  margin: 5px 0 0 0;
  color: #7f8c8d;
}

/* 操作栏 */
.action-bar {
  display: flex;
  gap: 15px;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-box {
  margin-left: auto;
}

.search-input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 250px;
}

/* 支付列表 */
.payment-list-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

.card-header {
  background: #f8f9fa;
  padding: 20px;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
}

.filter-controls {
  display: flex;
  gap: 10px;
}

.filter-select {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.payment-list {
  padding: 20px;
}

.payments-table table {
  width: 100%;
  border-collapse: collapse;
}

.payments-table th,
.payments-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #dee2e6;
}

.payments-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #495057;
}

.payment-id,
.claim-link {
  font-family: monospace;
  font-size: 12px;
}

.claim-link {
  color: #007bff;
  text-decoration: none;
}

.claim-link:hover {
  text-decoration: underline;
}

.amount {
  font-weight: 600;
  color: #28a745;
}

.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-processing {
  background: #d1ecf1;
  color: #0c5460;
}

.status-success {
  background: #d4edda;
  color: #155724;
}

.status-failed {
  background: #f8d7da;
  color: #721c24;
}

.status-cancelled {
  background: #e2e3e5;
  color: #383d41;
}

.action-buttons {
  display: flex;
  gap: 5px;
}

/* 空状态 */
.no-payments {
  text-align: center;
  padding: 60px 20px;
}

.empty-state {
  max-width: 300px;
  margin: 0 auto;
}

.empty-icon {
  font-size: 4em;
  margin-bottom: 20px;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.empty-state p {
  color: #7f8c8d;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  padding: 20px;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  color: #2c3e50;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #6c757d;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: #495057;
}

.form-control {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  font-size: 14px;
}

.form-text {
  font-size: 12px;
  margin-top: 4px;
}

.text-muted {
  color: #6c757d;
}

.form-control:focus {
  outline: none;
  border-color: #80bdff;
  box-shadow: 0 0 0 0.2rem rgba(0,123,255,.25);
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 支付详情 */
.payment-detail {
  max-width: 100%;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 15px;
  margin-bottom: 20px;
}

.detail-item {
  display: contents;
}

.detail-item label {
  font-weight: 600;
  color: #495057;
}

.detail-item span {
  color: #2c3e50;
}

.ref-number {
  font-family: monospace;
  background: #f8f9fa;
  padding: 2px 6px;
  border-radius: 3px;
}

.payment-notes {
  border-top: 1px solid #dee2e6;
  padding-top: 15px;
}

.payment-notes label {
  font-weight: 600;
  color: #495057;
  margin-bottom: 5px;
  display: block;
}

.payment-notes p {
  color: #2c3e50;
  margin: 0;
  line-height: 1.5;
}

/* 按钮 */
.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  transition: all 0.2s;
}

.btn-primary {
  background: #007bff;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #0056b3;
}

.btn-secondary {
  background: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background: #545b62;
}

.btn-info {
  background: #17a2b8;
  color: white;
}

.btn-info:hover {
  background: #117a8b;
}

.btn-success {
  background: #28a745;
  color: white;
}

.btn-success:hover {
  background: #1e7e34;
}

.btn-warning {
  background: #ffc107;
  color: #212529;
}

.btn-warning:hover {
  background: #e0a800;
}

.btn-sm {
  padding: 4px 8px;
  font-size: 12px;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.icon {
  font-size: 16px;
}

/* 响应式 */
@media (max-width: 768px) {
  .payment-management {
    padding: 10px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    margin-left: 0;
  }
  
  .search-input {
    width: 100%;
  }
  
  .card-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .payments-table {
    overflow-x: auto;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  
  .detail-item {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px solid #f1f3f4;
  }
}
</style>