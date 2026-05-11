<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">订单校对</div>
      <div class="actions">
        <el-button @click="$router.push('/orders')">返回列表</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存校对</el-button>
      </div>
    </header>

    <main class="page" v-if="order">
      <section class="section">
        <div class="page-head">
          <div>
            <h2>{{ order.storeName || '未识别店铺' }}</h2>
            <p class="muted">请核对菜品、优惠、配送费、包装费与实付金额</p>
          </div>
          <el-button type="success" @click="$router.push(`/orders/${order.id}/assign`)">去分配菜品</el-button>
        </div>
        <el-form :model="order" label-width="96px">
          <el-form-item label="店铺名称">
            <el-input v-model="order.storeName" />
          </el-form-item>
          <el-row :gutter="12">
            <el-col :span="6"><el-form-item label="菜品小计"><el-input-number v-model="order.totalFoodAmount" :precision="2" :min="0" /></el-form-item></el-col>
            <el-col :span="6"><el-form-item label="优惠金额"><el-input-number v-model="order.discountAmount" :precision="2" :min="0" /></el-form-item></el-col>
            <el-col :span="6"><el-form-item label="配送费"><el-input-number v-model="order.deliveryFee" :precision="2" :min="0" /></el-form-item></el-col>
            <el-col :span="6"><el-form-item label="包装费"><el-input-number v-model="order.packageFee" :precision="2" :min="0" /></el-form-item></el-col>
          </el-row>
          <el-form-item label="实付金额">
            <el-input-number v-model="order.actualPayAmount" :precision="2" :min="0" />
          </el-form-item>
        </el-form>
      </section>

      <section class="section">
        <div class="page-head">
          <h3>菜品明细</h3>
          <el-button :icon="Plus" @click="addItem">添加菜品</el-button>
        </div>
        <el-table :data="order.items">
          <el-table-column label="菜品名称" min-width="180">
            <template #default="{ row }"><el-input v-model="row.itemName" /></template>
          </el-table-column>
          <el-table-column label="单价" width="150">
            <template #default="{ row }"><el-input-number v-model="row.unitPrice" :precision="2" :min="0" /></template>
          </el-table-column>
          <el-table-column label="数量" width="130">
            <template #default="{ row }"><el-input-number v-model="row.quantity" :min="1" /></template>
          </el-table-column>
          <el-table-column label="金额" width="150">
            <template #default="{ row }"><el-input-number v-model="row.itemAmount" :precision="2" :min="0" /></template>
          </el-table-column>
          <el-table-column width="90">
            <template #default="{ $index }"><el-button link type="danger" @click="removeItem($index)">删除</el-button></template>
          </el-table-column>
        </el-table>
      </section>

      <section class="section">
        <h3>OCR 原始文本</h3>
        <el-input v-model="order.ocrText" type="textarea" :rows="7" readonly />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getOrder, updateOrder, type OrderDetail } from '../api/orderApi'

const route = useRoute()
const router = useRouter()
const order = ref<OrderDetail | null>(null)
const saving = ref(false)

onMounted(async () => {
  order.value = await getOrder(route.params.id as string) as OrderDetail
})

function addItem() {
  order.value?.items.push({ itemName: '', unitPrice: 0, quantity: 1, itemAmount: 0 })
}

function removeItem(index: number) {
  order.value?.items.splice(index, 1)
}

async function save() {
  if (!order.value) return
  saving.value = true
  try {
    order.value = await updateOrder(order.value.id, order.value) as OrderDetail
    ElMessage.success('校对结果已保存')
    router.push(`/orders/${order.value.id}/assign`)
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
h2,
h3,
p {
  margin: 0;
}
</style>
