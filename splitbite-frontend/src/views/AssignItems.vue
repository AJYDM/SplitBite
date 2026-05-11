<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">菜品分配</div>
      <div class="actions">
        <el-button @click="$router.push(`/orders/${orderId}/edit`)">返回校对</el-button>
        <el-button type="primary" :loading="saving" @click="saveAndCalculate">保存并计算</el-button>
      </div>
    </header>

    <main class="page" v-if="order">
      <section class="section">
        <div class="page-head">
          <div>
            <h2>{{ order.storeName }}</h2>
            <p class="muted">把每个菜品金额分给对应同学，系统会自动分摊优惠和费用</p>
          </div>
          <div class="add-person">
            <el-input v-model="newName" placeholder="参与人姓名" />
            <el-button :icon="Plus" @click="createParticipant">添加</el-button>
          </div>
        </div>

        <el-alert
          v-if="order.participants.length === 0"
          title="请先添加参与人，再分配菜品"
          type="info"
          show-icon
          :closable="false"
        />

        <el-table :data="rows" class="assign-table">
          <el-table-column prop="itemName" label="菜品" min-width="160" />
          <el-table-column prop="itemAmount" label="金额" width="110">
            <template #default="{ row }">¥{{ row.itemAmount }}</template>
          </el-table-column>
          <el-table-column label="分配给" min-width="180">
            <template #default="{ row }">
              <el-select v-model="row.participantId" placeholder="选择参与人" filterable>
                <el-option v-for="p in order.participants" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="分配金额" width="180">
            <template #default="{ row }">
              <el-input-number v-model="row.assignedAmount" :precision="2" :min="0" />
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section class="section">
        <h3>参与人</h3>
        <el-space wrap>
          <el-tag v-for="p in order.participants" :key="p.id" closable @close="removeParticipant(p.id)">
            {{ p.name }}
          </el-tag>
        </el-space>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  addParticipant,
  calculateBills,
  deleteParticipant,
  getOrder,
  saveAssignments,
  type Assignment,
  type OrderDetail
} from '../api/orderApi'

interface AssignRow {
  itemId: number
  itemName: string
  itemAmount: number
  participantId?: number
  assignedAmount: number
}

const route = useRoute()
const router = useRouter()
const orderId = computed(() => route.params.id as string)
const order = ref<OrderDetail | null>(null)
const rows = ref<AssignRow[]>([])
const newName = ref('')
const saving = ref(false)

onMounted(load)

async function load() {
  order.value = await getOrder(orderId.value) as OrderDetail
  rows.value = order.value.items.map((item) => {
    const existed = order.value?.assignments.find((a) => a.itemId === item.id)
    return {
      itemId: item.id!,
      itemName: item.itemName,
      itemAmount: Number(item.itemAmount),
      participantId: existed?.participantId,
      assignedAmount: Number(existed?.assignedAmount ?? item.itemAmount)
    }
  })
}

async function createParticipant() {
  const name = newName.value.trim()
  if (!name) return
  const participant = await addParticipant(orderId.value, name)
  order.value?.participants.push(participant)
  newName.value = ''
}

async function removeParticipant(participantId: number) {
  await deleteParticipant(orderId.value, participantId)
  rows.value.forEach((row) => {
    if (row.participantId === participantId) row.participantId = undefined
  })
  await load()
}

async function saveAndCalculate() {
  if (!order.value) return
  const invalid = rows.value.some((row) => !row.participantId)
  if (invalid) {
    ElMessage.warning('每个菜品都需要选择参与人')
    return
  }
  saving.value = true
  try {
    const assignments: Assignment[] = rows.value.map((row) => ({
      itemId: row.itemId,
      participantId: row.participantId!,
      assignedQuantity: 1,
      assignedAmount: row.assignedAmount
    }))
    await saveAssignments(orderId.value, assignments)
    await calculateBills(orderId.value)
    ElMessage.success('分账计算完成')
    router.push(`/orders/${orderId.value}/bills`)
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

.add-person {
  display: grid;
  grid-template-columns: minmax(160px, 220px) auto;
  gap: 10px;
}

.assign-table {
  margin-top: 16px;
}
</style>
