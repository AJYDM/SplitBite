<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="brand">上传订单截图</div>
      <el-button @click="$router.push('/orders')">返回列表</el-button>
    </header>

    <main class="page">
      <section class="section upload-section">
        <el-upload
          drag
          :auto-upload="false"
          :limit="1"
          :on-change="onFileChange"
          :on-remove="onRemove"
          accept="image/*"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="el-upload__text">拖拽外卖订单截图到这里，或点击选择</div>
        </el-upload>

        <div class="actions">
          <el-button type="primary" :loading="loading" :disabled="!file" @click="submit">开始 OCR + AI 识别</el-button>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type UploadFile } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { uploadOrder, type OrderDetail } from '../api/orderApi'

const router = useRouter()
const file = ref<File | null>(null)
const loading = ref(false)

function onFileChange(uploadFile: UploadFile) {
  file.value = uploadFile.raw || null
}

function onRemove() {
  file.value = null
}

async function submit() {
  if (!file.value) return
  loading.value = true
  try {
    const order = await uploadOrder(file.value) as OrderDetail
    ElMessage.success('识别完成，请校对订单')
    router.push(`/orders/${order.id}/edit`)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.upload-section {
  display: grid;
  gap: 18px;
}

.upload-icon {
  font-size: 48px;
  color: #0f766e;
}
</style>
