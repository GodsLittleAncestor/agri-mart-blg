<template>
  <div class="shell">
    <!-- 左侧竖导航栏 -->
    <aside class="sidenav">
      <!-- 顶部头像位 -->
      <div class="side-top" @click="$router.push('/home')">
        <img class="side-avatar" src="@/assets/img/logo.png" alt="融销通" />
        <div class="side-brand">融销通</div>
      </div>

      <!-- 竖排导航 -->
      <nav class="side-nav">
        <router-link to="/home" class="side-item" :class="{ active: $route.path === '/home' }">
          <House :size="17" /><span>助农首页</span>
        </router-link>
        <router-link to="/calendar" class="side-item" :class="{ active: $route.path.startsWith('/calendar') }">
          <CalendarRange :size="17" /><span>时令商城</span>
        </router-link>
        <router-link to="/shop" class="side-item" :class="{ active: $route.path.startsWith('/shop') || $route.path.startsWith('/product') }">
          <Store :size="17" /><span>产品商城</span>
        </router-link>
        <router-link to="/feed" class="side-item" :class="{ active: $route.path.startsWith('/feed') }">
          <Newspaper :size="17" /><span>推广内容</span>
        </router-link>
        <router-link to="/market" class="side-item" :class="{ active: $route.path.startsWith('/market') }">
          <TrendingUp :size="17" /><span>行情中心</span>
        </router-link>
        <router-link to="/finance" class="side-item" :class="{ active: $route.path === '/finance' }">
          <Landmark :size="17" /><span>助农金融</span>
        </router-link>
        <router-link to="/trace" class="side-item" :class="{ active: $route.path.startsWith('/trace') }">
          <ShieldCheck :size="17" /><span>溯源认证</span>
        </router-link>
        <router-link to="/nutrition" class="side-item" :class="{ active: $route.path.startsWith('/nutrition') }">
          <Bot :size="17" /><span>小融与专家</span>
        </router-link>
        <router-link to="/cart" class="side-item" :class="{ active: $route.path.startsWith('/cart') || $route.path.startsWith('/checkout') }">
          <el-badge :value="cartCount" :hidden="!cartCount" :max="99">
            <ShoppingCart :size="17" />
          </el-badge>
          <span>购物车</span>
        </router-link>
        <router-link v-if="user" to="/mine" class="side-item" :class="{ active: $route.path.startsWith('/mine') }">
          <UserRound :size="17" /><span>个人中心</span>
        </router-link>
        <router-link to="/about" class="side-item" :class="{ active: $route.path === '/about' }">
          <Info :size="17" /><span>关于平台</span>
        </router-link>
      </nav>

      <!-- 底部登录状态区 -->
      <div class="side-user">
        <template v-if="user">
          <div class="su-hello">你好，{{ user.nickName }}</div>
          <a class="su-link" @click="doLogout">退出登录</a>
        </template>
        <template v-else>
          <a class="su-link su-red" @click="$router.push('/login')">请登录</a>
          <a class="su-link" @click="$router.push('/register')">免费注册</a>
        </template>
      </div>
    </aside>

    <!-- 右侧区域 -->
    <div class="right-area">

      <!-- 主头部：居中大搜索（仅首页与商城页显示） -->
      <header class="header" v-if="showSearch">
        <div class="hd-inner">
          <div class="hd-search-wrap">
            <div class="hd-search">
              <input v-model="keyword" type="text" placeholder="搜索农产品、产地、店铺..." @keyup.enter="doSearch()" />
              <button class="hd-search-btn" @click="doSearch()"><Search :size="18" /><span>搜索</span></button>
            </div>
          </div>
        </div>
      </header>

      <!-- 内容区：铺满 -->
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
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { House, CalendarRange, Store, Newspaper, TrendingUp, Landmark, ShoppingCart, Search, ShieldCheck, Award, Leaf, Bot, UserRound, Info } from 'lucide-vue-next'

const store = useStore()
const router = useRouter()
const route = useRoute()
const user = computed(() => store.state.user)
const keyword = ref('')
const cartCount = computed(() => store.state.cartCount)

/* 搜索框仅在首页与商城页显示 */
const showSearch = computed(() => route.path === '/home' || route.path === '/shop')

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

function doSearch(word) {
  const k = String(word ?? keyword.value ?? '').trim()
  keyword.value = k
  router.push({ path: '/shop', query: k ? { keyword: k } : {} })
}

function doLogout() {
  store.dispatch('logout')
  ElMessage.success('已退出登录')
  router.push('/home')
}

</script>

<style scoped>
.shell {
  min-height: 100vh;
  display: flex;
  align-items: stretch;
  background: var(--bg);
}

/* ===== 左侧竖导航 ===== */
.sidenav {
  width: 210px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0 14px;
  position: sticky;
  top: 0;
  height: 100vh;
  overflow-y: auto;
}
.side-top {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  margin-bottom: 14px;
}
.side-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid var(--brand-light);
}
.side-brand {
  margin-top: 8px;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 4px;
  color: var(--brand);
  font-family: 'STZhongsong', '华文中宋', 'SimSun', serif;
}
.side-nav {
  width: 100%;
  display: flex;
  flex-direction: column;
}
.side-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 22px;
  font-size: 18px;
  color: #555;
  border-left: 3px solid transparent;
  transition: all 0.15s;
  white-space: nowrap;
}
.side-item:hover {
  color: var(--brand);
  background: #fdf3f3;
}
.side-item.active {
  color: var(--brand);
  background: #fdecec;
  border-left-color: var(--brand);
  font-weight: 700;
}
/* 底部登录状态区 */
.side-user {
  margin-top: auto;
  width: 180px;
  border-top: 2px solid var(--brand);
  padding: 12px 0 2px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.su-hello {
  font-size: 12px;
  color: #fff;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.su-link {
  font-size: 12px;
  color: #d6d8dc;
  cursor: pointer;
  white-space: nowrap;
}
.su-link:hover { color: #fff; }
.su-red { color: #ff9d9d; }
.su-red:hover { color: #ffcaca; }

/* ===== 右侧区域 ===== */
.right-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

/* ===== 主头部 ===== */
.header {
  background: #fff;
  border-bottom: 1px solid var(--line);
}
.hd-inner {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}
.hd-logo {
  cursor: pointer;
  flex-shrink: 0;
}
.hd-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}
.hd-brand img {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 2px solid var(--brand-light);
}
.hd-name {
  font-size: 28px;
  font-weight: 800;
  color: var(--brand);
  font-family: 'STZhongsong', '华文中宋', 'SimSun', serif;
  letter-spacing: 3px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.hd-tag {
  font-size: 12px;
  font-family: sans-serif;
  letter-spacing: 0;
  background: var(--brand);
  color: #fff;
  padding: 2px 6px;
  font-weight: 700;
}
.hd-slogan {
  margin-top: 6px;
  font-size: 12px;
  color: var(--muted);
  letter-spacing: 2px;
}
.hd-search-wrap {
  flex: 1;
  max-width: 720px;
}
.hd-search {
  display: flex;
  height: 40px;
  border: 2px solid var(--brand);
  background: #fff;
}
.hd-search input {
  flex: 1;
  border: none;
  outline: none;
  padding: 0 16px;
  font-size: 14px;
  min-width: 0;
}
.hd-search-btn {
  width: 96px;
  background: var(--brand);
  border: none;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}
.hd-search-btn:hover {
  background: #d9282f;
}
.hd-hot {
  display: flex;
  gap: 14px;
  margin-top: 6px;
  font-size: 12px;
  color: var(--muted);
  overflow: hidden;
  white-space: nowrap;
}
.hd-hot a {
  cursor: pointer;
}
.hd-hot a:hover {
  color: var(--brand);
}
.hd-cart {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  border: 1px solid var(--line);
  padding: 10px 18px;
  font-size: 14px;
  color: var(--brand);
  cursor: pointer;
  background: #fffdf8;
}
.hd-cart:hover {
  border-color: var(--brand);
}

/* 内容区铺满 */
.main {
  flex: 1;
  padding: 16px 0 40px;
  width: 100%;
}

/* 页脚 */
.footer {
  border-top: 3px solid var(--brand);
  padding: 36px 0 20px;
  background: #fff;
  font-size: 13px;
  color: var(--muted);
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
