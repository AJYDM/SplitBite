<template>
  <main class="login-page">
    <section class="login-panel">
      <div>
        <h1>SplitBite</h1>
        <p>外卖拼单智能分账系统</p>
      </div>
      <el-tabs v-model="mode" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-position="top">
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" type="password" show-password />
            </el-form-item>
            <el-button type="primary" :loading="loading" class="full" @click="submitLogin">登录</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" label-position="top">
            <el-form-item label="用户名">
              <el-input v-model="registerForm.username" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="registerForm.nickname" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" type="password" show-password />
            </el-form-item>
            <el-button type="primary" :loading="loading" class="full" @click="submitRegister">注册并登录</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/orderApi'

const router = useRouter()
const mode = ref('login')
const loading = ref(false)
const loginForm = reactive({ username: 'demo', password: '123456' })
const registerForm = reactive({ username: '', password: '', nickname: '' })

async function submitLogin() {
  loading.value = true
  try {
    const data = await login(loginForm)
    localStorage.setItem('token', data.token)
    localStorage.setItem('nickname', data.nickname)
    localStorage.setItem('role', data.role)
    ElMessage.success('登录成功')
    router.push(data.role === 'ADMIN' ? '/admin/dashboard' : '/orders')
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  loading.value = true
  try {
    const data = await register(registerForm)
    localStorage.setItem('token', data.token)
    localStorage.setItem('nickname', data.nickname)
    localStorage.setItem('role', data.role)
    ElMessage.success('注册成功')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    linear-gradient(rgba(255, 255, 255, 0.86), rgba(245, 247, 251, 0.94)),
    url("https://images.unsplash.com/photo-1543353071-873f17a7a088?auto=format&fit=crop&w=1600&q=80") center / cover;
}

.login-panel {
  width: min(420px, 100%);
  padding: 28px;
  background: #fff;
  border: 1px solid #e7eaf0;
  border-radius: 8px;
  box-shadow: 0 20px 60px rgba(31, 42, 55, 0.12);
}

h1 {
  margin: 0;
  font-size: 34px;
}

p {
  margin: 8px 0 24px;
  color: #687385;
}

.full {
  width: 100%;
}
</style>
