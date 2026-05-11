<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">SplitBite</div>
      <div class="actions">
        <el-button v-if="role === 'ADMIN'" :icon="Monitor" @click="$router.push('/admin/dashboard')">管理后台</el-button>
        <el-button :icon="Upload" type="primary" @click="$router.push('/orders/upload')">上传订单</el-button>
        <el-button :icon="SwitchButton" @click="logout">退出</el-button>
      </div>
    </header>

    <main class="page">
      <div class="page-head">
        <div>
          <h2>我的拼单订单</h2>
          <p class="muted">管理 OCR 识别、订单校对和分账结果</p>
        </div>
      </div>

      <section class="section">
        <el-table :data="orders" v-loading="loading" empty-text="暂无订单，先上传一张外卖截图">
          <el-table-column prop="storeName" label="店铺" min-width="160" />
          <el-table-column prop="status" label="状态" width="130">
            <template #default="{ row }">
              <el-tag>{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="actualPayAmount" label="实付金额" width="120">
            <template #default="{ row }">
              <span class="money">¥{{ row.actualPayAmount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push(`/orders/${row.id}/edit`)">校对</el-button>
              <el-button link type="primary" @click="$router.push(`/orders/${row.id}/assign`)">分配</el-button>
              <el-button link type="primary" @click="$router.push(`/orders/${row.id}/bills`)">账单</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Monitor, SwitchButton, Upload } from '@element-plus/icons-vue'
import { listOrders, type OrderDetail } from '../api/orderApi'

const router = useRouter()
const orders = ref<OrderDetail[]>([])
const loading = ref(false)
const role = localStorage.getItem('role')

onMounted(load)

async function load() {
  loading.value = true
  try {
    orders.value = await listOrders() as OrderDetail[]
  } finally {
    loading.value = false
  }
}

function logout() {
  localStorage.clear()
  router.push('/login')
}

function statusText(status: string) {
  const map: Record<string, string> = {
    RECOGNIZING: '识别中',
    NEED_REVIEW: '待校对',
    CONFIRMED: '已校对',
    CREATED: '已创建'
  }
  return map[status] || status
}
</script>

<style scoped>
h2 {
  margin: 0 0 6px;
}

p {
  margin: 0;
}
</style>
