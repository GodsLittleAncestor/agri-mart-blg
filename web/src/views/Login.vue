<template>
  <div class="login-page" :class="{ 'stage-roles': stage === 'roles' }">
    <!-- ============ 阶段一：登录首页（全屏轮播 Hero） ============ -->
    <div v-show="stage === 'home'" class="stage stage-home">
      <img v-for="(src, i) in carouselImgs" :key="i" class="slide" :class="{ active: i === cur }"
           :src="src" alt="助农扶贫掠影" />
      <div class="slide-mask"></div>

      <!-- 顶栏：品牌 + 快捷入口 -->
      <header class="nav">
        <div class="brand">
          <img class="brand-logo" src="@/assets/img/logo-white.png" alt="融销通" />
          <span class="brand-name">融销通</span>
        </div>
        <nav class="nav-links">
          <a>扶贫政策</a>
          <a>帮扶中心</a>
          <a>溯源查询</a>
        </nav>
      </header>

      <!-- 正中：标语 + 登录 + 数据 -->
      <div class="hero">
        <p class="hero-kicker">基于数字经济的农产品融销一体平台</p>
        <h1>让贫困山区的好农货<br />走出大山，进到万家</h1>
        <p class="hero-sub">按季上架 · 定金锁份额 · 产地全程溯源 · 农户与买家直连</p>
        <button class="login-btn" type="button" @click="toRoles">
          登 录
          <arrow-right :size="18" />
        </button>
        <div class="hero-stats">
          <div class="stat"><b>832</b><span>国家级贫困县覆盖</span></div>
          <div class="stat"><b>3 万+</b><span>入驻农户</span></div>
          <div class="stat"><b>100%</b><span>产地溯源</span></div>
        </div>
      </div>

      <!-- 底部声明栏 -->
      <footer class="home-foot">
        <span>本平台为高校助农销售实训演示项目，页面数据仅用于教学演示，不构成真实交易依据</span>
        <span class="foot-brand">融销通 · 基于数字经济的农产品融销一体平台</span>
      </footer>

      <!-- 轮播进度 -->
      <div class="dots">
        <span v-for="(src, i) in carouselImgs" :key="i" class="dot"
              :class="{ on: i === cur }" @click="cur = i"></span>
      </div>
    </div>

    <!-- ============ 阶段二：角色选择 ============ -->
    <div v-show="stage === 'roles'" class="stage stage-roles">
      <!-- 左：农户图贴左边缘 + 标语卡 + 品牌字标 -->
      <section class="left-pane">
        <img class="left-img" :src="farmerImg" alt="田间劳作的农户" />
        <div class="slogan-card">
          <h2><span>您每一次下单</span><span class="c2">都是田垄上的一份收成</span></h2>
        </div>
        <div class="left-brand">
          <img :src="logoImg" alt="融销通" />
          <span>融销通</span>
        </div>
        <button class="back-btn" type="button" @click="toHome">
          <arrow-left :size="15" /> 返回首页
        </button>
      </section>

      <!-- 右：欢迎语 + 角色页签 + 信息录入（NWORX 式左对齐表单） -->
      <section class="right-pane">
        <div class="role-panel">
          <div class="welcome-block">
            <h3 class="welcome">欢迎来到融销通</h3>
            <p class="welcome-sub">基于数字经济的农产品融销一体平台</p>
          </div>

          <!-- 角色页签：选中项底部红色下划线 -->
          <div class="role-tabs">
            <button v-for="r in roles" :key="r.key" class="role-tab" type="button"
                    :class="{ on: role === r.key }" @click="pickRole(r.key)">
              <component :is="r.icon" :size="15" />
              {{ r.label }}
            </button>
          </div>

          <el-form :model="form" class="login-form" @submit.prevent>
            <label class="field-label">{{ isBank ? '银行账号' : '账号' }}</label>
            <el-input v-model="form.userName" :placeholder="isBank ? 'bank_yb / bank_ny' : '请输入账号'"
                      size="large" @keyup.enter="submit" />
            <label class="field-label">密码</label>
            <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large"
                      show-password @keyup.enter="submit" />

            <div class="form-row">
              <el-checkbox v-model="remember">记住我</el-checkbox>
              <a class="link" @click="forgot">忘记密码？</a>
            </div>

            <el-button type="danger" size="large" class="submit-btn" :loading="loading" @click="submit">
              进入{{ current.label }}端
            </el-button>

            <div class="reg-line">
              首次使用？<a class="link" @click="$router.push('/register')">注册账号</a>
              <span class="sep">·</span>
              <a class="link" @click="$router.push('/home')">先不登录，游客逛逛</a>
            </div>

            <el-alert v-if="isBank" type="info" :closable="false" class="bank-tip"
                      title="银行账号由平台分配，不开放自助注册；资金由银行发放，平台不放贷、不吸存。" />
            <div v-else class="demo">
              <span class="demo-cap">演示账号</span>
              <el-tag v-for="d in current.demo" :key="d" class="demo-tag" effect="plain" @click="fill(d)">
                {{ d }}
              </el-tag>
              <span class="demo-cap">密码 123456</span>
            </div>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { post } from '../api'
import { post as bankPost } from '../api/bank'
import { User, Sprout, GraduationCap, Landmark, ArrowRight, ArrowLeft } from 'lucide-vue-next'
import farmerImg from '../assets/login/farmer-left.jpg'
import logoImg from '../assets/img/logo.png'

/* 轮播图集：构建期自动收集 assets/login/carousel 下全部图片 */
const carouselModules = import.meta.glob('../assets/login/carousel/*.jpg', { eager: true, import: 'default' })
const carouselImgs = Object.keys(carouselModules).sort().map((k) => carouselModules[k])

/* 轮播：一次播一张，交叉淡入淡出 */
const cur = ref(0)
let timer = null
onMounted(() => {
  timer = setInterval(() => {
    cur.value = (cur.value + 1) % carouselImgs.length
  }, 4000)
})
onUnmounted(() => clearInterval(timer))

const router = useRouter()
const route = useRoute()
const store = useStore()

const stage = ref('home') // 'home' | 'roles'
const role = ref('')
const loading = ref(false)
const remember = ref(false)
const form = reactive({ userName: '', password: '' })

function toRoles() {
  stage.value = 'roles'
  if (!role.value) role.value = 'buyer' // 默认选中买家页签，表单即现
}

function toHome() {
  stage.value = 'home'
}

function pickRole(key) {
  if (role.value !== key) {
    form.userName = ''
    form.password = ''
  }
  role.value = key
}

function forgot() {
  ElMessage.info('演示环境：请联系平台管理员重置密码')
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

const roles = [
  { key: 'buyer', label: '买家', icon: User, brief: '逛时令好货，放心下单', sub: '登录融销通，逛时令好货，放心下单', demo: ['wangya', 'zhangsan'] },
  { key: 'farmer', label: '农户', icon: Sprout, brief: '上架农货，管理档期', sub: '登录农户工作台，上架、设档期、录溯源', demo: ['laoli'] },
  { key: 'expert', label: '专家', icon: GraduationCap, brief: '农技问答，服务农户', sub: '登录后答复农技提问，服务农户', demo: ['zhangsan'] },
  { key: 'bank', label: '银行', icon: Landmark, brief: '受理审批支农贷款', sub: '登录银行端，受理贷款申请并审批', demo: ['bank_yb', 'bank_ny'] }
]

const current = computed(() => roles.find((r) => r.key === role.value) || roles[0])
const isBank = computed(() => role.value === 'bank')
</script>

<style scoped>
.login-page {
  position: relative;
  height: 100vh;
  min-width: 1080px;
  overflow: hidden;
  background: #1a1214;
}

/* ---------- 阶段切换：淡入淡出 ---------- */
.stage {
  position: absolute;
  inset: 0;
  transition: opacity 0.45s ease;
}

/* ============ 首页：全屏轮播 Hero ============ */
.stage-home {
  color: #fff;
}

.slide {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition: opacity 1.1s ease;
}

.slide.active {
  opacity: 1;
}

.slide-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(20, 8, 10, 0.62), rgba(20, 8, 10, 0.18) 34%, rgba(20, 8, 10, 0.34) 70%, rgba(20, 8, 10, 0.78));
}

.nav {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 84px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 56px;
  z-index: 5;
}

.brand {
  display: flex;
  align-items: center;
  gap: 14px;
}

.brand-logo {
  height: 46px;
  width: auto;
}

.brand-name {
  font-size: 22px;
  font-weight: 800;
  letter-spacing: 4px;
}

.nav-links {
  display: flex;
  gap: 34px;
}

.nav-links a {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  cursor: pointer;
  letter-spacing: 2px;
  transition: color 0.2s;
}

.nav-links a:hover {
  color: #fff;
}

/* 正中主体 */
.hero {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  z-index: 4;
  padding-bottom: 40px;
}

.hero-kicker {
  font-size: 15px;
  letter-spacing: 8px;
  text-indent: 8px;
  color: #f5c877;
  margin: 0 0 20px;
  position: relative;
  padding-bottom: 16px;
}

.hero-kicker::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 0;
  width: 56px;
  height: 2px;
  transform: translateX(-50%);
  background: #f5a623;
}

.hero h1 {
  font-family: 'STZhongsong', 'SimSun', 'Songti SC', serif;
  font-size: 54px;
  font-weight: 800;
  line-height: 1.5;
  letter-spacing: 6px;
  margin: 0 0 22px;
  text-shadow: 0 4px 24px rgba(0, 0, 0, 0.5);
}

.hero-sub {
  font-size: 15px;
  letter-spacing: 4px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 42px;
}

.login-btn {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 14px 58px;
  border: none;
  border-bottom: 3px solid #f5a623;
  background: #c8161d;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 7px;
  text-indent: 7px;
  cursor: pointer;
  box-shadow: 0 12px 32px rgba(200, 22, 29, 0.45);
  transition: transform 0.25s, background 0.25s, box-shadow 0.25s;
}

.login-btn:hover {
  background: #a01016;
  transform: translateY(-3px);
  box-shadow: 0 16px 38px rgba(200, 22, 29, 0.55);
}

.hero-stats {
  display: flex;
  margin-top: 46px;
}

.stat {
  padding: 0 40px;
  text-align: center;
  border-left: 1px solid rgba(255, 255, 255, 0.3);
}

.stat:last-child {
  border-right: 1px solid rgba(255, 255, 255, 0.3);
}

.stat b {
  display: block;
  font-size: 30px;
  font-weight: 800;
  color: #f5c877;
  letter-spacing: 1px;
}

.stat span {
  font-size: 12.5px;
  letter-spacing: 2px;
  opacity: 0.8;
}

/* 底部声明栏 */
.home-foot {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 56px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.65);
  background: rgba(16, 8, 9, 0.55);
  z-index: 5;
}

.foot-brand {
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 1px;
}

/* 轮播进度 */
.dots {
  position: absolute;
  right: 56px;
  bottom: 72px;
  display: flex;
  flex-direction: column;
  gap: 9px;
  z-index: 5;
}

.dot {
  width: 26px;
  height: 3px;
  background: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: background 0.3s;
}

.dot.on {
  background: #fff;
}

/* ============ 二级界面 ============ */
.stage-roles {
  display: flex;
}

.left-pane {
  width: 50%;
  position: relative;
  overflow: hidden;
}

/* 图片右缘渐变过渡到右侧登录区底色，消除割裂感 */
.left-pane::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 180px;
  background: linear-gradient(90deg, rgba(255, 250, 240, 0), #fffaf0);
  pointer-events: none;
}

.left-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: left center;
}

.slogan-card {
  position: absolute;
  top: 50%;
  right: 230px; /* 避开右缘 180px 渐变带，文字不被遮挡 */
  transform: translateY(-50%); /* 垂直居中，不贴顶 */
  writing-mode: vertical-rl; /* 竖排，两列从右往左 */
  color: #fff;
  text-shadow: 0 3px 14px rgba(0, 0, 0, 0.5);
}

.slogan-card h2 {
  font-family: 'STXingkai', 'STKaiti', 'KaiTi', '楷体', 'SimKai', cursive;
  font-size: min(68px, 7.8vh); /* 随窗口高度缩放，保证下沉后的长列也放得下 */
  font-weight: 700;
  line-height: 1.15; /* 竖排时为两列的列间距 */
  letter-spacing: 0;
  text-align: start;
  margin: 0;
  white-space: nowrap;
}

.slogan-card h2 span {
  display: block;
}

/* 第二列下沉约一个半字，形成错落 */
.slogan-card h2 span.c2 {
  margin-top: 1.5em;
}

.back-btn {
  position: absolute;
  left: 20px;
  top: 20px;
  display: flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: none;
  color: #222;
  font-size: 13px;
  padding: 0;
  text-decoration: underline;
  text-underline-offset: 3px;
  cursor: pointer;
  text-shadow: 0 1px 4px rgba(255, 255, 255, 0.7);
  transition: color 0.2s;
}

.back-btn:hover {
  color: #c8161d;
}

.right-pane {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fffaf0;
}

.role-panel {
  position: relative;
  width: 400px;
  margin-left: -71px;
}

/* 欢迎语：定高悬挂在面板顶部，不占表单流 */
.welcome-block {
  position: absolute;
  bottom: 100%;
  left: 0;
  margin-bottom: 150px;
  transform: scale(2);
  transform-origin: left bottom;
  white-space: nowrap;
  letter-spacing: 0.3em;
}

/* 左上角品牌字标 */
.left-brand {
  position: absolute;
  left: 20px;
  top: 64px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #8e0d13;
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 3px;
  text-shadow: 0 1px 6px rgba(255, 255, 255, 0.6);
  z-index: 3;
}

.left-brand img {
  height: 30px;
  width: auto;
}

/* 欢迎语 */
.welcome {
  font-size: 28.8px;
  font-weight: 800;
  color: #2b2b2b;
  margin: 0 0 10px;
}

.welcome-sub {
  font-size: 12px;
  color: #9b8b76;
  letter-spacing: 0.3em;
  margin: 0;
}

/* 角色页签：下划线式 */
.role-tabs {
  display: flex;
  gap: 26px;
  border-bottom: 1px solid #eee3d2;
  margin-bottom: 24px;
}

.role-tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: none;
  background: none;
  padding: 10px 2px 12px;
  font-size: 15px;
  color: #a89880;
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
}

.role-tab svg {
  color: currentColor;
}

.role-tab::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 3px;
  background: transparent;
  transition: background 0.2s;
}

.role-tab:hover {
  color: #c8161d;
}

.role-tab.on {
  color: #2b2b2b;
  font-weight: 700;
}

.role-tab.on::after {
  background: #c8161d;
}

/* 表单：左对齐，标签在上，直角输入框 */
.login-form {
  display: block;
}

.field-label {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #4a4a4a;
  margin: 0 0 8px;
}

.field-label + .el-input,
.field-label ~ .el-input {
  margin-bottom: 20px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 0;
  box-shadow: 0 0 0 1px #ddd2c2 inset;
  background: #fff;
}

.login-form :deep(.el-input__inner) {
  font-size: 16px;
  height: 42px;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c8a06a inset;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px #c8161d inset;
}

.form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 2px 0 20px;
}

.form-row :deep(.el-checkbox__label) {
  font-size: 13.5px;
  color: #666;
}

.form-row :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #c8161d;
  border-color: #c8161d;
  border-radius: 0;
}

.form-row :deep(.el-checkbox__inner) {
  border-radius: 0;
}

.link {
  color: #c8161d;
  font-size: 13.5px;
  cursor: pointer;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.submit-btn {
  width: 100%;
  border-radius: 0;
  background: #c8161d;
  border-color: #c8161d;
  font-size: 16px;
  letter-spacing: 4px;
  text-indent: 4px;
}

.submit-btn:hover {
  background: #a01016;
  border-color: #a01016;
}

.reg-line {
  margin-top: 16px;
  font-size: 13.5px;
  color: #9b8b76;
}

.reg-line .sep {
  margin: 0 8px;
  color: #d5c8b4;
}

.bank-tip {
  margin-top: 16px;
  border-radius: 0;
}

.demo {
  margin-top: 14px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-cap {
  font-size: 12.5px;
  color: #b0a08a;
}

.demo-tag {
  cursor: pointer;
  border-radius: 0;
}
</style>
