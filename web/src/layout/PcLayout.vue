<template>
  <div class="shell">
    <header class="header">
      <div class="page header-inner">
        <router-link to="/home" class="logo">
          <span class="dot"></span>融销通
        </router-link>
        <nav class="nav">
          <router-link to="/home" class="nav-item" :class="{ active: $route.path === '/home' }">时令</router-link>
          <router-link to="/shop" class="nav-item" :class="{ active: $route.path.startsWith('/shop') || $route.path.startsWith('/product') }">商城</router-link>
          <router-link to="/feed" class="nav-item" :class="{ active: $route.path.startsWith('/feed') }">内容</router-link>
          <router-link to="/market" class="nav-item" :class="{ active: $route.path.startsWith('/market') }">行情</router-link>
          <router-link to="/knowledge" class="nav-item" :class="{ active: $route.path.startsWith('/knowledge') }">百科</router-link>
          <router-link to="/finance" class="nav-item" :class="{ active: $route.path === '/finance' }">助农金融</router-link>
        </nav>
        <div class="actions">
          <el-button text @click="$router.push('/cart')" style="margin-right: 4px">购物车</el-button>
          <template v-if="user">
            <el-dropdown @command="handleCommand">
              <span class="user">
                <el-avatar :size="28" :src="user.avatar">{{ (user.nickName || 'U').slice(0, 1) }}</el-avatar>
                {{ user.nickName }}
                <el-tag v-if="user.farmerLevel" size="small" type="success" effect="plain">{{ user.farmerLevel }}级</el-tag>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="mine">我的</el-dropdown-item>
                  <el-dropdown-item command="workbench" v-if="user.farmer">农户工作台</el-dropdown-item>
                  <el-dropdown-item command="admin" v-if="user.role === 'admin'">管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button text @click="$router.push('/login')">登录</el-button>
            <el-button type="success" plain @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view @login-changed="syncUser" />
    </main>

    <footer class="footer">
      <div class="page">
        <div>融销通 · 农产品融销一体平台</div>
        <div class="muted">宜宾学院计算机学院 2024 级秋季实训项目 · 仅用于教学演示</div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const store = useStore()
const router = useRouter()
const user = computed(() => store.state.user)

function syncUser(user) {
  store.commit('setUser', user)
}

function handleCommand(cmd) {
  if (cmd === 'logout') {
    store.dispatch('logout')
    ElMessage.success('已退出登录')
    router.push('/home')
    return
  }
  if (cmd === 'admin') {
    router.push('/admin/dashboard')
    return
  }
  router.push('/' + cmd)
}
</script>

<style scoped>
.shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  border-bottom: 1px solid var(--line);
  position: sticky;
  top: 0;
  z-index: 20;
}

.header-inner {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 40px;
}

.logo {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--brand);
}

.nav {
  display: flex;
  gap: 6px;
  flex: 1;
}

.nav-item {
  padding: 8px 14px;
  border-radius: 8px;
  color: #374151;
  font-size: 15px;
}

.nav-item:hover {
  background: #f3f4f6;
}

.nav-item.active {
  color: var(--brand);
  background: var(--brand-light);
  font-weight: 600;
}

.actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}

.main {
  flex: 1;
  padding: 24px 0 48px;
}

.footer {
  border-top: 1px solid var(--line);
  padding: 20px 0;
  background: #fff;
  font-size: 13px;
  color: var(--muted);
  display: flex;
  justify-content: space-between;
}
</style>
