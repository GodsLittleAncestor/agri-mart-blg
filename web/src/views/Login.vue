<template>
  <div class="auth">
    <div class="panel">
      <div class="brand">
        <span class="dot"></span>融销通
        <div class="muted">农产品融销一体平台</div>
      </div>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="form.userName" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large"
                    show-password @keyup.enter="submit" />
        </el-form-item>
        <el-button type="success" size="large" style="width: 100%" :loading="loading" @click="submit">
          登录
        </el-button>
      </el-form>
      <div class="foot">
        <span class="muted">还没有账号？</span>
        <el-button text type="success" @click="$router.push('/register')">立即注册</el-button>
      </div>
      <el-alert type="info" :closable="false" style="margin-top: 18px"
                title="演示账号：admin / laoli / wangya / zhangsan，密码均为 123456" />
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { post } from '../api'

const router = useRouter()
const route = useRoute()
const store = useStore()
const loading = ref(false)
const form = reactive({ userName: 'laoli', password: '123456' })

async function submit() {
  if (!form.userName || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const res = await post('/api/auth/login', form)
    store.commit('setToken', res.data.token)
    store.commit('setUser', res.data)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(120deg, #1f3d2b, #2f9e44);
}

.panel {
  width: 400px;
  background: #fff;
  border-radius: 16px;
  padding: 36px 32px;
}

.brand {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.brand .muted {
  width: 100%;
  font-size: 13px;
  font-weight: 400;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--brand);
}

.foot {
  margin-top: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}
</style>
