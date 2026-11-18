<template>
  <div class="auth">
    <div class="auth-left">
      <img class="brand-logo" src="@/assets/img/logo-white.png" alt="融销通" />
      <h1 class="slogan">让本地好农货<br />走出山野，进到万家</h1>
      <p class="sub">按季上架 · 定金锁份额 · 全程溯源<br />农户与买家直连的助农销售平台</p>
    </div>
    <div class="auth-right">
      <div class="form-box">
        <h2>创建账号</h2>
        <p class="form-sub">注册成为买家，也可以之后申请成为农户</p>
        <el-form :model="form" label-position="top" @submit.prevent>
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

.tip {
  margin-top: 16px;
  line-height: 1.6;
}

.foot {
  margin-top: 10px;
  text-align: center;
}
</style>
