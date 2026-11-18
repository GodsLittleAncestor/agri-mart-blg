<template>
  <div class="auth">
    <div class="auth-left">
      <img class="brand-logo" src="@/assets/img/logo-white.png" alt="融销通" />
      <h1 class="slogan">让本地好农货<br />走出山野，进到万家</h1>
      <p class="sub">按季上架 · 定金锁份额 · 全程溯源<br />农户与买家直连的助农销售平台</p>
    </div>
    <div class="auth-right">
      <div class="form-box">
        <h2>欢迎回来</h2>
        <p class="form-sub">登录融销通，继续你的助农之旅</p>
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
        <div class="demo">
          <span class="muted">演示账号</span>
          <el-tag v-for="d in demoAccounts" :key="d" class="demo-tag" effect="plain" @click="fill(d)">
            {{ d }}
          </el-tag>
          <span class="muted">密码 123456</span>
        </div>
        <div class="foot">
          <span class="muted">还没有账号？</span>
          <el-button text type="success" @click="$router.push('/register')">立即注册</el-button>
        </div>
      </div>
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
const form = reactive({ userName: '', password: '' })
const demoAccounts = ['admin', 'laoli', 'wangya', 'zhangsan']

function fill(name) {
  form.userName = name
  form.password = '123456'
}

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
    let target = '/home'
    if (res.data.role === 'admin') target = '/admin'
    else if (res.data.farmer) target = '/workbench'
    router.push(route.query.redirect || target)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth {
  min-height: 100vh;
  display: flex;
}

.auth-left {
  flex: 1;
  background: linear-gradient(160deg, #a01016, #c8161d);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 80px;
}

.brand-logo {
  height: 46px;
  width: auto;
  margin-bottom: 48px;
  align-self: flex-start;
}

.slogan {
  font-size: 40px;
  line-height: 1.3;
  font-weight: 800;
  margin: 0 0 20px;
}

.sub {
  font-size: 15px;
  line-height: 1.8;
  opacity: 0.85;
  margin: 0;
}

.auth-right {
  flex: 1;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-box {
  width: 360px;
}

.form-box h2 {
  font-size: 26px;
  margin: 0 0 8px;
}

.form-sub {
  color: var(--muted);
  font-size: 14px;
  margin: 0 0 28px;
}

.demo {
  margin-top: 20px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-tag {
  cursor: pointer;
}

.foot {
  margin-top: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}
</style>
