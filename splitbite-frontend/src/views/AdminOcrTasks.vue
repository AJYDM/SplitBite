<template>
  <section class="section">
    <div class="page-head">
      <div>
        <h2>OCR 任务</h2>
        <p class="muted">查看识别任务状态、失败原因和关联订单</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <div class="filters">
      <el-select v-model="filters.status" placeholder="任务状态" clearable>
        <el-option label="成功" value="SUCCESS" />
        <el-option label="失败" value="FAILED" />
        <el-option label="运行中" value="RUNNING" />
        <el-option label="等待中" value="PENDING" />
      </el-select>
      <el-input-number v-model="filters.orderId" placeholder="订单ID" :min="1" controls-position="right" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="tasks" v-loading="loading">
      <el-table-column prop="id" label="任务ID" width="90" />
      <el-table-column prop="orderId" label="订单ID" width="90" />
      <el-table-column prop="storeName" label="店铺" min-width="150" />
      <el-table-column prop="taskStatus" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.taskStatus === 'FAILED' ? 'danger' : row.taskStatus === 'SUCCESS' ? 'success' : 'info'">
            {{ row.taskStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="errorMessage" label="失败原因" min-width="260" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column prop="updatedAt" label="更新时间" min-width="180" />
    </el-table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { listAdminOcrTasks, type AdminOcrTask } from '../api/adminApi'

const loading = ref(false)
const tasks = ref<AdminOcrTask[]>([])
const filters = reactive<{ status: string; orderId: number | undefined }>({
  status: '',
  orderId: undefined
})

onMounted(load)

async function load() {
  loading.value = true
  try {
    tasks.value = await listAdminOcrTasks({ status: filters.status, orderId: filters.orderId || '' })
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

.filters {
  display: grid;
  grid-template-columns: 160px 160px auto;
  gap: 10px;
  margin-bottom: 16px;
}
</style>
