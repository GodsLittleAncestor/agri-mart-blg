<template>
  <div class="portal">
    <header class="portal-header">
      <router-link to="/portal" class="logo">
        <img src="@/assets/img/logo.png" alt="融销通" />
      </router-link>
      <div class="header-actions">
        <template v-if="user">
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              <el-avatar :size="28" :src="user.avatar">{{ (user.nickName || 'U').slice(0, 1) }}</el-avatar>
              {{ user.nickName }}
            </span>
            <template #dropdown>
              <el-dropdown-item command="home">进入商城</el-dropdown-item>
              <el-dropdown-item v-if="user.farmer" command="workbench">农户工作台</el-dropdown-item>
              <el-dropdown-item v-if="user.role === 'admin'" command="admin">管理后台</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text @click="$router.push('/login')">登录</el-button>
          <el-button type="success" plain @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </header>

    <main class="portal-main">
      <h1 class="hero-title">让本地好农货<br />走出山野，进到万家</h1>
      <p class="hero-sub">按季上架 · 定金锁份额 · 全程溯源，农户与买家直连的助农销售平台</p>

      <div class="entries">
        <div class="entry entry-farmer" @click="goFarmer">
          <div class="entry-icon"><Sprout :size="28" /></div>
          <h2>我是农户</h2>
          <p>发布商品 · 设档期 · 录溯源 · 申请贷款</p>
          <span class="entry-btn">进入工作台 <ArrowRight :size="14" /></span>
        </div>
        <div class="entry entry-buyer" @click="goBuyer">
          <div class="entry-icon"><ShoppingBag :size="28" /></div>
          <h2>我是买家</h2>
          <p>逛时令 · 付定金锁份额 · 补尾款 · 查溯源</p>
          <span class="entry-btn">去逛商城 <ArrowRight :size="14" /></span>
        </div>
      </div>

      <div class="sub-entries">
        <router-link to="/qa" class="sub-entry">专家答疑</router-link>
        <span class="sub-divider">·</span>
        <a href="http://localhost:5174" class="sub-entry">银行端入口</a>
        <template v-if="isAdmin">
          <span class="sub-divider">·</span>
          <router-link to="/admin" class="sub-entry">管理后台</router-link>
        </template>
      </div>

      <div class="features">
        <div class="feature"><Leaf :size="18" />按季上架，跟着节气吃</div>
        <div class="feature"><ShieldCheck :size="18" />全程溯源，产地直连</div>
        <div class="feature"><HandCoins :size="18" />助农金融，贷款支持</div>
      </div>
    </main>

    <footer class="portal-footer">
      <div>融销通 · 农产品融销一体平台</div>
      <div class="muted">宜宾学院计算机学院 2024 级秋季实训项目 · 仅用于教学演示</div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Sprout, ShoppingBag, ArrowRight, Leaf, ShieldCheck, HandCoins } from 'lucide-vue-next'

const store = useStore()
const router = useRouter()
const user = computed(() => store.state.user)
const isAdmin = computed(() => store.state.user?.role === 'admin')

function goBuyer() {
  router.push('/home')
}

function goFarmer() {
  const u = store.state.user
  if (!u) {
    router.push({ path: '/login', query: { redirect: '/workbench' } })
    return
  }
  if (u.farmer) {
    router.push('/workbench')
  } else {
    ElMessage.info('想卖货？请先在「我的」里提交农户认证')
    router.push('/mine')
  }
}

function handleCommand(cmd) {
  if (cmd === 'logout') {
    store.dispatch('logout')
    ElMessage.success('已退出登录')
    return
  }
  const map = { home: '/home', workbench: '/workbench', admin: '/admin' }
  router.push(map[cmd] || '/home')
}
</script>

<style scoped>
.portal {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.portal-header {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 48px;
}

.logo img {
  height: 38px;
  width: auto;
  display: block;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}

.portal-main {
  flex: 1;
  width: 960px;
  margin: 0 auto;
  padding: 80px 0 64px;
  text-align: center;
}

.hero-title {
  font-size: 44px;
  line-height: 1.3;
  font-weight: 800;
  color: #c8161d;
  margin: 0 0 20px;
}

.hero-sub {
  font-size: 16px;
  color: #606266;
  margin: 0 0 56px;
}

.entries {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  text-align: left;
}

.entry {
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 14px;
  padding: 36px 32px;
  cursor: pointer;
  transition: all 0.2s;
}

.entry:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 32px rgba(0, 64, 32, 0.12);
  border-color: #c8161d;
}

.entry-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.entry-farmer .entry-icon {
  background: #fde8e9;
  color: #c8161d;
}

.entry-buyer .entry-icon {
  background: #fff4de;
  color: #d48b12;
}

.entry h2 {
  font-size: 24px;
  margin: 0 0 8px;
  color: #303133;
}

.entry p {
  font-size: 14px;
  color: #606266;
  margin: 0 0 20px;
  line-height: 1.6;
}

.entry-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #c8161d;
  font-weight: 600;
  font-size: 15px;
}

.sub-entries {
  margin-top: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #606266;
  font-size: 14px;
}

.sub-entry {
  color: #606266;
}

.sub-entry:hover {
  color: #c8161d;
}

.sub-divider {
  color: #dcdfe6;
}

.features {
  margin-top: 56px;
  display: flex;
  justify-content: center;
  gap: 40px;
  flex-wrap: wrap;
}

.feature {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.feature svg {
  color: #f5a623;
}

.portal-footer {
  border-top: 1px solid #dcdfe6;
  padding: 24px 0;
  text-align: center;
  font-size: 13px;
  color: #303133;
  background: #fff;
}

.portal-footer .muted {
  margin-top: 4px;
}
</style>
