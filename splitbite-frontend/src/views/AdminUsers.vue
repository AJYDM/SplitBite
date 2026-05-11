<template>
  <section class="section">
    <div class="page-head">
      <div>
        <h2>用户管理</h2>
        <p class="muted">查看账号、调整角色、启用或禁用用户</p>
      </div>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <div class="filters">
      <el-input v-model="filters.keyword" placeholder="搜索用户名或昵称" clearable />
      <el-select v-model="filters.role" placeholder="角色" clearable>
        <el-option label="管理员" value="ADMIN" />
        <el-option label="普通用户" value="USER" />
      </el-select>
      <el-select v-model="filters.enabled" placeholder="状态" clearable>
        <el-option label="启用" :value="true" />
        <el-option label="禁用" :value="false" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="users" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column label="角色" width="160">
        <template #default="{ row }">
          <el-select v-model="row.role" @change="(role: string) => changeRole(row.id, role)">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-switch v-model="row.enabled" @change="(enabled: boolean) => changeEnabled(row.id, enabled)" />
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
    </el-table>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { listAdminUsers, updateAdminUserEnabled, updateAdminUserRole, type AdminUser } from '../api/adminApi'

const loading = ref(false)
const users = ref<AdminUser[]>([])
const filters = reactive<{ keyword: string; role: string; enabled: boolean | '' }>({
  keyword: '',
  role: '',
  enabled: ''
})

onMounted(load)

async function load() {
  loading.value = true
  try {
    users.value = await listAdminUsers(filters)
  } finally {
    loading.value = false
  }
}

async function changeRole(id: number, role: string) {
  await updateAdminUserRole(id, role)
  ElMessage.success('角色已更新')
}

async function changeEnabled(id: number, enabled: boolean) {
  await updateAdminUserEnabled(id, enabled)
  ElMessage.success('状态已更新')
}
</script>

<style scoped>
h2,
p {
  margin: 0;
}

.filters {
  display: grid;
  grid-template-columns: minmax(180px, 1fr) 140px 140px auto;
  gap: 10px;
  margin-bottom: 16px;
}

@media (max-width: 760px) {
  .filters {
    grid-template-columns: 1fr;
  }
}
</style>
