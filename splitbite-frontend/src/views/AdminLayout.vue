<template>
  <div class="app-shell admin-shell">
    <header class="topbar">
      <div class="brand">SplitBite 管理后台</div>
      <div class="actions">
        <el-button :icon="House" @click="$router.push('/orders')">用户端</el-button>
        <el-button :icon="SwitchButton" @click="logout">退出</el-button>
      </div>
    </header>
    <div class="admin-body">
      <aside class="admin-side">
        <el-menu :default-active="$route.path" router>
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataBoard /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon><Tickets /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/ocr-tasks">
            <el-icon><DocumentChecked /></el-icon>
            <span>OCR 任务</span>
          </el-menu-item>
        </el-menu>
      </aside>
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { DataBoard, DocumentChecked, House, SwitchButton, Tickets, User } from '@element-plus/icons-vue'

const router = useRouter()

function logout() {
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.admin-body {
  display: grid;
  grid-template-columns: 220px 1fr;
  min-height: calc(100vh - 60px);
}

.admin-side {
  background: #fff;
  border-right: 1px solid #e7eaf0;
  padding-top: 12px;
}

.admin-main {
  padding: 24px;
}

@media (max-width: 760px) {
  .admin-body {
    grid-template-columns: 1fr;
  }

  .admin-side {
    border-right: 0;
    border-bottom: 1px solid #e7eaf0;
  }
}
</style>
