<template>
  <div class="auth">
    <div class="panel">
      <div class="brand">
        融销通 · 银行端
        <div class="sub">助农贷款审批工作台</div>
      </div>
      <el-form label-position="top" @submit.prevent>
        <el-form-item label="银行账号">
          <el-input v-model="form.userName" size="large" placeholder="bank_yb / bank_ny" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" size="large" show-password
                    @keyup.enter="submit" />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          登录
        </el-button>
      </el-form>
      <el-alert type="info" :closable="false" style="margin-top: 18px"
                title="演示账号：bank_yb（农商行）、bank_ny（农行），密码 123456" />
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { post } from '../api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ userName: 'bank_yb', password: '123456' })

async function submit() {
  if (!form.userName || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const res = await post('/api/bank/auth/login', form)
    localStorage.setItem('bank_token', res.data.token)
    localStorage.setItem('bank_user', JSON.stringify(res.data))
    ElMessage.success('登录成功')
    router.push('/applications')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(120deg, #0b2e4f, #1864ab);
}

.panel {
  width: 400px;
  background: #fff;
  border-radius: 16px;
  padding: 36px 32px;
}

.brand {
  font-size: 22px;
  font-weight: 800;
  margin-bottom: 22px;
}

.sub {
  font-size: 13px;
  font-weight: 400;
  color: var(--muted);
  margin-top: 6px;
}
</style>
