<template>
  <section>
    <div class="page-head">
      <div>
        <h2>数据概览</h2>
        <p class="muted">系统运行、识别任务和分账结果汇总</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <div class="stats" v-loading="loading">
      <div v-for="item in statCards" :key="item.label" class="stat-card">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminDashboard, type AdminDashboard } from '../api/adminApi'

const loading = ref(false)
const data = ref<AdminDashboard | null>(null)

const statCards = computed(() => [
  { label: '用户总数', value: data.value?.userCount ?? 0 },
  { label: '启用用户', value: data.value?.enabledUserCount ?? 0 },
  { label: '订单总数', value: data.value?.orderCount ?? 0 },
  { label: 'OCR 成功', value: data.value?.ocrSuccessCount ?? 0 },
  { label: 'OCR 失败', value: data.value?.ocrFailedCount ?? 0 },
  { label: '账单数量', value: data.value?.billCount ?? 0 },
  { label: '实付汇总', value: `¥${Number(data.value?.actualPayTotal ?? 0).toFixed(2)}` }
])

onMounted(load)

async function load() {
  loading.value = true
  try {
    data.value = await getAdminDashboard()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
h2,
p {
  margin: 0;
}

.stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.stat-card {
  min-height: 112px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 18px;
  background: #fff;
  border: 1px solid #e8ecf3;
  border-radius: 8px;
}

.stat-card span {
  color: #687385;
}

.stat-card strong {
  font-size: 30px;
  color: #0f766e;
}
</style>
