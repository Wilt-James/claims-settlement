<template>
  <div class="new-claim">
    <h2>提交索赔申请</h2>
    <form @submit.prevent="submitClaim" class="claim-form">
      <div class="form-group">
        <label for="policyNo">保单号 *</label>
        <input
          id="policyNo"
          v-model="form.policyNo"
          type="text"
          required
          maxlength="64"
          placeholder="请输入保单号"
        />
      </div>
      
      <div class="form-group">
        <label for="channel">提交渠道 *</label>
        <select id="channel" v-model="form.channel" required>
          <option value="">请选择</option>
          <option value="WEB">网页</option>
          <option value="APP">手机APP</option>
          <option value="CALL">电话报案</option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="accidentAt">事故时间</label>
        <input
          id="accidentAt"
          v-model="form.accidentAt"
          type="datetime-local"
        />
      </div>
      
      <div class="form-group">
        <label for="description">事故描述</label>
        <textarea
          id="description"
          v-model="form.description"
          rows="4"
          maxlength="2000"
          placeholder="请详细描述事故经过"
        ></textarea>
      </div>
      
      <button type="submit" :disabled="submitting" class="submit-btn">
        {{ submitting ? '提交中...' : '提交申请' }}
      </button>
    </form>
    
    <div v-if="result" class="result">
      <h3>提交成功</h3>
      <p>案件号：{{ result.id }}</p>
      <RouterLink :to="`/claims/${result.id}`" class="btn">查看详情</RouterLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useClaimsStore } from '@/stores/claims'

const claimsStore = useClaimsStore()

const form = ref({
  policyNo: '',
  channel: '',
  accidentAt: '',
  description: ''
})

const submitting = ref(false)
const result = ref<{ id: string } | null>(null)

const submitClaim = async () => {
  submitting.value = true
  try {
    const response = await claimsStore.createClaim(form.value)
    result.value = response
    // Reset form
    form.value = {
      policyNo: '',
      channel: '',
      accidentAt: '',
      description: ''
    }
  } catch (error) {
    console.error('提交失败:', error)
    alert('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.claim-form {
  max-width: 600px;
  margin: 0 auto;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.submit-btn {
  width: 100%;
  padding: 1rem;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1.1rem;
  cursor: pointer;
}

.submit-btn:hover:not(:disabled) {
  background: #369870;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.result {
  margin-top: 2rem;
  padding: 1rem;
  background: #f0f9ff;
  border: 1px solid #0ea5e9;
  border-radius: 4px;
  text-align: center;
}

.btn {
  display: inline-block;
  padding: 0.5rem 1rem;
  background: #42b983;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  margin-top: 1rem;
}
</style>