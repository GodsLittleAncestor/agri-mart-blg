<template>
  <div class="page">
    <h2 class="section-title">行情与智能</h2>
    <div class="cards">
      <div v-for="c in cards" :key="c.crop" class="metric card" @click="pick(c.crop)">
        <div class="label">{{ c.crop }}</div>
        <div class="value">¥{{ c.price }}</div>
        <div class="change" :class="{ up: c.changePercent > 0, down: c.changePercent < 0 }">
          {{ c.changePercent > 0 ? '↑' : c.changePercent < 0 ? '↓' : '—' }}
          {{ Math.abs(c.changePercent || 0) }}%
        </div>
        <div class="muted">{{ c.day }} 均价</div>
      </div>
    </div>

    <div class="card chart-card">
      <div class="chart-head">
        <div>
          <span class="section-title" style="margin: 0">{{ crop }} · 近 12 个月均价</span>
          <div class="muted">数据来自平台行情库，共 {{ total }} 条历史记录</div>
        </div>
        <el-select v-model="crop" filterable style="width: 200px" @change="load">
          <el-option v-for="c in crops" :key="c.name" :label="c.name" :value="c.name" />
        </el-select>
      </div>

      <svg v-if="points.length" :viewBox="`0 0 ${W} ${H}`" class="chart">
        <defs>
          <linearGradient id="area" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="#2f9e44" stop-opacity="0.28" />
            <stop offset="100%" stop-color="#2f9e44" stop-opacity="0.02" />
          </linearGradient>
        </defs>
        <line v-for="n in 4" :key="'g' + n" :x1="40" :y1="n * (H - 40) / 4" :x2="W - 20"
              :y2="n * (H - 40) / 4" stroke="#eef0ee" />
        <path :d="areaPath" fill="url(#area)" />
        <polyline :points="linePoints" fill="none" stroke="#2f9e44" stroke-width="2.5"
                  stroke-linejoin="round" />
        <circle v-for="(p, i) in plotted" :key="i" :cx="p.x" :cy="p.y" r="3.5" fill="#2f9e44" />
        <text v-for="(p, i) in plotted" :key="'t' + i" :x="p.x" :y="H - 10" text-anchor="middle"
              font-size="11" fill="#94a3b8">{{ p.label }}</text>
        <text :x="8" :y="pMaxY + 4" font-size="11" fill="#94a3b8">{{ maxV }}</text>
        <text :x="8" :y="pMinY + 4" font-size="11" fill="#94a3b8">{{ minV }}</text>
      </svg>

      <div class="forecast">
        <div class="fc-title">未来 3 个月预测</div>
        <div class="fc-body">
          <div v-for="p in forecast.points" :key="p.day" class="fc-item">
            <div class="fc-day">{{ p.day }}</div>
            <div class="fc-price">¥{{ p.price }}</div>
          </div>
          <div v-if="!forecast.points?.length" class="muted">历史数据不足，暂不预测</div>
        </div>
        <div class="muted method">{{ forecast.method }}</div>
        <div class="notice">{{ forecast.notice }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { get } from '../api'

const W = 760
const H = 260
const cards = ref([])
const crops = ref([])
const crop = ref('海螺')
const points = ref([])
const forecast = ref({})
const total = ref(0)

const values = computed(() => points.value.map((p) => Number(p.price)))
const minV = computed(() => Math.min(...values.value))
const maxV = computed(() => Math.max(...values.value))

const plotted = computed(() => {
  const vs = values.value
  if (!vs.length) return []
  const min = minV.value
  const max = maxV.value
  const span = max - min || 1
  const stepX = (W - 60) / Math.max(vs.length - 1, 1)
  return vs.map((v, i) => ({
    x: 40 + i * stepX,
    y: 20 + (1 - (v - min) / span) * (H - 70),
    label: points.value[i].day.slice(2)
  }))
})

const linePoints = computed(() => plotted.value.map((p) => `${p.x},${p.y}`).join(' '))
const areaPath = computed(() => {
  if (!plotted.value.length) return ''
  const first = plotted.value[0]
  const last = plotted.value[plotted.value.length - 1]
  const bottom = H - 30
  return `M${first.x},${bottom} L${plotted.value.map((p) => `${p.x},${p.y}`).join(' L')} L${last.x},${bottom} Z`
})
const pMinY = computed(() => 20 + (H - 70))
const pMaxY = computed(() => 20)

async function load() {
  const [t, f] = await Promise.all([
    get('/api/market/trend', { crop: crop.value, months: 12 }),
    get('/api/market/forecast', { crop: crop.value }).catch(() => ({ data: {} }))
  ])
  points.value = t.data?.points || []
  forecast.value = f.data || {}
}

function pick(name) {
  crop.value = name
  load()
}

onMounted(async () => {
  const [ov, cs] = await Promise.all([get('/api/market/overview'), get('/api/market/crops')])
  cards.value = ov.data?.cards || []
  total.value = ov.data?.total || 0
  crops.value = cs.data || []
  if (crops.value.length) {
    crop.value = cards.value[0]?.crop || crops.value[0].name
  }
  load()
})
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 14px;
  margin-bottom: 20px;
}

.metric {
  cursor: pointer;
  padding: 16px;
}

.metric:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.07);
}

.label {
  font-size: 13px;
  color: var(--muted);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.value {
  font-size: 22px;
  font-weight: 800;
  margin: 6px 0 2px;
}

.change {
  font-size: 12px;
  color: #868e96;
}

.change.up {
  color: #e03131;
}

.change.down {
  color: #2f9e44;
}

.chart-card {
  padding: 20px 24px 24px;
}

.chart-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 8px;
}

.chart {
  width: 100%;
  height: 280px;
}

.forecast {
  margin-top: 8px;
  border-top: 1px dashed var(--line);
  padding-top: 16px;
}

.fc-title {
  font-weight: 700;
  margin-bottom: 12px;
}

.fc-body {
  display: flex;
  gap: 16px;
}

.fc-item {
  background: var(--brand-light);
  border-radius: 10px;
  padding: 12px 20px;
  min-width: 120px;
}

.fc-day {
  font-size: 12px;
  color: var(--muted);
}

.fc-price {
  font-size: 20px;
  font-weight: 800;
  color: var(--brand);
}

.method {
  margin-top: 14px;
}

.notice {
  margin-top: 6px;
  font-size: 12px;
  color: #e8590c;
}
</style>
