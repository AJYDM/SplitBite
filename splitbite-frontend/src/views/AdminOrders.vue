<template>
  <section class="section">
    <div class="page-head">
      <div>
        <h2>订单管理</h2>
        <p class="muted">查看全量订单、识别状态和订单明细</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <div class="filters">
      <el-input v-model="filters.keyword" placeholder="搜索店铺、用户名或昵称" clearable />
      <el-select v-model="filters.status" placeholder="订单状态" clearable>
        <el-option label="待校对" value="NEED_REVIEW" />
        <el-option label="已校对" value="CONFIRMED" />
        <el-option label="识别中" value="RECOGNIZING" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="orders" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="storeName" label="店铺" min-width="150" />
      <el-table-column label="用户" min-width="140">
        <template #default="{ row }">{{ row.username }} / {{ row.nickname }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }"><el-tag>{{ row.status }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="actualPayAmount" label="实付" width="110">
        <template #default="{ row }"><span class="money">¥{{ row.actualPayAmount }}</span></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-drawer v-model="drawerVisible" title="订单详情" size="48%">
      <template v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="店铺">{{ detail.storeName }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
          <el-descriptions-item label="菜品小计">¥{{ detail.totalFoodAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ detail.actualPayAmount }}</el-descriptions-item>
          <el-descriptions-item label="优惠">¥{{ detail.discountAmount }}</el-descriptions-item>
          <el-descriptions-item label="配送/包装">¥{{ detail.deliveryFee }} / ¥{{ detail.packageFee }}</el-descriptions-item>
        </el-descriptions>
        <h3>菜品</h3>
        <el-table :data="detail.items">
          <el-table-column prop="itemName" label="名称" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="itemAmount" label="金额" width="100" />
        </el-table>
        <h3>OCR 文本</h3>
        <el-input :model-value="detail.ocrText" type="textarea" :rows="8" readonly />
      </template>
    </el-drawer>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminOrder, listAdminOrders, type AdminOrder } from '../api/adminApi'
import type { OrderDetail } from '../api/orderApi'

const loading = ref(false)
const orders = ref<AdminOrder[]>([])
const drawerVisible = ref(false)
const detail = ref<OrderDetail | null>(null)
const filters = reactive({ keyword: '', status: '' })

onMounted(load)

async function load() {
  loading.value = true
  try {
    orders.value = await listAdminOrders(filters)
  } finally {
    loading.value = false
  }
}

async function openDetail(id: number) {
  detail.value = await getAdminOrder(id)
  drawerVisible.value = true
}
</script>

<style scoped>
h2,
h3,
p {
  margin: 0;
}

h3 {
  margin-top: 18px;
  margin-bottom: 10px;
}

.filters {
  display: grid;
  grid-template-columns: minmax(220px, 1fr) 160px auto;
  gap: 10px;
  margin-bottom: 16px;
}
</style>
