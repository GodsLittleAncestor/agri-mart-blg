<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">时令商城</h2>
      <span class="muted">按月吃当季 · 定金锁份额 · 上市后产地直发，全年 12 个月都有时令好货</span>
    </div>

    <!-- 月份选择条 -->
    <div class="month-bar card">
      <div
        v-for="m in 12"
        :key="m"
        class="month-item"
        :class="{ on: m === selMonth, now: m === curMonth }"
        @click="selMonth = m"
      >
        <span class="m-num">{{ m }}月</span>
        <span class="m-count">{{ monthSlots(m).length || '—' }} 档</span>
        <span v-if="m === curMonth" class="m-badge">本月</span>
      </div>
    </div>

    <!-- 当月导语 -->
    <div class="month-intro">
      <span class="intro-quote">「{{ monthIntro[selMonth - 1] }}」</span>
      <span class="muted">{{ monthSlots(selMonth).length }} 个档期 · 先付定金锁份额，上市后补尾款</span>
    </div>

    <!-- 档期卡片 -->
    <div v-loading="loading" class="slot-grid">
      <div v-for="it in monthSlots(selMonth)" :key="it.slot.slotId" class="slot card">
        <div class="slot-top">
          <span class="tag-soft">{{ it.slot.category || '时令' }}</span>
          <el-tag size="small" effect="plain" :type="phaseTagType(it.phase)">{{ phaseText(it.phase) }}</el-tag>
        </div>
        <div class="slot-name">{{ it.slot.productName }}</div>
        <div class="muted"><MapPin :size="13" style="vertical-align: -2px" /> {{ it.slot.origin || '产地直供' }} · {{ it.slot.farmerName === 'wangya' ? '王垭' : it.slot.farmerName === 'laoli' ? '老李' : it.slot.farmerName }}家的地</div>
        <p v-if="it.slot.remark" class="slot-remark">{{ it.slot.remark }}</p>

        <div class="slot-steps">
          <div class="step">
            <div class="step-date">{{ fmtDay(it.slot.slotOpen) }}</div>
            <div class="step-label open">开订</div>
          </div>
          <div class="step-line"></div>
          <div class="step">
            <div class="step-date">{{ fmtDay(it.slot.slotClose) }}</div>
            <div class="step-label close">截止</div>
          </div>
          <div class="step-line"></div>
          <div class="step">
            <div class="step-date">{{ fmtDay(it.slot.shipStart) }}</div>
            <div class="step-label ship">上市</div>
          </div>
        </div>

        <div class="slot-progress">
          <div class="bar"><i :style="{ width: percent(it.slot) + '%' }"></i></div>
          <div class="muted">已锁 {{ it.slot.sold }} / {{ it.slot.quota }} 份 · 剩余 {{ it.remain }} 份</div>
        </div>

        <div class="slot-bottom">
          <div>
            <span class="price">¥{{ it.slot.priceRef }}</span>
            <span class="muted"> / {{ it.slot.unit }} · 定金 {{ Math.round(it.slot.depositRate * 100) }}%</span>
          </div>
          <el-button v-if="it.phase === 'shipped'" type="danger" @click="goProduct(it.slot.orderId)">立即购买</el-button>
          <el-button v-else-if="it.phase === 'closed'" disabled>预定已截止</el-button>
          <el-button v-else type="danger" @click="goProduct(it.slot.orderId)">
            {{ it.phase === 'notOpen' ? '提前锁定' : '立即预定' }}
          </el-button>
        </div>
      </div>
    </div>
    <div v-if="!loading && !monthSlots(selMonth).length" class="empty">这个月暂时没有档期，敬请期待下一个产季</div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { get } from '../api'
import { MapPin } from 'lucide-vue-next'

const router = useRouter()
const loading = ref(true)
const slots = ref([])
const curMonth = new Date().getMonth() + 1
const selMonth = ref(curMonth)

/* 各月时令导语 */
const monthIntro = [
  '一月草莓红，温室头茬果，甜过初恋',
  '二月血橙红心，立春前后的甜要等得起',
  '三月春笋顶土，挖一茬吃一茬，鲜掉眉毛',
  '四月明前茶贵如金，抢的是头采那口鲜',
  '五月枇杷黄，皮薄肉厚，一咬一兜蜜',
  '六月茵红李挂枝，脆嫩酸甜正是时候',
  '七月水蜜桃熟透，捏一下就淌蜜水',
  '八月葡萄满架，乒乓果子一串串',
  '九月板栗开口，白露后的甜糯最实在',
  '十月蜜柚压弯枝，红心一瓣赛一瓣',
  '十一月脐橙泛黄，霜打过后甜度才够',
  '十二月豌豆尖掐尖，涮火锅就等这一口'
]

function monthSlots(m) {
  return slots.value.filter((it) => new Date(it.slot.shipStart).getMonth() + 1 === m)
}

function fmtDay(v) {
  if (!v) return '—'
  const s = String(v).slice(0, 10)
  return s.slice(5).replace('-', '/')
}

function percent(s) {
  return Math.min(100, Math.round((s.sold / Math.max(s.quota, 1)) * 100))
}

function phaseText(p) {
  return { onSale: '预售中', notOpen: '即将开订', closed: '已截止', shipped: '已上市' }[p] || '预售中'
}

function phaseTagType(p) {
  return { onSale: 'success', notOpen: 'warning', closed: 'info', shipped: 'info' }[p] || 'success'
}

function goProduct(orderId) {
  if (orderId) {
    router.push('/product/' + orderId)
  } else {
    ElMessage.info('该档期正在备货中，可先到商城逛逛同类商品')
    router.push('/shop')
  }
}

onMounted(async () => {
  try {
    const res = await get('/api/season/calendar')
    slots.value = res.data || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 14px;
}

/* 月份选择条 */
.month-bar {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 0;
  padding: 10px;
  margin-bottom: 16px;
}
.month-item {
  text-align: center;
  padding: 10px 0;
  cursor: pointer;
  border-right: 1px solid var(--line);
  transition: background 0.2s;
  position: relative;
}
.month-item:last-child { border-right: none; }
.month-item:hover { background: #faf7f0; }
.month-item.on { background: var(--brand-light); }
.m-num {
  display: block;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink);
}
.month-item.on .m-num { color: var(--brand); }
.m-count {
  display: block;
  font-size: 11px;
  color: var(--muted);
  margin-top: 3px;
}
.m-badge {
  position: absolute;
  top: 2px;
  right: 4px;
  font-size: 10px;
  background: var(--brand);
  color: #fff;
  padding: 0 4px;
}

.month-intro {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}
.intro-quote {
  font-size: 16px;
  font-weight: 600;
  color: var(--brand);
}

/* 档期卡片 */
.slot-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  min-height: 200px;
}
.slot-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.slot-name {
  font-size: 17px;
  font-weight: 700;
  margin-bottom: 4px;
}
.slot .muted { line-height: 1.7; }
.slot-remark {
  font-size: 13px;
  color: var(--muted);
  margin: 8px 0 0;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.slot-steps {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 16px 0 12px;
}
.step { text-align: center; }
.step-date { font-size: 14px; font-weight: 700; }
.step-label {
  font-size: 11px;
  margin-top: 2px;
  display: inline-block;
  padding: 0 8px;
  border-radius: 999px;
}
.step-label.open { background: #fdf1dc; color: #9a6b00; }
.step-label.close { background: var(--brand-light); color: var(--brand); }
.step-label.ship { background: #dcf5ec; color: #0b7a56; }
.step-line {
  flex: 1;
  height: 2px;
  background: var(--line);
  margin: 0 8px 16px;
}

.slot-progress { margin-bottom: 12px; }
.bar {
  height: 8px;
  background: #f1ece2;
  border-radius: 999px;
  overflow: hidden;
  margin-bottom: 6px;
}
.bar i {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, var(--brand-accent), var(--brand));
  transition: width 0.4s;
}
.slot-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.slot .price { font-size: 20px; }
</style>
