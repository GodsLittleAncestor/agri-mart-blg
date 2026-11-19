<template>
  <div class="shell">
    <!-- 扶贫顶部通栏 -->
    <div class="poverty-topbar">
      <div class="page poverty-topbar-inner">
        <span class="poverty-badge">★ 消费扶贫</span>
        <span class="poverty-welcome">欢迎来到融销通·贫困地区农副产品网络销售平台</span>
        <div class="poverty-topbar-right">
          <a href="#">扶贫政策</a>
          <span class="divider">|</span>
          <a href="#">帮扶中心</a>
          <span class="divider">|</span>
          <a href="#">溯源查询</a>
        </div>
      </div>
    </div>

    <header class="header">
      <div class="page header-inner">
        <router-link to="/home" class="logo">
          <img class="logo-img" src="@/assets/img/logo.png" alt="融销通" />
          <div class="logo-text">
            <div class="logo-title">融销通</div>
            <div class="logo-subtitle">贫困地区农副产品网络销售平台</div>
          </div>
        </router-link>

        <div class="search-box">
          <input v-model="keyword" type="text" placeholder="搜索农产品、产地、店铺..."
                 @keyup.enter="doSearch" />
          <button class="search-btn" @click="doSearch"><Search :size="18" /></button>
        </div>

        <div class="actions">
          <el-button text @click="$router.push('/cart')" class="cart-btn">
            <el-badge :value="cartCount" :hidden="!cartCount" :max="99">
              <ShoppingCart :size="16" />
            </el-badge>
            <span style="margin-left: 6px">购物车</span>
          </el-button>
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
            <el-button type="primary" plain @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>

      <!-- 主导航 -->
      <div class="main-nav">
        <div class="page main-nav-inner">
          <div class="category-entry">
            <Menu :size="16" />
            <span>全部商品分类</span>
            <ChevronDown :size="14" />
          </div>
          <nav class="nav">
            <router-link to="/home" class="nav-item" :class="{ active: $route.path === '/home' }"><CalendarDays :size="16" />时令预售</router-link>
            <router-link to="/calendar" class="nav-item" :class="{ active: $route.path.startsWith('/calendar') }"><CalendarRange :size="16" />时令日历</router-link>
            <router-link to="/shop" class="nav-item" :class="{ active: $route.path.startsWith('/shop') || $route.path.startsWith('/product') }"><Store :size="16" />扶贫商城</router-link>
            <router-link to="/feed" class="nav-item" :class="{ active: $route.path.startsWith('/feed') }"><Newspaper :size="16" />助农内容</router-link>
            <router-link to="/market" class="nav-item" :class="{ active: $route.path.startsWith('/market') }"><TrendingUp :size="16" />行情中心</router-link>
            <router-link to="/knowledge" class="nav-item" :class="{ active: $route.path.startsWith('/knowledge') }"><BookOpen :size="16" />农技百科</router-link>
            <router-link to="/finance" class="nav-item" :class="{ active: $route.path === '/finance' }"><Landmark :size="16" />扶贫金融</router-link>
            <router-link to="/trace" class="nav-item" :class="{ active: $route.path.startsWith('/trace') }"><ShieldCheck :size="16" />溯源认证</router-link>
          </nav>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view @login-changed="syncUser" />
    </main>

    <footer class="footer">
      <div class="page footer-inner">
        <div class="footer-cols">
          <div class="footer-col">
            <div class="footer-title">融销通</div>
            <div class="footer-slogan">农产品融销一体平台</div>
            <div class="footer-desc">致力于打造农产品产销对接一站式服务平台，助力乡村振兴，推动消费扶贫，让优质农产品直达千家万户。</div>
          </div>
          <div class="footer-col">
            <div class="footer-hd">购物指南</div>
            <a href="#" class="footer-link">购物流程</a>
            <a href="#" class="footer-link">会员介绍</a>
            <a href="#" class="footer-link">常见问题</a>
            <a href="#" class="footer-link">消费扶贫</a>
          </div>
          <div class="footer-col">
            <div class="footer-hd">配送方式</div>
            <a href="#" class="footer-link">配送范围</a>
            <a href="#" class="footer-link">配送时效</a>
            <a href="#" class="footer-link">验货签收</a>
            <a href="#" class="footer-link">运费说明</a>
          </div>
          <div class="footer-col">
            <div class="footer-hd">售后服务</div>
            <a href="#" class="footer-link">退换货政策</a>
            <a href="#" class="footer-link">价格保护</a>
            <a href="#" class="footer-link">退款说明</a>
            <a href="#" class="footer-link">联系客服</a>
          </div>
          <div class="footer-col">
            <div class="footer-hd">关于我们</div>
            <a href="#" class="footer-link">平台介绍</a>
            <a href="#" class="footer-link">加入我们</a>
            <a href="#" class="footer-link">商家入驻</a>
            <a href="#" class="footer-link">联系我们</a>
          </div>
        </div>
        <div class="footer-bottom">
          <div class="footer-icp">Copyright © 2024 融销通农产品融销一体平台 版权所有 · 宜宾学院计算机学院实训项目</div>
          <div class="footer-cert">
            <span><ShieldCheck :size="12" /> 国家扶贫认证</span>
            <span><Award :size="12" /> 832贫困县直供</span>
            <span><Leaf :size="12" /> 产地溯源保障</span>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CalendarDays, CalendarRange, Store, Newspaper, TrendingUp, BookOpen, Landmark, ShoppingCart, Search, Menu, ChevronDown, ShieldCheck, Award, Leaf } from 'lucide-vue-next'

const store = useStore()
const router = useRouter()
const route = useRoute()
const user = computed(() => store.state.user)
const keyword = ref('')
const cartCount = computed(() => store.state.cartCount)

onMounted(() => {
  if (store.state.token) store.dispatch('refreshCart')
})

/* 登录态变化时刷新购物车数量 */
watch(() => store.state.token, (v) => {
  if (v) store.dispatch('refreshCart')
  else store.commit('setCartCount', 0)
})

/* 每次进入购物车/结算页返回时同步数量 */
watch(() => route.path, (p) => {
  if (store.state.token && (p === '/cart' || p === '/checkout' || p.startsWith('/order'))) {
    store.dispatch('refreshCart')
  }
})

function syncUser(user) {
  store.commit('setUser', user)
}

function doSearch() {
  const k = (keyword.value || '').trim()
  router.push({ path: '/shop', query: k ? { keyword: k } : {} })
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

/* 扶贫顶部通栏 */
.poverty-topbar {
  background: linear-gradient(90deg, #c8161d 0%, #a01016 100%);
  color: rgba(255,255,255,0.9);
  font-size: 12px;
  height: 32px;
  display: flex;
  align-items: center;
}
.poverty-topbar-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.poverty-badge {
  background: #f5a623;
  color: #5d3b00;
  padding: 2px 10px;
  border-radius: 3px;
  font-weight: 700;
  font-size: 11px;
  margin-right: 10px;
  letter-spacing: 0.5px;
}
.poverty-welcome {
  flex: 1;
}
.poverty-topbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}
.poverty-topbar-right a {
  color: rgba(255,255,255,0.9);
  transition: color 0.2s;
}
.poverty-topbar-right a:hover {
  color: #fff;
}
.poverty-topbar-right .divider {
  color: rgba(255,255,255,0.3);
}

/* 头部 */
.header {
  background: #fff;
  border-bottom: 1px solid var(--line);
}
.header-inner {
  height: 88px;
  display: flex;
  align-items: center;
  gap: 32px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}
.logo-img {
  height: 44px;
  width: auto;
  display: block;
}
.logo-text {
  display: flex;
  flex-direction: column;
}
.logo-title {
  font-size: 20px;
  font-weight: 800;
  color: var(--brand);
  letter-spacing: 1px;
  line-height: 1.2;
}
.logo-subtitle {
  font-size: 11px;
  color: var(--muted);
  margin-top: 2px;
}

/* 搜索框 */
.search-box {
  flex: 1;
  max-width: 520px;
  height: 40px;
  display: flex;
  border: 2px solid var(--brand);
  border-radius: 24px;
  overflow: hidden;
  background: #fff;
}
.search-box input {
  flex: 1;
  border: none;
  outline: none;
  padding: 0 16px;
  font-size: 14px;
  background: transparent;
}
.search-btn {
  width: 56px;
  background: var(--brand);
  border: none;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}
.search-btn:hover {
  background: #d9282f;
}

.actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cart-btn {
  display: flex;
  align-items: center;
}
.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}

/* 主导航 */
.main-nav {
  background: var(--brand);
  height: 44px;
}
.main-nav-inner {
  display: flex;
  align-items: center;
  height: 100%;
}
.category-entry {
  width: 220px;
  height: 44px;
  background: #a01016;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
}
.nav {
  display: flex;
  gap: 2px;
  flex: 1;
  padding-left: 20px;
  height: 100%;
  align-items: center;
}
.nav-item {
  padding: 8px 20px;
  border-radius: 6px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
}
.nav-item:hover {
  background: rgba(255,255,255,0.15);
}
.nav-item.active {
  background: #f5a623;
  color: #fff;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(245,166,35,0.4);
}

.main {
  flex: 1;
  padding: 20px 0 40px;
}

/* 页脚 */
.footer {
  border-top: 3px solid var(--brand);
  padding: 36px 0 20px;
  background: #fff;
  font-size: 13px;
  color: var(--muted);
  margin-top: 40px;
}
.footer-inner {
  display: flex;
  flex-direction: column;
  gap: 28px;
}
.footer-cols {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr 1fr;
  gap: 32px;
}
.footer-col {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.footer-title {
  font-size: 20px;
  font-weight: 800;
  color: var(--brand);
}
.footer-slogan {
  font-size: 14px;
  color: var(--ink);
  font-weight: 600;
}
.footer-desc {
  font-size: 12px;
  line-height: 1.8;
  color: var(--muted);
}
.footer-hd {
  font-size: 15px;
  font-weight: 700;
  color: var(--ink);
  margin-bottom: 4px;
}
.footer-link {
  font-size: 13px;
  color: var(--muted);
  transition: color 0.2s;
}
.footer-link:hover {
  color: var(--brand);
}
.footer-bottom {
  border-top: 1px solid var(--line);
  padding-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}
.footer-icp {
  color: #9ca3af;
}
.footer-cert {
  display: flex;
  gap: 20px;
  color: var(--muted);
}
.footer-cert span {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
