<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">分账结果</div>
      <div class="actions">
        <el-button @click="$router.push(`/orders/${orderId}/assign`)">返回分配</el-button>
        <el-button type="primary" :icon="Refresh" @click="recalculate">重新计算</el-button>
      </div>
    </header>

    <main class="page">
      <section class="section">
        <div class="page-head">
          <div>
            <h2>{{ order?.storeName || '拼单账单' }}</h2>
            <p class="muted">每个人的菜品金额、优惠分摊和最终应付金额</p>
          </div>
          <div class="total">合计 <span class="money">¥{{ total }}</span></div>
        </div>

        <el-table :data="bills" v-loading="loading" empty-text="暂无账单，请先分配菜品并计算">
          <el-table-column prop="participantName" label="参与人" min-width="120" />
          <el-table-column prop="foodAmount" label="菜品" width="100" />
          <el-table-column prop="discountShare" label="优惠" width="100">
            <template #default="{ row }">-{{ row.discountShare }}</template>
          </el-table-column>
          <el-table-column prop="deliveryShare" label="配送费" width="100" />
          <el-table-column prop="packageShare" label="包装费" width="100" />
          <el-table-column prop="payableAmount" label="应付" width="110">
            <template #default="{ row }"><span class="money">¥{{ row.payableAmount }}</span></template>
          </el-table-column>
          <el-table-column label="收款文案" min-width="280">
            <template #default="{ row }">
              <div class="copy-line">
                <span>{{ row.copyText }}</span>
                <el-button link type="primary" :icon="CopyDocument" @click="copy(row.copyText)">复制</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CopyDocument, Refresh } from '@element-plus/icons-vue'
import { calculateBills, getBills, getOrder, type BillResult, type OrderDetail } from '../api/orderApi'

const route = useRoute()
const orderId = computed(() => route.params.id as string)
const order = ref<OrderDetail | null>(null)
const bills = ref<BillResult[]>([])
const loading = ref(false)
const total = computed(() => bills.value.reduce((sum, bill) => sum + Number(bill.payableAmount), 0).toFixed(2))

onMounted(load)

async function load() {
  loading.value = true
  try {
    order.value = await getOrder(orderId.value) as OrderDetail
    bills.value = await getBills(orderId.value) as BillResult[]
  } finally {
    loading.value = false
  }
}

async function recalculate() {
  bills.value = await calculateBills(orderId.value) as BillResult[]
  ElMessage.success('已重新计算')
}

async function copy(text: string) {
  await navigator.clipboard.writeText(text)
  ElMessage.success('已复制')
}
</script>

<style scoped>
h2,
p {
  margin: 0;
}

.total {
  font-size: 18px;
}

.copy-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
</style>
