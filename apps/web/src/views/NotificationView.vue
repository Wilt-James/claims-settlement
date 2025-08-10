<template>
  <div class="notification-view">
    <div class="page-header">
      <h1>通知系统</h1>
      <p>管理系统通知、消息模板和通知历史</p>
    </div>

    <!-- 统计概览 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">📧</div>
        <div class="stat-content">
          <h3>{{ stats.totalNotifications }}</h3>
          <p>总通知数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <h3>{{ stats.sentNotifications }}</h3>
          <p>已发送</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">⏳</div>
        <div class="stat-content">
          <h3>{{ stats.pendingNotifications }}</h3>
          <p>待发送</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📝</div>
        <div class="stat-content">
          <h3>{{ stats.totalTemplates }}</h3>
          <p>消息模板</p>
        </div>
      </div>
    </div>

    <!-- 功能标签页 -->
    <div class="tabs">
      <button 
        :class="['tab-btn', { active: activeTab === 'notifications' }]"
        @click="activeTab = 'notifications'"
      >
        📧 通知历史
      </button>
      <button 
        :class="['tab-btn', { active: activeTab === 'templates' }]"
        @click="activeTab = 'templates'"
      >
        📝 消息模板
      </button>
      <button 
        :class="['tab-btn', { active: activeTab === 'send' }]"
        @click="activeTab = 'send'"
      >
        📤 发送通知
      </button>
    </div>

    <!-- 通知历史标签页 -->
    <div v-if="activeTab === 'notifications'" class="tab-content">
      <div class="content-header">
        <h2>通知历史</h2>
        <div class="header-actions">
          <button @click="refreshNotifications" class="btn btn-secondary">
            🔄 刷新
          </button>
          <div class="search-box">
            <input 
              v-model="notificationSearch" 
              type="text" 
              placeholder="搜索通知内容..."
              class="search-input"
            >
          </div>
        </div>
      </div>

      <div class="filter-bar">
        <select v-model="notificationStatusFilter" class="filter-select">
          <option value="">全部状态</option>
          <option value="SENT">已发送</option>
          <option value="PENDING">待发送</option>
          <option value="FAILED">发送失败</option>
        </select>
        <select v-model="notificationTypeFilter" class="filter-select">
          <option value="">全部类型</option>
          <option value="EMAIL">邮件</option>
          <option value="SMS">短信</option>
          <option value="SYSTEM">系统通知</option>
        </select>
      </div>

      <div class="notifications-list">
        <div v-if="filteredNotifications.length > 0" class="notifications-table">
          <table>
            <thead>
              <tr>
                <th>通知ID</th>
                <th>类型</th>
                <th>接收人</th>
                <th>标题</th>
                <th>状态</th>
                <th>发送时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="notification in filteredNotifications" :key="notification.id">
                <td>
                  <span class="notification-id">{{ notification.id.substring(0, 8) }}...</span>
                </td>
                <td>
                  <span :class="`type-badge type-${notification.type.toLowerCase()}`">
                    {{ getNotificationTypeText(notification.type) }}
                  </span>
                </td>
                <td>{{ notification.recipient }}</td>
                <td class="title-cell">{{ notification.title }}</td>
                <td>
                  <span :class="`status-badge status-${notification.status.toLowerCase()}`">
                    {{ getNotificationStatusText(notification.status) }}
                  </span>
                </td>
                <td>{{ formatDate(notification.sentAt) }}</td>
                <td>
                  <div class="action-buttons">
                    <button 
                      @click="viewNotificationDetail(notification)" 
                      class="btn btn-sm btn-info"
                      title="查看详情"
                    >
                      👁️
                    </button>
                    <button 
                      v-if="notification.status === 'FAILED'" 
                      @click="resendNotification(notification.id)" 
                      class="btn btn-sm btn-warning"
                      title="重新发送"
                    >
                      🔄
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty-state">
          <div class="empty-icon">📧</div>
          <h3>暂无通知记录</h3>
          <p>还没有任何通知记录</p>
        </div>
      </div>
    </div>

    <!-- 消息模板标签页 -->
    <div v-if="activeTab === 'templates'" class="tab-content">
      <div class="content-header">
        <h2>消息模板</h2>
        <div class="header-actions">
          <button @click="showTemplateForm = true" class="btn btn-primary">
            ➕ 新建模板
          </button>
        </div>
      </div>

      <div class="templates-grid">
        <div v-for="template in templates" :key="template.id" class="template-card">
          <div class="template-header">
            <h3>{{ template.name }}</h3>
            <div class="template-actions">
              <button @click="editTemplate(template)" class="btn btn-sm btn-secondary">
                ✏️
              </button>
              <button @click="deleteTemplate(template.id)" class="btn btn-sm btn-danger">
                🗑️
              </button>
            </div>
          </div>
          <div class="template-info">
            <div class="template-type">
              <span :class="`type-badge type-${template.type.toLowerCase()}`">
                {{ getNotificationTypeText(template.type) }}
              </span>
            </div>
            <div class="template-subject">{{ template.subject }}</div>
            <div class="template-preview">{{ template.content.substring(0, 100) }}...</div>
          </div>
          <div class="template-footer">
            <span class="template-date">{{ formatDate(template.updatedAt) }}</span>
            <button @click="useTemplate(template)" class="btn btn-sm btn-success">
              使用模板
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 发送通知标签页 -->
    <div v-if="activeTab === 'send'" class="tab-content">
      <div class="content-header">
        <h2>发送通知</h2>
      </div>

      <div class="send-form-container">
        <form @submit.prevent="sendNotification" class="send-form">
          <div class="form-row">
            <div class="form-group">
              <label>通知类型 *</label>
              <select v-model="sendForm.type" class="form-control" required>
                <option value="">请选择类型</option>
                <option value="EMAIL">邮件</option>
                <option value="SMS">短信</option>
                <option value="SYSTEM">系统通知</option>
              </select>
            </div>
            <div class="form-group">
              <label>使用模板</label>
              <select v-model="selectedTemplate" @change="applyTemplate" class="form-control">
                <option value="">不使用模板</option>
                <option v-for="template in templates" :key="template.id" :value="template">
                  {{ template.name }}
                </option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label>接收人 *</label>
            <input 
              v-model="sendForm.recipient" 
              type="text" 
              class="form-control"
              placeholder="邮箱地址或手机号"
              required
            >
          </div>

          <div class="form-group">
            <label>标题 *</label>
            <input 
              v-model="sendForm.subject" 
              type="text" 
              class="form-control"
              placeholder="通知标题"
              required
            >
          </div>

          <div class="form-group">
            <label>内容 *</label>
            <textarea 
              v-model="sendForm.content" 
              class="form-control"
              rows="8"
              placeholder="通知内容..."
              required
            ></textarea>
          </div>

          <div class="form-group">
            <label>发送时间</label>
            <div class="send-time-options">
              <label class="radio-label">
                <input v-model="sendForm.sendNow" type="radio" :value="true">
                立即发送
              </label>
              <label class="radio-label">
                <input v-model="sendForm.sendNow" type="radio" :value="false">
                定时发送
              </label>
            </div>
            <input 
              v-if="!sendForm.sendNow" 
              v-model="sendForm.scheduledAt" 
              type="datetime-local" 
              class="form-control"
            >
          </div>

          <div class="form-actions">
            <button type="submit" class="btn btn-primary" :disabled="sendLoading">
              {{ sendLoading ? '发送中...' : '发送通知' }}
            </button>
            <button type="button" @click="resetSendForm" class="btn btn-secondary">
              重置
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 模板表单弹窗 -->
    <div v-if="showTemplateForm" class="modal-overlay" @click="closeTemplateForm">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editingTemplate ? '编辑模板' : '新建模板' }}</h3>
          <button @click="closeTemplateForm" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveTemplate">
            <div class="form-group">
              <label>模板名称 *</label>
              <input 
                v-model="templateForm.name" 
                type="text" 
                class="form-control"
                placeholder="模板名称"
                required
              >
            </div>
            <div class="form-group">
              <label>通知类型 *</label>
              <select v-model="templateForm.type" class="form-control" required>
                <option value="">请选择类型</option>
                <option value="EMAIL">邮件</option>
                <option value="SMS">短信</option>
                <option value="SYSTEM">系统通知</option>
              </select>
            </div>
            <div class="form-group">
              <label>标题 *</label>
              <input 
                v-model="templateForm.subject" 
                type="text" 
                class="form-control"
                placeholder="通知标题"
                required
              >
            </div>
            <div class="form-group">
              <label>内容 *</label>
              <textarea 
                v-model="templateForm.content" 
                class="form-control"
                rows="6"
                placeholder="通知内容，可使用变量如 {name}, {amount} 等"
                required
              ></textarea>
            </div>
            <div class="form-actions">
              <button type="button" @click="closeTemplateForm" class="btn btn-secondary">
                取消
              </button>
              <button type="submit" class="btn btn-primary" :disabled="templateLoading">
                {{ templateLoading ? '保存中...' : '保存模板' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 通知详情弹窗 -->
    <div v-if="showNotificationDetail" class="modal-overlay" @click="closeNotificationDetail">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>通知详情</h3>
          <button @click="closeNotificationDetail" class="close-btn">×</button>
        </div>
        <div class="modal-body">
          <div v-if="selectedNotification" class="notification-detail">
            <div class="detail-grid">
              <div class="detail-item">
                <label>通知ID:</label>
                <span>{{ selectedNotification.id }}</span>
              </div>
              <div class="detail-item">
                <label>类型:</label>
                <span :class="`type-badge type-${selectedNotification.type.toLowerCase()}`">
                  {{ getNotificationTypeText(selectedNotification.type) }}
                </span>
              </div>
              <div class="detail-item">
                <label>接收人:</label>
                <span>{{ selectedNotification.recipient }}</span>
              </div>
              <div class="detail-item">
                <label>状态:</label>
                <span :class="`status-badge status-${selectedNotification.status.toLowerCase()}`">
                  {{ getNotificationStatusText(selectedNotification.status) }}
                </span>
              </div>
              <div class="detail-item">
                <label>发送时间:</label>
                <span>{{ formatDate(selectedNotification.sentAt) }}</span>
              </div>
            </div>
            <div class="notification-content">
              <h4>{{ selectedNotification.title }}</h4>
              <div class="content-text">{{ selectedNotification.content }}</div>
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
const notifications = ref<any[]>([])
const templates = ref<any[]>([])
const stats = ref({
  totalNotifications: 0,
  sentNotifications: 0,
  pendingNotifications: 0,
  totalTemplates: 0
})

// 界面状态
const activeTab = ref('notifications')
const notificationSearch = ref('')
const notificationStatusFilter = ref('')
const notificationTypeFilter = ref('')
const showTemplateForm = ref(false)
const showNotificationDetail = ref(false)
const selectedNotification = ref<any>(null)
const editingTemplate = ref<any>(null)
const selectedTemplate = ref<any>(null)
const sendLoading = ref(false)
const templateLoading = ref(false)

// 表单数据
const sendForm = ref({
  type: '',
  recipient: '',
  subject: '',
  content: '',
  sendNow: true,
  scheduledAt: ''
})

const templateForm = ref({
  name: '',
  type: '',
  subject: '',
  content: ''
})

onMounted(async () => {
  await loadNotifications()
  await loadTemplates()
  await loadStats()
})

// 计算属性
const filteredNotifications = computed(() => {
  let filtered = notifications.value

  if (notificationSearch.value) {
    const query = notificationSearch.value.toLowerCase()
    filtered = filtered.filter(notification => 
      notification.title.toLowerCase().includes(query) ||
      notification.content.toLowerCase().includes(query) ||
      notification.recipient.toLowerCase().includes(query)
    )
  }

  if (notificationStatusFilter.value) {
    filtered = filtered.filter(notification => notification.status === notificationStatusFilter.value)
  }

  if (notificationTypeFilter.value) {
    filtered = filtered.filter(notification => notification.type === notificationTypeFilter.value)
  }

  return filtered
})

// 数据加载
const loadNotifications = async () => {
  try {
    const token = localStorage.getItem('token')
    console.log('Loading notifications with token:', token ? 'Token exists' : 'No token')
    
    const response = await fetch('http://localhost:8080/api/notifications/records?page=0&size=50', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    console.log('Notification records response status:', response.status)
    console.log('Notification records response ok:', response.ok)

    if (!response.ok) {
      const errorText = await response.text()
      console.error('Notification records API error:', errorText)
      throw new Error(`Failed to load notification records: ${response.status} ${errorText}`)
    }

    const data = await response.json()
    console.log('Notification records data:', data)
    
    // 检查数据结构
    if (data && data.content && Array.isArray(data.content)) {
      // 转换后端数据格式为前端期望的格式
      notifications.value = data.content.map(record => ({
        id: record.notificationId,
        type: record.type,
        recipient: record.recipient,
        title: record.subject || record.templateId,
        content: record.content,
        status: record.status,
        sentAt: record.sentAt || record.createdAt
      }))
      console.log('Converted notifications:', notifications.value)
    } else {
      console.warn('Unexpected notification data structure:', data)
      notifications.value = []
    }
  } catch (error) {
    console.error('Failed to load notification records:', error)
    // 如果API调用失败，使用模拟数据作为后备
    notifications.value = [
      {
        id: 'notif_001',
        type: 'EMAIL',
        recipient: 'user@example.com',
        title: '案件审核通过通知',
        content: '您的理赔案件已审核通过，理赔金额为5000元，将在3个工作日内到账。',
        status: 'SENT',
        sentAt: '2024-03-15T10:30:00Z'
      },
      {
        id: 'notif_002',
        type: 'SMS',
        recipient: '138****8888',
        title: '定损完成通知',
        content: '您的案件定损已完成，定损金额3200元，请及时查看。',
        status: 'SENT',
        sentAt: '2024-03-15T14:20:00Z'
      },
      {
        id: 'notif_003',
        type: 'SYSTEM',
        recipient: 'agent001',
        title: '新案件分配通知',
        content: '您有新的案件需要处理，案件号：CLAIM_20240315_001',
        status: 'PENDING',
        sentAt: '2024-03-15T16:45:00Z'
      }
    ]
  }
}

const loadTemplates = async () => {
  try {
    // 模拟数据 - 实际应该调用后端API
    templates.value = [
      {
        id: 'template_001',
        name: '案件审核通过模板',
        type: 'EMAIL',
        subject: '理赔案件审核通过通知',
        content: '尊敬的客户，您的理赔案件{claimId}已审核通过，理赔金额为{amount}元，将在3个工作日内到账。如有疑问请联系客服。',
        updatedAt: '2024-03-10T10:00:00Z'
      },
      {
        id: 'template_002',
        name: '定损完成模板',
        type: 'SMS',
        subject: '定损完成通知',
        content: '您的案件{claimId}定损已完成，定损金额{amount}元，请及时查看。',
        updatedAt: '2024-03-12T15:30:00Z'
      },
      {
        id: 'template_003',
        name: '案件分配模板',
        type: 'SYSTEM',
        subject: '新案件分配通知',
        content: '您有新的案件需要处理，案件号：{claimId}，请及时处理。',
        updatedAt: '2024-03-14T09:15:00Z'
      }
    ]
  } catch (error) {
    console.error('Failed to load templates:', error)
  }
}

const loadStats = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await fetch('http://localhost:8080/api/notifications/records/statistics', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const data = await response.json()
      stats.value = {
        totalNotifications: data.totalNotifications || 0,
        sentNotifications: data.sentNotifications || 0,
        pendingNotifications: data.pendingNotifications || 0,
        totalTemplates: data.totalTemplates || 5
      }
    } else {
      // 如果API调用失败，从本地数据计算统计
      const totalNotifications = notifications.value.length
      const sentNotifications = notifications.value.filter(n => n.status === 'SENT').length
      const pendingNotifications = notifications.value.filter(n => n.status === 'PENDING').length
      const totalTemplates = templates.value.length

      stats.value = {
        totalNotifications,
        sentNotifications,
        pendingNotifications,
        totalTemplates
      }
    }
  } catch (error) {
    console.error('Failed to load stats:', error)
    // 从本地数据计算统计作为后备
    const totalNotifications = notifications.value.length
    const sentNotifications = notifications.value.filter(n => n.status === 'SENT').length
    const pendingNotifications = notifications.value.filter(n => n.status === 'PENDING').length
    const totalTemplates = templates.value.length

    stats.value = {
      totalNotifications,
      sentNotifications,
      pendingNotifications,
      totalTemplates
    }
  }
}

const refreshNotifications = async () => {
  await loadNotifications()
  await loadStats()
}

// 通知操作
const sendNotification = async () => {
  sendLoading.value = true
  try {
    const token = localStorage.getItem('token')
    
    // 转换前端数据格式为后端期望的格式
    const requestData = {
      templateCode: sendForm.value.subject || 'CUSTOM',
      channel: getChannelFromType(sendForm.value.type),
      recipient: sendForm.value.recipient,
      variables: {
        subject: sendForm.value.subject,
        content: sendForm.value.content,
        type: sendForm.value.type
      }
    }
    
    const response = await fetch('http://localhost:8080/api/notifications/send', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(requestData)
    })

    if (!response.ok) {
      const errorText = await response.text()
      console.error('Server error:', errorText)
      throw new Error(`发送通知失败: ${response.status}`)
    }

    alert('通知发送成功')
    resetSendForm()
    await refreshNotifications()
  } catch (error) {
    console.error('Send notification failed:', error)
    alert('发送通知失败，请重试')
  } finally {
    sendLoading.value = false
  }
}

const resendNotification = async (notificationId: string) => {
  try {
    // 实际应该调用后端API重新发送
    const notification = notifications.value.find(n => n.id === notificationId)
    if (notification) {
      notification.status = 'SENT'
      notification.sentAt = new Date().toISOString()
    }
    alert('通知重新发送成功')
    await loadStats()
  } catch (error) {
    console.error('Resend notification failed:', error)
    alert('重新发送失败，请重试')
  }
}

const viewNotificationDetail = (notification: any) => {
  selectedNotification.value = notification
  showNotificationDetail.value = true
}

const closeNotificationDetail = () => {
  showNotificationDetail.value = false
  selectedNotification.value = null
}

// 模板操作
const saveTemplate = async () => {
  templateLoading.value = true
  try {
    // 实际应该调用后端API保存模板
    if (editingTemplate.value) {
      // 编辑模板
      const index = templates.value.findIndex(t => t.id === editingTemplate.value.id)
      if (index !== -1) {
        templates.value[index] = {
          ...editingTemplate.value,
          ...templateForm.value,
          updatedAt: new Date().toISOString()
        }
      }
    } else {
      // 新建模板
      const newTemplate = {
        id: 'template_' + Date.now(),
        ...templateForm.value,
        updatedAt: new Date().toISOString()
      }
      templates.value.push(newTemplate)
    }

    alert('模板保存成功')
    closeTemplateForm()
    await loadStats()
  } catch (error) {
    console.error('Save template failed:', error)
    alert('保存模板失败，请重试')
  } finally {
    templateLoading.value = false
  }
}

const editTemplate = (template: any) => {
  editingTemplate.value = template
  templateForm.value = {
    name: template.name,
    type: template.type,
    subject: template.subject,
    content: template.content
  }
  showTemplateForm.value = true
}

const deleteTemplate = async (templateId: string) => {
  if (!confirm('确定要删除这个模板吗？')) return

  try {
    // 实际应该调用后端API删除模板
    const index = templates.value.findIndex(t => t.id === templateId)
    if (index !== -1) {
      templates.value.splice(index, 1)
    }
    alert('模板删除成功')
    await loadStats()
  } catch (error) {
    console.error('Delete template failed:', error)
    alert('删除模板失败，请重试')
  }
}

const useTemplate = (template: any) => {
  activeTab.value = 'send'
  sendForm.value.type = template.type
  sendForm.value.subject = template.subject
  sendForm.value.content = template.content
}

const applyTemplate = () => {
  if (selectedTemplate.value) {
    sendForm.value.type = selectedTemplate.value.type
    sendForm.value.subject = selectedTemplate.value.subject
    sendForm.value.content = selectedTemplate.value.content
  }
}

const closeTemplateForm = () => {
  showTemplateForm.value = false
  editingTemplate.value = null
  templateForm.value = {
    name: '',
    type: '',
    subject: '',
    content: ''
  }
}

const resetSendForm = () => {
  sendForm.value = {
    type: '',
    recipient: '',
    subject: '',
    content: '',
    sendNow: true,
    scheduledAt: ''
  }
  selectedTemplate.value = null
}

// 工具函数
const getChannelFromType = (type: string) => {
  const channelMap: Record<string, string> = {
    'EMAIL': 'SMS',  // 后端只支持 SMS 和 WECHAT
    'SMS': 'SMS',
    'SYSTEM': 'WECHAT'  // 系统通知映射为微信
  }
  return channelMap[type] || 'SMS'
}

const getNotificationTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'EMAIL': '邮件',
    'SMS': '短信',
    'SYSTEM': '系统通知'
  }
  return typeMap[type] || type
}

const getNotificationStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'SENT': '已发送',
    'PENDING': '待发送',
    'FAILED': '发送失败'
  }
  return statusMap[status] || status
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.notification-view {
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

/* 标签页 */
.tabs {
  display: flex;
  border-bottom: 2px solid #f1f3f4;
  margin-bottom: 20px;
}

.tab-btn {
  padding: 12px 20px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 16px;
  color: #6c757d;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: #007bff;
}

.tab-btn.active {
  color: #007bff;
  border-bottom-color: #007bff;
}

/* 标签页内容 */
.tab-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

.content-header {
  background: #f8f9fa;
  padding: 20px;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.content-header h2 {
  margin: 0;
  color: #2c3e50;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.search-box {
  display: flex;
  align-items: center;
}

.search-input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 250px;
}

/* 过滤栏 */
.filter-bar {
  padding: 15px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  gap: 15px;
}

.filter-select {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

/* 通知列表 */
.notifications-list {
  padding: 20px;
}

.notifications-table table {
  width: 100%;
  border-collapse: collapse;
}

.notifications-table th,
.notifications-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #dee2e6;
}

.notifications-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #495057;
}

.notification-id {
  font-family: monospace;
  font-size: 12px;
}

.title-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.type-email {
  background: #d1ecf1;
  color: #0c5460;
}

.type-sms {
  background: #fff3cd;
  color: #856404;
}

.type-system {
  background: #d4edda;
  color: #155724;
}

.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-sent {
  background: #d4edda;
  color: #155724;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-failed {
  background: #f8d7da;
  color: #721c24;
}

.action-buttons {
  display: flex;
  gap: 5px;
}

/* 模板网格 */
.templates-grid {
  padding: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.template-card {
  border: 1px solid #dee2e6;
  border-radius: 8px;
  overflow: hidden;
  transition: box-shadow 0.2s;
}

.template-card:hover {
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.template-header {
  background: #f8f9fa;
  padding: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.template-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 16px;
}

.template-actions {
  display: flex;
  gap: 5px;
}

.template-info {
  padding: 15px;
}

.template-type {
  margin-bottom: 10px;
}

.template-subject {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.template-preview {
  color: #6c757d;
  font-size: 14px;
  line-height: 1.4;
}

.template-footer {
  padding: 15px;
  background: #f8f9fa;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.template-date {
  font-size: 12px;
  color: #6c757d;
}

/* 发送表单 */
.send-form-container {
  padding: 20px;
}

.send-form {
  max-width: 600px;
  margin: 0 auto;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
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

.form-control:focus {
  outline: none;
  border-color: #80bdff;
  box-shadow: 0 0 0 0.2rem rgba(0,123,255,.25);
}

.send-time-options {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-top: 30px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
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
  max-width: 600px;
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

/* 通知详情 */
.notification-detail {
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

.notification-content {
  border-top: 1px solid #dee2e6;
  padding-top: 15px;
}

.notification-content h4 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.content-text {
  color: #495057;
  line-height: 1.6;
  white-space: pre-wrap;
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

.btn-danger {
  background: #dc3545;
  color: white;
}

.btn-danger:hover {
  background: #c82333;
}

.btn-sm {
  padding: 4px 8px;
  font-size: 12px;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 响应式 */
@media (max-width: 768px) {
  .notification-view {
    padding: 10px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .tabs {
    flex-direction: column;
  }
  
  .content-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .header-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .filter-bar {
    flex-direction: column;
  }
  
  .notifications-table {
    overflow-x: auto;
  }
  
  .templates-grid {
    grid-template-columns: 1fr;
  }
  
  .form-row {
    grid-template-columns: 1fr;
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