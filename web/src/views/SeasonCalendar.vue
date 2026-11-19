<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">时令日历</h2>
      <span class="muted">一种农产品一个产季三个时间点：开订、截止、上市，按季放量、定金锁份额</span>
    </div>

    <!-- 图例 -->
    <div class="legend">
      <span class="lg"><i class="dot open"></i>开订</span>
      <span class="lg"><i class="dot close"></i>截止</span>
      <span class="lg"><i class="dot ship"></i>上市</span>
      <span class="lg muted">点击日期下方的商品可进入详情预定</span>
    </div>

    <!-- 月历 -->
    <div class="card calendar-card">
      <div class="cal-head">
        <el-button circle plain @click="shiftMonth(-1)"><ArrowLeft :size="16" /></el-button>
        <div class="cal-month">{{ year }} 年 {{ month }} 月</div>
        <el-button circle plain @click="shiftMonth(1)"><ArrowRight :size="16" /></el-button>
        <el-button plain size="small" style="margin-left: 16px" @click="goToday">本月</el-button>
      </div>

      <div class="cal-grid cal-week">
        <div v-for="w in weekNames" :key="w" class="cal-weekday">{{ w }}</div>
      </div>
      <div class="cal-grid">
        <div v-for="(cell, i) in cells" :key="i" class="cal-cell"
             :class="{ dim: cell.dim, today: cell.isToday }">
          <div class="cal-day">{{ cell.day || '' }}</div>
          <div v-for="ev in cell.events" :key="ev.key" class="cal-event" :class="ev.type"
               :title="`${ev.name} · ${ev.label}`" @click="goProduct(ev.orderId)">
            {{ ev.name }}
          </div>
        </div>
      </div>
    </div>

    <!-- 档期列表 -->
    <h2 class="section-title" style="margin: 28px 0 16px">
      当季档期
      <span class="muted" style="font-size: 13px; font-weight: 400; margin-left: 10px">
        共 {{ slots.length }} 个档期，先付定金锁份额，上市后补尾款
      </span>
    </h2>
    <div v-loading="loading" class="slot-grid">
      <div v-for="it in slots" :key="it.slot.slotId" class="slot card" @click="goProduct(it.slot.orderId)">
        <div class="slot-top">
          <span class="tag-soft">{{ it.slot.category || '时令' }}</span>
          <el-tag size="small" effect="plain" :type="phaseTagType(it.phase)">{{ phaseText(it.phase) }}</el-tag>
        </div>
        <div class="slot-name">{{ it.slot.productName }}</div>
        <div class="muted"><MapPin :size="13" style="vertical-align: -2px" /> {{ it.slot.origin || '产地直供' }} · {{ it.slot.farmerName }}</div>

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
            <span class="muted"> / {{ it.slot.unit }}</span>
          </div>
          <span class="tag-soft">定金 {{ Math.round(it.slot.depositRate * 100) }}%</span>
        </div>
      </div>
    </div>
    <div v-if="!loading && !slots.length" class="empty">当前没有可预定的档期，敬请期待下一个产季</div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { get } from '../api'
import { ArrowLeft, ArrowRight, MapPin } from 'lucide-vue-next'

const router = useRouter()
const loading = ref(true)
const slots = ref([])
const now = new Date()
const year = ref(now.getFullYear())
const month = ref(now.getMonth() + 1)
const weekNames = ['一', '二', '三', '四', '五', '六', '日']

const events = computed(() => {
  const list = []
  slots.value.forEach((it) => {
    const s = it.slot
    list.push({ date: day(s.slotOpen), type: 'open', label: '开订', name: s.productName, orderId: s.orderId })
    list.push({ date: day(s.slotClose), type: 'close', label: '截止', name: s.productName, orderId: s.orderId })
    list.push({ date: day(s.shipStart), type: 'ship', label: '上市', name: s.productName, orderId: s.orderId })
  })
  return list
})

const cells = computed(() => {
  const y = year.value
  const m = month.value
  const first = new Date(y, m - 1, 1)
  // 周一为一周开始
  const lead = (first.getDay() + 6) % 7
  const daysInMonth = new Date(y, m, 0).getDate()
  const today = new Date()
  const list = []
  for (let i = 0; i < lead; i++) list.push({ day: 0, dim: true, events: [] })
  for (let d = 1; d <= daysInMonth; d++) {
    const key = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    list.push({
      day: d,
      dim: false,
      isToday: today.getFullYear() === y && today.getMonth() + 1 === m && today.getDate() === d,
      events: events.value
        .filter((e) => e.date === key)
        .map((e, idx) => ({ ...e, key: key + '-' + idx }))
    })
  }
  return list
})

function day(v) {
  if (!v) return ''
  return String(v).slice(0, 10)
}

function fmtDay(v) {
  const s = day(v)
  return s ? s.slice(5).replace('-', '/') : '—'
}

function shiftMonth(n) {
  let m = month.value + n
  let y = year.value
  if (m < 1) { m = 12; y-- }
  if (m > 12) { m = 1; y++ }
  year.value = y
  month.value = m
}

function goToday() {
  year.value = now.getFullYear()
  month.value = now.getMonth() + 1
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
  if (orderId) router.push('/product/' + orderId)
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

.legend {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-bottom: 14px;
  font-size: 13px;
}

.lg {
  display: flex;
  align-items: center;
  gap: 6px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}

.dot.open { background: var(--brand-accent); }
.dot.close { background: var(--brand); }
.dot.ship { background: #10b981; }

/* 月历 */
.calendar-card { padding: 20px 24px; }
.cal-head {
  display: flex;
  align-items: center;
  margin-bottom: 14px;
}
.cal-month {
  font-size: 18px;
  font-weight: 700;
  margin: 0 16px;
  min-width: 120px;
}
.cal-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 6px;
}
.cal-week { margin-bottom: 6px; }
.cal-weekday {
  text-align: center;
  font-size: 12px;
  color: var(--muted);
  padding: 4px 0;
}
.cal-cell {
  min-height: 84px;
  border: 1px solid var(--line);
  border-radius: 8px;
  padding: 6px 8px;
  background: #fff;
  transition: border-color 0.2s;
}
.cal-cell:hover { border-color: var(--brand-accent); }
.cal-cell.dim { background: #faf7f0; }
.cal-cell.today { border-color: var(--brand); }
.cal-day {
  font-size: 13px;
  font-weight: 600;
  color: var(--ink);
  margin-bottom: 4px;
}
.cal-cell.today .cal-day {
  color: var(--brand);
}
.cal-event {
  font-size: 11px;
  line-height: 1.4;
  border-radius: 4px;
  padding: 1px 6px;
  margin-bottom: 3px;
  cursor: pointer;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.cal-event.open { background: #fdf1dc; color: #9a6b00; }
.cal-event.close { background: var(--brand-light); color: var(--brand); }
.cal-event.ship { background: #dcf5ec; color: #0b7a56; }

/* 档期卡片 */
.slot-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}
.slot { cursor: pointer; transition: box-shadow 0.2s, transform 0.2s; }
.slot:hover {
  box-shadow: 0 8px 24px rgba(200, 22, 29, 0.1);
  transform: translateY(-2px);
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
