<template>
  <div class="admin-view">
    <div class="admin-header">
      <h1>系统管理</h1>
      <p>管理系统配置、用户权限和数据统计</p>
    </div>

    <!-- 统计概览 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <h3>{{ stats.totalClaims }}</h3>
          <p>总案件数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">⏳</div>
        <div class="stat-content">
          <h3>{{ stats.pendingClaims }}</h3>
          <p>待处理案件</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <h3>{{ stats.approvedClaims }}</h3>
          <p>已批准案件</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <h3>{{ stats.totalUsers }}</h3>
          <p>系统用户</p>
        </div>
      </div>
    </div>

    <!-- 管理功能模块 -->
    <div class="admin-modules">
      <!-- 用户管理 -->
      <div class="module-card">
        <div class="module-header">
          <h2>👥 用户管理</h2>
          <button @click="refreshUsers" class="btn btn-secondary">刷新</button>
        </div>
        <div class="module-content">
          <div v-if="users.length > 0" class="users-table">
            <table>
              <thead>
                <tr>
                  <th>用户名</th>
                  <th>显示名称</th>
                  <th>角色</th>
                  <th>状态</th>
                  <th>创建时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in users" :key="user.id">
                  <td>{{ user.username }}</td>
                  <td>{{ user.displayName }}</td>
                  <td>
                    <span :class="`role-badge role-${user.role.toLowerCase()}`">
                      {{ getRoleText(user.role) }}
                    </span>
                  </td>
                  <td>
                    <span :class="`status-badge ${user.active ? 'success' : 'error'}`">
                      {{ user.active ? '活跃' : '禁用' }}
                    </span>
                  </td>
                  <td>{{ formatDate(user.createdAt) }}</td>
                  <td>
                    <button 
                      @click="toggleUserStatus(user)" 
                      :class="`btn btn-sm ${user.active ? 'btn-warning' : 'btn-success'}`"
                    >
                      {{ user.active ? '禁用' : '启用' }}
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-else class="no-data">
            <p>暂无用户数据</p>
          </div>
        </div>
      </div>

      <!-- 系统配置 -->
      <div class="module-card">
        <div class="module-header">
          <h2>⚙️ 系统配置</h2>
          <button @click="saveConfig" class="btn btn-primary" :disabled="configLoading">
            {{ configLoading ? '保存中...' : '保存配置' }}
          </button>
        </div>
        <div class="module-content">
          <div class="config-form">
            <div class="form-group">
              <label>文件上传大小限制 (MB)</label>
              <input 
                v-model.number="config.maxFileSize" 
                type="number" 
                class="form-control"
                min="1"
                max="100"
              >
            </div>
            <div class="form-group">
              <label>案件自动关闭天数</label>
              <input 
                v-model.number="config.autoCloseDays" 
                type="number" 
                class="form-control"
                min="1"
                max="365"
              >
            </div>
            <div class="form-group">
              <label>系统维护模式</label>
              <div class="checkbox-group">
                <label class="checkbox-label">
                  <input 
                    v-model="config.maintenanceMode" 
                    type="checkbox"
                  >
                  启用维护模式
                </label>
              </div>
            </div>
            <div class="form-group">
              <label>维护公告</label>
              <textarea 
                v-model="config.maintenanceMessage" 
                class="form-control"
                rows="3"
                placeholder="维护期间的公告信息..."
              ></textarea>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据统计 -->
      <div class="module-card">
        <div class="module-header">
          <h2>📈 数据统计</h2>
          <select v-model="statsTimeRange" @change="loadStats" class="form-control" style="width: auto;">
            <option value="7">最近7天</option>
            <option value="30">最近30天</option>
            <option value="90">最近90天</option>
          </select>
        </div>
        <div class="module-content">
          <div class="stats-details">
            <div class="stat-row">
              <span class="stat-label">新建案件:</span>
              <span class="stat-value">{{ detailedStats.newClaims }}</span>
            </div>
            <div class="stat-row">
              <span class="stat-label">已完成案件:</span>
              <span class="stat-value">{{ detailedStats.completedClaims }}</span>
            </div>
            <div class="stat-row">
              <span class="stat-label">平均处理时间:</span>
              <span class="stat-value">{{ detailedStats.avgProcessingTime }} 小时</span>
            </div>
            <div class="stat-row">
              <span class="stat-label">总理赔金额:</span>
              <span class="stat-value">¥{{ detailedStats.totalPayoutAmount?.toLocaleString() }}</span>
            </div>
            <div class="stat-row">
              <span class="stat-label">用户活跃度:</span>
              <span class="stat-value">{{ detailedStats.userActivity }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 系统日志 -->
      <div class="module-card">
        <div class="module-header">
          <h2>📋 系统日志</h2>
          <button @click="refreshLogs" class="btn btn-secondary">刷新日志</button>
        </div>
        <div class="module-content">
          <div v-if="logs.length > 0" class="logs-container">
            <div v-for="log in logs" :key="log.id" class="log-entry">
              <div class="log-time">{{ formatDate(log.timestamp) }}</div>
              <div :class="`log-level log-${log.level.toLowerCase()}`">{{ log.level }}</div>
              <div class="log-message">{{ log.message }}</div>
              <div v-if="log.user" class="log-user">{{ log.user }}</div>
            </div>
          </div>
          <div v-else class="no-data">
            <p>暂无日志数据</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

// 统计数据
const stats = ref({
  totalClaims: 0,
  pendingClaims: 0,
  approvedClaims: 0,
  totalUsers: 0
})

const detailedStats = ref({
  newClaims: 0,
  completedClaims: 0,
  avgProcessingTime: 0,
  totalPayoutAmount: 0,
  userActivity: 0
})

const statsTimeRange = ref('30')

// 用户管理
const users = ref<any[]>([])

// 系统配置
const config = ref({
  maxFileSize: 50,
  autoCloseDays: 30,
  maintenanceMode: false,
  maintenanceMessage: ''
})

const configLoading = ref(false)

// 系统日志
const logs = ref<any[]>([])

onMounted(async () => {
  await loadStats()
  await loadUsers()
  await loadConfig()
  await loadLogs()
})

const loadStats = async () => {
  try {
    // 模拟数据 - 实际应该调用后端API
    stats.value = {
      totalClaims: 156,
      pendingClaims: 23,
      approvedClaims: 98,
      totalUsers: 12
    }

    detailedStats.value = {
      newClaims: 15,
      completedClaims: 42,
      avgProcessingTime: 18.5,
      totalPayoutAmount: 2580000,
      userActivity: 85
    }
  } catch (error) {
    console.error('Failed to load stats:', error)
  }
}

const loadUsers = async () => {
  try {
    // 模拟数据 - 实际应该调用后端API
    users.value = [
      {
        id: '1',
        username: 'admin',
        displayName: '系统管理员',
        role: 'ADMIN',
        active: true,
        createdAt: '2024-01-15T10:30:00Z'
      },
      {
        id: '2',
        username: 'manager',
        displayName: '理赔经理',
        role: 'MANAGER',
        active: true,
        createdAt: '2024-01-20T14:20:00Z'
      },
      {
        id: '3',
        username: 'agent',
        displayName: '理赔专员',
        role: 'AGENT',
        active: true,
        createdAt: '2024-02-01T09:15:00Z'
      }
    ]
  } catch (error) {
    console.error('Failed to load users:', error)
  }
}

const refreshUsers = async () => {
  await loadUsers()
}

const toggleUserStatus = async (user: any) => {
  try {
    // 实际应该调用后端API
    user.active = !user.active
    alert(`用户 ${user.displayName} 已${user.active ? '启用' : '禁用'}`)
  } catch (error) {
    console.error('Failed to toggle user status:', error)
    alert('操作失败，请重试')
  }
}

const loadConfig = async () => {
  try {
    // 模拟数据 - 实际应该调用后端API
    config.value = {
      maxFileSize: 50,
      autoCloseDays: 30,
      maintenanceMode: false,
      maintenanceMessage: ''
    }
  } catch (error) {
    console.error('Failed to load config:', error)
  }
}

const saveConfig = async () => {
  configLoading.value = true
  try {
    // 实际应该调用后端API保存配置
    await new Promise(resolve => setTimeout(resolve, 1000)) // 模拟API调用
    alert('配置保存成功')
  } catch (error) {
    console.error('Failed to save config:', error)
    alert('配置保存失败，请重试')
  } finally {
    configLoading.value = false
  }
}

const loadLogs = async () => {
  try {
    // 模拟数据 - 实际应该调用后端API
    logs.value = [
      {
        id: '1',
        timestamp: '2024-03-15T10:30:00Z',
        level: 'INFO',
        message: '用户登录成功',
        user: 'admin'
      },
      {
        id: '2',
        timestamp: '2024-03-15T10:25:00Z',
        level: 'INFO',
        message: '案件创建成功',
        user: 'agent'
      },
      {
        id: '3',
        timestamp: '2024-03-15T10:20:00Z',
        level: 'WARN',
        message: '文件上传大小超出限制',
        user: 'agent'
      },
      {
        id: '4',
        timestamp: '2024-03-15T10:15:00Z',
        level: 'ERROR',
        message: '数据库连接超时',
        user: 'system'
      }
    ]
  } catch (error) {
    console.error('Failed to load logs:', error)
  }
}

const refreshLogs = async () => {
  await loadLogs()
}

const getRoleText = (role: string) => {
  const roleMap: Record<string, string> = {
    'ADMIN': '管理员',
    'MANAGER': '经理',
    'AGENT': '专员'
  }
  return roleMap[role] || role
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.admin-view {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.admin-header {
  margin-bottom: 30px;
  text-align: center;
}

.admin-header h1 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.admin-header p {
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
  font-size: 2em;
  color: #2c3e50;
}

.stat-content p {
  margin: 5px 0 0 0;
  color: #7f8c8d;
}

/* 管理模块 */
.admin-modules {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.module-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  overflow: hidden;
}

.module-header {
  background: #f8f9fa;
  padding: 20px;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: between;
  align-items: center;
}

.module-header h2 {
  margin: 0;
  color: #2c3e50;
}

.module-content {
  padding: 20px;
}

/* 用户表格 */
.users-table table {
  width: 100%;
  border-collapse: collapse;
}

.users-table th,
.users-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #dee2e6;
}

.users-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #495057;
}

.role-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.role-admin {
  background: #dc3545;
  color: white;
}

.role-manager {
  background: #fd7e14;
  color: white;
}

.role-agent {
  background: #20c997;
  color: white;
}

.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.success {
  background: #d4edda;
  color: #155724;
}

.status-badge.error {
  background: #f8d7da;
  color: #721c24;
}

/* 配置表单 */
.config-form {
  max-width: 500px;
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

.checkbox-group {
  margin-top: 5px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

/* 统计详情 */
.stats-details {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stat-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f1f3f4;
}

.stat-label {
  color: #495057;
  font-weight: 500;
}

.stat-value {
  color: #2c3e50;
  font-weight: 600;
}

/* 日志 */
.logs-container {
  max-height: 400px;
  overflow-y: auto;
}

.log-entry {
  display: grid;
  grid-template-columns: 150px 80px 1fr 100px;
  gap: 15px;
  padding: 10px 0;
  border-bottom: 1px solid #f1f3f4;
  align-items: center;
}

.log-time {
  font-size: 12px;
  color: #6c757d;
}

.log-level {
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 11px;
  font-weight: 500;
  text-align: center;
}

.log-info {
  background: #d1ecf1;
  color: #0c5460;
}

.log-warn {
  background: #fff3cd;
  color: #856404;
}

.log-error {
  background: #f8d7da;
  color: #721c24;
}

.log-message {
  color: #495057;
}

.log-user {
  font-size: 12px;
  color: #6c757d;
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
  display: inline-block;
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

.no-data {
  text-align: center;
  color: #6c757d;
  padding: 40px 20px;
}

/* 响应式 */
@media (max-width: 768px) {
  .admin-view {
    padding: 10px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .module-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .users-table {
    overflow-x: auto;
  }
  
  .log-entry {
    grid-template-columns: 1fr;
    gap: 5px;
  }
}
</style>