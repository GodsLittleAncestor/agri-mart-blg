<template>
  <div class="page">
    <section class="hero" :style="heroStyle">
      <div class="hero-text">
        <div class="kicker">按季上架 · 定金锁份额</div>
        <h1>现在这个季节，该吃什么</h1>
        <p>农产品跟着节气走。开订时付定金锁定份额，上市前补尾款，农户按订单采摘发货。</p>
        <el-button type="success" size="large" @click="$router.push('/shop')">去商城逛逛</el-button>
      </div>
      <div class="hero-card">
        <div class="hero-card-title">本季在售档期</div>
        <div class="hero-num">{{ list.length }}</div>
        <div class="muted">个品类正在开放预定</div>
      </div>
    </section>

    <h2 class="section-title">时令日历</h2>
    <div v-loading="loading" class="grid">
      <div v-for="item in list" :key="item.slot.slotId" class="slot" @click="goSlot(item.slot)">
        <div class="slot-head">
          <span class="tag-soft">{{ item.slot.category }}</span>
          <span class="countdown" v-if="item.phase === 'onSale'">距上市 {{ item.daysToShip }} 天</span>
          <span class="countdown closed" v-else-if="item.phase === 'notOpen'">即将开订</span>
          <span class="countdown closed" v-else>已截止</span>
        </div>
        <div class="slot-name">{{ item.slot.productName }}</div>
        <div class="slot-origin">{{ item.slot.origin }}</div>
        <div class="slot-meta">
          <span class="price">¥{{ item.slot.priceRef }}</span>
          <span class="muted">/ {{ item.slot.unit }}</span>
          <span class="remain">剩 {{ item.remain }} 份</span>
        </div>
        <div class="bar">
          <div class="bar-inner" :style="{ width: soldPercent(item) + '%' }"></div>
        </div>
        <div class="slot-remark">{{ item.slot.remark }}</div>
      </div>
      <div v-if="!loading && !list.length" class="empty">当前没有在售档期</div>
    </div>

    <h2 class="section-title" style="margin-top: 40px">当季好货</h2>
    <div class="products">
      <div v-for="p in products" :key="p.orderId" class="product" @click="$router.push('/product/' + p.orderId)">
        <div class="thumb">
          <SmartImage :src="p.picture" :placeholder="p.title" />
        </div>
        <div class="product-body">
          <div class="product-title">{{ p.title }}</div>
          <div class="muted">{{ p.ownName }}</div>
          <div class="price">¥{{ p.price }}</div>
        </div>
      </div>
      <div v-if="!products.length" class="empty">暂无商品</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { get } from '../api'
import SmartImage from '../components/SmartImage.vue'

const router = useRouter()
const list = ref([])
const products = ref([])
const loading = ref(true)
const heroStyle = {
  backgroundImage:
    'linear-gradient(120deg, rgba(24,49,34,0.92), rgba(47,158,68,0.72)), url(/upload/banner/home.png)',
  backgroundSize: 'cover',
  backgroundPosition: 'center'
}

function soldPercent(item) {
  return Math.min(100, Math.round((item.slot.sold / Math.max(item.slot.quota, 1)) * 100))
}

function goSlot(slot) {
  if (slot.orderId) {
    router.push('/product/' + slot.orderId)
  }
}

onMounted(async () => {
  try {
    const [cal, prods] = await Promise.all([
      get('/api/season/calendar'),
      get('/api/product/list', { pageNum: 1, pageSize: 8 })
    ])
    list.value = cal.data || []
    products.value = prods.data?.list || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(120deg, #1f3d2b, #2f9e44);
  color: #fff;
  border-radius: 16px;
  padding: 40px 48px;
  margin-bottom: 36px;
}

.kicker {
  font-size: 13px;
  letter-spacing: 2px;
  opacity: 0.85;
  margin-bottom: 12px;
}

.hero h1 {
  margin: 0 0 12px;
  font-size: 34px;
}

.hero p {
  margin: 0 0 24px;
  opacity: 0.9;
  max-width: 520px;
  line-height: 1.7;
}

.hero-card {
  background: rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  padding: 24px 32px;
  text-align: center;
  min-width: 180px;
}

.hero-card .muted {
  color: rgba(255, 255, 255, 0.88);
  font-size: 13px;
  margin-top: 4px;
}

.hero-num {
  font-size: 48px;
  font-weight: 800;
  line-height: 1.1;
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.slot {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 18px;
  cursor: pointer;
  transition: all 0.2s;
}

.slot:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.08);
}

.slot-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.countdown {
  color: var(--warn);
  font-size: 12px;
  background: #fff4e6;
  padding: 2px 8px;
  border-radius: 999px;
}

.countdown.closed {
  color: #868e96;
  background: #f1f3f5;
}

.slot-name {
  font-size: 20px;
  font-weight: 700;
}

.slot-origin {
  color: var(--muted);
  font-size: 13px;
  margin: 6px 0 12px;
}

.slot-meta {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.remain {
  margin-left: auto;
  font-size: 12px;
  color: var(--brand);
}

.bar {
  height: 6px;
  background: #f1f3f5;
  border-radius: 999px;
  margin: 12px 0;
  overflow: hidden;
}

.bar-inner {
  height: 100%;
  background: var(--brand);
}

.slot-remark {
  font-size: 13px;
  color: #495057;
  line-height: 1.6;
}

.products {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.product {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.product:hover {
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.08);
}

.thumb {
  height: 150px;
  background: var(--brand-light);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand);
  font-size: 28px;
  font-weight: 800;
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-body {
  padding: 12px 14px 16px;
}

.product-title {
  font-weight: 600;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
