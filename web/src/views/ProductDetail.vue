<template>
  <div v-loading="loading" class="page detail-page">
    <el-breadcrumb separator="/" style="margin-bottom: 18px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/shop' }">商城</el-breadcrumb-item>
      <el-breadcrumb-item>{{ product.title }}</el-breadcrumb-item>
    </el-breadcrumb>

    <!-- 京东式购买区 -->
    <div class="card buy-area">
      <div class="gallery">
        <div class="big">
          <SmartImage :src="currentImg" :placeholder="product.title" />
        </div>
        <div v-if="gallery.length > 1" class="thumbs">
          <div v-for="(g, i) in gallery" :key="i" class="thumb"
               :class="{ on: currentImg === g }" @click="currentImg = g">
            <SmartImage :src="g" :placeholder="product.title" />
          </div>
        </div>
      </div>

      <div class="info">
        <h1>{{ product.title }}</h1>
        <p class="sub muted">{{ product.content }}</p>

        <!-- 红底价格栏 -->
        <div class="price-bar">
          <span class="price-label">产地直供价</span>
          <span class="price big">¥{{ product.price }}</span>
          <span v-if="slot" class="unit muted">/ {{ slot.slot.unit }}</span>
          <span v-if="slot" class="phase-tag">{{ slotText }}</span>
        </div>

        <!-- 服务承诺 -->
        <div class="promise">
          <span>✓ 产地直发</span>
          <span>✓ 溯源保障</span>
          <span>✓ 坏果包赔</span>
        </div>

        <dl class="meta">
          <div class="meta-row"><dt>农户</dt><dd>{{ product.ownName }} <el-button text type="success" size="small" @click="$router.push('/farmer/' + product.ownName)">进农户主页</el-button></dd></div>
          <div class="meta-row"><dt>产地</dt><dd>{{ product.address || '——' }}</dd></div>
          <div v-if="slot" class="meta-row"><dt>本季档期</dt><dd>{{ fmt(slot.slot.slotOpen) }} 开订 · {{ fmt(slot.slot.shipStart) }} 上市 · 剩 {{ slot.remain }} 份</dd></div>
        </dl>

        <!-- 数量 + 双按钮 -->
        <div class="buy-line">
          <span class="qty-label">数 量</span>
          <el-input-number v-model="count"
                           :min="1"
                           :max="slot ? Math.max(slot.remain, 1) : 999" />
        </div>
        <div class="actions">
          <el-button size="large" plain type="danger" @click="addCart(false)">加入购物车</el-button>
          <el-button size="large" type="danger" @click="buyNow">立即购买</el-button>
          <el-button v-if="slot" size="large" type="warning" :disabled="slot.phase !== 'onSale'" @click="presale">
            {{ slot.phase === 'onSale' ? '时令预定（付定金）' : slot.phase === 'notOpen' ? '还未开订' : '本季已截止' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 锚点 Tab 吸顶 -->
    <div class="anchor-bar" :class="{ stuck }">
      <a v-for="t in tabs" :key="t.key" class="anchor-item" :class="{ on: activeTab === t.key }"
         @click="scrollTo(t.key)">{{ t.label }}</a>
    </div>

    <!-- 商品详情（档期卡） -->
    <section :id="'sec-detail'" class="card section">
      <div class="section-head"><h3 class="section-title" style="margin: 0">商品详情</h3></div>
      <div class="detail-desc">
        <div class="desc-item"><span class="desc-label">商品名称</span>{{ product.title }}</div>
        <div class="desc-item"><span class="desc-label">商品介绍</span>{{ product.content || '——' }}</div>
        <div class="desc-item"><span class="desc-label">产地</span>{{ product.address || '——' }}</div>
        <div class="desc-item"><span class="desc-label">供货农户</span>{{ product.ownName }}</div>
        <div v-if="slot" class="desc-item">
          <span class="desc-label">时令档期</span>
          开订 {{ fmt(slot.slot.slotOpen) }} · 截止 {{ fmt(slot.slot.slotClose) }} · 上市 {{ fmt(slot.slot.shipStart) }}
          （定价金比例 {{ (slot.slot.depositRate * 100).toFixed(0) }}%）
        </div>
      </div>
    </section>

    <!-- 产地溯源 -->
    <section v-if="trace" :id="'sec-trace'" class="card section">
      <div class="section-head">
        <h3 class="section-title" style="margin: 0">产地溯源</h3>
        <el-button text type="success" @click="$router.push('/trace/' + trace.batch.batchNo)">查看完整溯源</el-button>
      </div>
      <div class="trace-grid">
        <div class="trace-meta">
          <div><b>{{ trace.batch.origin }}</b></div>
          <div class="muted">批次 {{ trace.batch.batchNo }} · 共 {{ trace.nodeTotal }} 个节点</div>
          <div class="climate">
            <span>海拔 {{ trace.batch.altitude }}m</span>
            <span>年均温 {{ trace.batch.avgTemp }}℃</span>
            <span>年降水 {{ trace.batch.rainfall }}mm</span>
          </div>
          <div class="climate-note">{{ trace.batch.climateNote }}</div>
        </div>
        <div class="trace-nodes">
          <div v-for="n in trace.nodes" :key="n.node.nodeId" class="trace-node">
            <span class="dot"></span>
            <div>
              <div class="node-title">{{ n.typeName }} · {{ n.node.startDate }}</div>
              <div class="muted small">{{ n.node.title }}</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 农户档案 -->
    <section v-if="farmer" :id="'sec-farmer'" class="card section">
      <div class="section-head"><h3 class="section-title" style="margin: 0">农户档案</h3></div>
      <div class="farmer-card">
        <el-avatar :size="56" :src="farmerUser?.avatar">
          {{ (farmer.realName || farmer.farmerName).slice(0, 1) }}
        </el-avatar>
        <div class="farmer-info">
          <div class="farmer-name">
            {{ farmer.realName || farmer.farmerName }}
            <el-tag v-if="farmer.level" size="small" type="success" effect="plain">{{ farmer.level }} 级</el-tag>
          </div>
          <div class="muted">{{ farmer.origin }} · {{ farmer.cropCategory }} · {{ farmer.landArea }} 亩</div>
        </div>
        <el-button plain @click="$router.push('/farmer/' + product.ownName)">进入农户主页</el-button>
      </div>
    </section>

    <!-- 吸底操作栏（滚动过首屏后常驻） -->
    <div v-if="stuck && !loading" class="sticky-bar">
      <div class="page sticky-inner">
        <div class="sticky-thumb"><SmartImage :src="product.picture" :placeholder="product.title" /></div>
        <div class="sticky-title">{{ product.title }}</div>
        <div class="sticky-price price">¥{{ product.price }}</div>
        <div class="sticky-actions">
          <el-input-number v-model="count" :min="1" size="small"
                           :max="slot ? Math.max(slot.remain, 1) : 999" />
          <el-button plain type="danger" @click="addCart(false)">加入购物车</el-button>
          <el-button type="danger" @click="buyNow">立即购买</el-button>
        </div>
      </div>
    </div>

    <!-- 加购成功 mini 浮层 -->
    <transition name="fade">
      <div v-if="miniCart" class="mini-cart">
        <div class="mini-head">✓ 已成功加入购物车</div>
        <div class="mini-body">
          <div class="mini-thumb"><SmartImage :src="product.picture" :placeholder="product.title" /></div>
          <div>
            <div class="mini-title">{{ product.title }}</div>
            <div class="price">¥{{ product.price }} × {{ count }}</div>
          </div>
        </div>
        <div class="mini-actions">
          <el-button size="small" @click="miniCart = false">继续逛</el-button>
          <el-button size="small" type="success" @click="$router.push('/cart')">去结算</el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../api'
import { useStore } from 'vuex'
import SmartImage from '../components/SmartImage.vue'

const route = useRoute()
const router = useRouter()
const store = useStore()
const product = ref({})
const slot = ref(null)
const trace = ref(null)
const farmer = ref(null)
const farmerUser = ref(null)
const count = ref(1)
const loading = ref(true)

const currentImg = ref('')
const gallery = ref([])
const stuck = ref(false)
const activeTab = ref('detail')
const miniCart = ref(false)
let miniTimer = null

const tabs = [
  { key: 'detail', label: '商品详情' },
  { key: 'trace', label: '产地溯源' },
  { key: 'farmer', label: '农户档案' }
]

const slotText = computed(() => {
  if (!slot.value) return ''
  if (slot.value.phase === 'onSale') return '距上市 ' + slot.value.daysToShip + ' 天'
  if (slot.value.phase === 'notOpen') return '即将开订'
  if (slot.value.phase === 'closed') return '已截止，待上市'
  return '已上市'
})

function fmt(v) {
  return v ? String(v).slice(0, 10) : '-'
}

function buildGallery() {
  const arr = []
  /* 商品图支持逗号分隔多图，全部进入图库 */
  if (product.value.picture) {
    for (const p of product.value.picture.split(',')) {
      const t = p.trim()
      if (t && !arr.includes(t)) arr.push(t)
    }
  }
  if (trace.value) {
    const nodes = trace.value.nodes || []
    for (const n of nodes) {
      const pic = n.node?.picture || n.node?.image || n.node?.img
      if (pic && !arr.includes(pic)) arr.push(pic)
      if (arr.length >= 6) break
    }
  }
  gallery.value = arr
  currentImg.value = arr[0] || ''
}

function scrollTo(key) {
  activeTab.value = key
  const el = document.getElementById('sec-' + key)
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function onScroll() {
  stuck.value = window.scrollY > 420
}

async function requireLogin() {
  if (!store.state.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function addCart(goMini = false) {
  if (!(await requireLogin())) return
  await post('/api/cart', { orderId: product.value.orderId, count: count.value })
  store.dispatch('refreshCart')
  if (goMini !== false) {
    /* 立即购买：静默加购后跳结算 */
    router.push('/checkout')
    return
  }
  ElMessage.success('已加入购物车')
  miniCart.value = true
  clearTimeout(miniTimer)
  miniTimer = setTimeout(() => (miniCart.value = false), 4000)
}

async function buyNow() {
  if (!(await requireLogin())) return
  await addCart(true)
}

async function presale() {
  try {
    const { value } = await ElMessageBox.prompt('请填写收货地址', '确认预定', {
      inputValue: '四川省成都市武侯区天府大道 1 号',
      confirmButtonText: '提交预定',
      cancelButtonText: '再看看'
    })
    const res = await post('/api/season/presale', {
      slotId: slot.value.slot.slotId,
      count: count.value,
      address: value
    })
    const presaleId = res.data.presaleId
    await ElMessageBox.confirm(
      `预定成功，需支付定金 ¥${res.data.depositAmount}，是否现在支付？`,
      '支付定金',
      { confirmButtonText: '立即支付', cancelButtonText: '稍后支付' }
    )
    await post(`/api/season/presale/${presaleId}/deposit`)
    ElMessage.success('定金支付成功，可在「我的」查看预定')
    router.push('/mine')
  } catch (e) {
    /* 用户取消 */
  }
}

onMounted(async () => {
  window.addEventListener('scroll', onScroll, { passive: true })
  try {
    const res = await get('/api/product/detail/' + route.params.id)
    product.value = res.data
    const [cal, tr] = await Promise.all([
      get('/api/season/calendar'),
      get('/api/trace/summary/' + route.params.id).catch(() => ({ data: null }))
    ])
    slot.value = (cal.data || []).find((x) => x.slot.orderId === product.value.orderId) || null
    trace.value = tr.data
    const home = await get('/api/farmer/home/' + product.value.ownName).catch(() => ({ data: null }))
    farmer.value = home.data?.profile || null
    farmerUser.value = home.data?.user || null
    buildGallery()
  } finally {
    loading.value = false
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', onScroll)
  clearTimeout(miniTimer)
})
</script>

<style scoped>
/* 购买区 */
.buy-area {
  display: grid;
  grid-template-columns: 420px 1fr;
  gap: 28px;
  padding: 24px;
}

.gallery .big {
  height: 380px;
  border-radius: 10px;
  background: var(--brand-light);
  overflow: hidden;
  border: 1px solid var(--line);
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.thumb {
  width: 64px;
  height: 64px;
  border-radius: 6px;
  overflow: hidden;
  border: 2px solid transparent;
  cursor: pointer;
}

.thumb.on {
  border-color: var(--brand);
}

.info h1 {
  font-size: 24px;
  margin: 0 0 8px;
  line-height: 1.4;
}

.sub {
  margin: 0 0 14px;
  font-size: 13px;
}

/* 红底价格栏 */
.price-bar {
  background: linear-gradient(90deg, #c8161d 0%, #a01016 100%);
  border-radius: 8px;
  padding: 14px 18px;
  display: flex;
  align-items: baseline;
  gap: 10px;
  color: #fff;
  margin-bottom: 14px;
}

.price-bar .price {
  color: #fff;
  font-size: 32px;
}

.price-label {
  font-size: 13px;
  opacity: 0.85;
}

.unit {
  color: rgba(255, 255, 255, 0.85) !important;
  font-size: 13px;
}

.phase-tag {
  margin-left: auto;
  background: #f5a623;
  color: #5d3b00;
  font-size: 12px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 12px;
}

/* 服务承诺 */
.promise {
  display: flex;
  gap: 18px;
  font-size: 13px;
  color: #2f9e44;
  margin-bottom: 14px;
}

/* 规格元信息 */
.meta {
  border-top: 1px dashed var(--line);
  border-bottom: 1px dashed var(--line);
  padding: 12px 0;
  margin: 0 0 16px;
}

.meta-row {
  display: flex;
  gap: 14px;
  padding: 4px 0;
  font-size: 13px;
}

.meta-row dt {
  color: #9ca3af;
  width: 64px;
  flex-shrink: 0;
}

.meta-row dd {
  margin: 0;
  color: var(--ink);
}

.buy-line {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 16px;
}

.qty-label {
  font-size: 13px;
  color: #9ca3af;
}

.actions {
  display: flex;
  gap: 12px;
}

/* 锚点 Tab */
.anchor-bar {
  position: sticky;
  top: 0;
  z-index: 30;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 10px;
  margin: 22px 0 16px;
  display: flex;
  padding: 0 10px;
  height: 48px;
  align-items: center;
}

.anchor-bar.stuck {
  border-radius: 0;
  margin-left: calc((100vw - 1200px) / -2);
  margin-right: calc((100vw - 1200px) / -2);
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.anchor-item {
  padding: 0 22px;
  height: 100%;
  display: flex;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
  color: #495057;
  cursor: pointer;
  position: relative;
}

.anchor-item.on {
  color: var(--brand);
}

.anchor-item.on::after {
  content: '';
  position: absolute;
  left: 20px;
  right: 20px;
  bottom: 0;
  height: 3px;
  background: var(--brand);
  border-radius: 2px 2px 0 0;
}

/* 详情区块 */
.section {
  padding: 22px 26px;
  margin-bottom: 18px;
  scroll-margin-top: 70px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.desc-item {
  display: flex;
  gap: 16px;
  padding: 8px 0;
  font-size: 14px;
  line-height: 1.6;
}

.desc-label {
  color: #9ca3af;
  width: 80px;
  flex-shrink: 0;
}

/* 溯源 */
.trace-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.climate {
  display: flex;
  gap: 12px;
  margin: 10px 0;
  font-size: 13px;
  color: #495057;
}

.climate span {
  background: #f1f3f5;
  padding: 4px 10px;
  border-radius: 6px;
}

.climate-note {
  font-size: 13px;
  color: var(--brand);
  line-height: 1.6;
}

.trace-nodes {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.trace-node {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--brand);
  margin-top: 6px;
}

.node-title {
  font-size: 14px;
  font-weight: 600;
}

.small {
  font-size: 12px;
}

/* 农户 */
.farmer-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.farmer-info {
  flex: 1;
}

.farmer-name {
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

/* 吸底操作栏 */
.sticky-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  border-top: 1px solid var(--line);
  box-shadow: 0 -4px 16px rgba(0, 0, 0, 0.08);
  z-index: 50;
}

.sticky-inner {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.sticky-thumb {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid var(--line);
  flex-shrink: 0;
}

.sticky-title {
  flex: 1;
  font-weight: 600;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.sticky-price {
  font-size: 22px;
}

.sticky-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* mini 浮层 */
.mini-cart {
  position: fixed;
  right: 40px;
  bottom: 90px;
  width: 300px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.14);
  z-index: 60;
  overflow: hidden;
}

.mini-head {
  background: #f8fdf9;
  color: #2f9e44;
  font-size: 13px;
  font-weight: 700;
  padding: 10px 16px;
  border-bottom: 1px solid var(--line);
}

.mini-body {
  display: flex;
  gap: 12px;
  padding: 14px 16px;
  align-items: center;
}

.mini-thumb {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--line);
  flex-shrink: 0;
}

.mini-title {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.mini-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 0 16px 14px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s, transform 0.25s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
