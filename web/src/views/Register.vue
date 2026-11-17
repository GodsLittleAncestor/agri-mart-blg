<template>
  <div class="auth">
    <div class="panel">
      <div class="brand">注册融销通</div>
      <el-form :model="form" label-position="top">
        <el-form-item label="账号">
          <el-input v-model="form.userName" placeholder="字母数字下划线，3-20 位" size="large" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickName" placeholder="展示用昵称" size="large" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="选填" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="6-20 位" size="large" show-password />
        </el-form-item>
        <el-button type="success" size="large" style="width: 100%" :loading="loading" @click="submit">
          注册
        </el-button>
      </el-form>
      <div class="tip muted">注册即为买家。想卖货？注册后在「我的」里提交农户认证。</div>
      <div class="foot">
        <el-button text type="success" @click="$router.push('/login')">已有账号，去登录</el-button>
      </div>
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
const form = reactive({ userName: '', nickName: '', phone: '', password: '', role: 'user' })

async function submit() {
  if (!form.userName || !form.nickName || !form.password) {
    ElMessage.warning('账号、昵称、密码必填')
    return
  }
  loading.value = true
  try {
    await post('/api/auth/register', form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
  width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 36px 32px;
}

.brand {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 24px;
}

.tip {
  margin-top: 16px;
  line-height: 1.6;
}

.foot {
  margin-top: 10px;
  text-align: center;
}
</style>
