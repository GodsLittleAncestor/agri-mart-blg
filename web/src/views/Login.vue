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
        <p class="form-sub">{{ current.sub }}</p>

        <!-- 角色页签：买家 / 卖家 / 专家 / 银行 -->
        <div class="role-tabs">
          <button v-for="r in roles" :key="r.key" type="button" class="role-tab"
                  :class="{ active: role === r.key }" @click="switchRole(r.key)">
            <component :is="r.icon" :size="15" />
            {{ r.label }}
          </button>
        </div>

        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item :label="isBank ? '银行账号' : '账号'">
            <el-input v-model="form.userName" :placeholder="isBank ? 'bank_yb / bank_ny' : '请输入账号'" size="large" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large"
                      show-password @keyup.enter="submit" />
          </el-form-item>
          <el-button :type="isBank ? 'primary' : 'success'" size="large" style="width: 100%" :loading="loading"
                     @click="submit">
            登录
          </el-button>
        </el-form>

        <el-alert v-if="isBank" type="info" :closable="false" style="margin-top: 18px"
                  title="银行账号由平台分配，不开放自助注册；资金由银行发放，平台不放贷、不吸存。" />
        <div v-else class="demo">
          <span class="muted">演示账号</span>
          <el-tag v-for="d in current.demo" :key="d" class="demo-tag" effect="plain" @click="fill(d)">
            {{ d }}
          </el-tag>
          <span class="muted">密码 123456</span>
        </div>
        <div v-if="!isBank" class="foot">
          <span class="muted">还没有账号？</span>
          <el-button text type="success" @click="$router.push('/register')">立即注册</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { post } from '../api'
import { post as bankPost } from '../api/bank'
import { User, Sprout, GraduationCap, Landmark } from 'lucide-vue-next'

const router = useRouter()
const route = useRoute()
const store = useStore()
const loading = ref(false)
const form = reactive({ userName: '', password: '' })

const roles = [
  { key: 'buyer', label: '买家', icon: User, sub: '登录融销通，逛时令好货，放心下单', demo: ['wangya', 'zhangsan'] },
  { key: 'farmer', label: '卖家', icon: Sprout, sub: '登录农户工作台，上架、设档期、录溯源', demo: ['laoli'] },
  { key: 'expert', label: '专家', icon: GraduationCap, sub: '登录后答复农技提问，服务农户', demo: ['zhangsan'] },
  { key: 'bank', label: '银行', icon: Landmark, sub: '登录银行端，受理贷款申请并审批', demo: ['bank_yb', 'bank_ny'] }
]

const role = ref(route.query.role === 'bank' ? 'bank' : 'buyer')
const current = computed(() => roles.find((r) => r.key === role.value))
const isBank = computed(() => role.value === 'bank')

function switchRole(key) {
  role.value = key
  form.userName = ''
  form.password = ''
}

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
    if (isBank.value) {
      const res = await bankPost('/api/bank/auth/login', form)
      localStorage.setItem('bank_token', res.data.token)
      localStorage.setItem('bank_user', JSON.stringify(res.data))
      ElMessage.success('登录成功')
      router.push('/bank')
      return
    }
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
  width: 380px;
}

.form-box h2 {
  font-size: 26px;
  margin: 0 0 8px;
}

.form-sub {
  color: var(--muted);
  font-size: 14px;
  margin: 0 0 20px;
  min-height: 20px;
}

/* 角色页签 */
.role-tabs {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin-bottom: 22px;
}

.role-tab {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding: 10px 0;
  border-radius: 8px;
  border: 1px solid var(--line);
  background: var(--bg);
  font-size: 14px;
  color: var(--muted);
  cursor: pointer;
  transition: all 0.2s;
}

.role-tab:hover {
  border-color: var(--brand);
  color: var(--brand);
}

.role-tab.active {
  border-color: var(--brand);
  background: var(--brand-light);
  color: var(--brand);
  font-weight: 700;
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
