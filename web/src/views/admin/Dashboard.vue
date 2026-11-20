<template>
  <div>
    <h2 class="section-title">数据看板</h2>

    <!-- 核心指标 -->
    <div class="cards">
      <div class="card metric"><div class="label">注册用户 / 认证农户</div><div class="value">{{ s.userTotal || 0 }}<span class="sub"> / {{ s.certifiedFarmers || 0 }}</span></div></div>
      <div class="card metric"><div class="label">在售商品 / 全部</div><div class="value">{{ s.productOnSale || 0 }}<span class="sub"> / {{ s.productTotal || 0 }}</span></div></div>
      <div class="card metric"><div class="label">成交订单 / 交易额</div><div class="value">{{ s.orderTotal || 0 }}<span class="sub"> / {{ fmtWan(s.gmv) }}元</span></div></div>
      <div class="card metric"><div class="label">内容数 / 总浏览</div><div class="value">{{ s.feedTotal || 0 }}<span class="sub"> / {{ fmtWan(s.feedViews) }}</span></div></div>
    </div>

    <!-- 风险提示 -->
    <div class="card risk-card" v-if="risks.length">
      <div class="risk-title">待处理事项</div>
      <div class="risk-items">
        <div v-for="r in risks" :key="r.label" class="risk-item" :class="{ danger: r.value > 0 }" @click="r.to && $router.push(r.to)">
          <b>{{ r.value }}</b><span>{{ r.label }}</span>
        </div>
      </div>
    </div>

    <!-- 趋势图 -->
    <div class="trend-grid">
      <div class="card">
        <h3 style="margin-top: 0">近 30 天订单与交易额</h3>
        <div ref="orderChartRef" class="chart"></div>
      </div>
      <div class="card">
        <h3 style="margin-top: 0">近 30 天注册与内容发布</h3>
        <div ref="userChartRef" class="chart"></div>
      </div>
    </div>

    <!-- 结构分析 -->
    <div class="trend-grid">
      <div class="card">
        <h3 style="margin-top: 0">商品品类占比</h3>
        <div ref="categoryChartRef" class="chart"></div>
      </div>
      <div class="card">
        <h3 style="margin-top: 0">商品省份 TOP</h3>
        <div class="province-list">
          <div v-for="p in s.productProvinceDist || []" :key="p.name" class="province-row">
            <span class="p-name">{{ p.name || '未知' }}</span>
            <div class="p-bar"><i :style="{ width: provinceWidth(p.value) + '%' }"></i></div>
            <span class="p-val">{{ p.value }} 件</span>
          </div>
          <div v-if="!(s.productProvinceDist || []).length" class="empty">暂无数据</div>
        </div>
      </div>
    </div>

    <div class="card map-card" style="margin-top: 20px">
      <h3 style="margin-top: 0; margin-bottom: 12px">
        全国在售商品分布
        <span class="muted" style="font-size: 12px; font-weight: 400">颜色越深在售越多 · 悬浮查看各省数据</span>
      </h3>
      <div class="map-body">
        <ChinaMap :clickable="false" />
      </div>
    </div>

    <!-- 助农金融统计（只读） -->
    <div class="card" style="margin-top: 20px">
      <h3 style="margin-top: 0; margin-bottom: 14px">助农金融统计</h3>
      <div class="fin-cards">
        <div class="fin-metric"><span>申请总笔数</span><b>{{ fin.totalApplications || 0 }}</b></div>
        <div class="fin-metric"><span>放款笔数</span><b>{{ fin.totalLoans || 0 }}</b></div>
        <div class="fin-metric"><span>放款总额</span><b>{{ fmtWan(fin.loanAmount) }}</b></div>
        <div class="fin-metric"><span>待审笔数</span><b>{{ fin.pending || 0 }}</b></div>
      </div>
      <div class="muted" style="font-size: 12px; margin: 8px 0 16px">驳回率 {{ fin.rejectRate ?? 0 }}% · 审批由银行端执行，此处仅展示数据</div>
      <div class="fin-body">
        <div class="fin-col">
          <div class="fin-sub">各银行放款分布</div>
          <div v-for="b in fin.bankDistribution || []" :key="b.name" class="fin-bar-row">
            <span class="fin-bar-name">{{ b.name }}</span>
            <div class="fin-bar"><i :style="{ width: barWidth(b.value) + '%' }"></i></div>
            <span class="fin-bar-val">{{ b.value }} 笔 · {{ fmtWan(b.total) }}</span>
          </div>
          <div v-if="!(fin.bankDistribution || []).length" class="empty" style="padding: 16px 0">暂无数据</div>
        </div>
        <div class="fin-col">
          <div class="fin-sub">申请状态分布</div>
          <div v-for="st in fin.statusDistribution || []" :key="st.name" class="fin-bar-row">
            <span class="fin-bar-name">{{ statusText(st.name) }}</span>
            <div class="fin-bar fin-bar-gray"><i :style="{ width: barWidth(st.value) + '%' }"></i></div>
            <span class="fin-bar-val">{{ st.value }} 笔</span>
          </div>
          <div v-if="!(fin.statusDistribution || []).length" class="empty" style="padding: 16px 0">暂无数据</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed, nextTick } from 'vue'
import { get } from '../../api'
import ChinaMap from '../../components/ChinaMap.vue'
import * as echarts from 'echarts'

const s = ref({})
const fin = ref({})
const orderChartRef = ref()
const userChartRef = ref()
const categoryChartRef = ref()

const risks = computed(() => [
  { label: '待审认证', value: s.value.pendingCerts || 0, to: '/admin/todo' },
  { label: '待审档期', value: s.value.pendingSlots || 0, to: '/admin/todo' },
  { label: '待审溯源', value: s.value.pendingTraces || 0, to: '/admin/todo' },
  { label: '待受理贷款', value: s.value.pendingLoans || 0, to: '/admin/loans' },
  { label: '7天内到期档期', value: s.value.slotExpiring || 0, to: '/admin/slots' },
  { label: '封禁用户', value: s.value.bannedUsers || 0, to: '/admin/users' }
])

function statusText(st) {
  return ['已提交·待受理', '审批中', '待签约', '已放款·还款中', '已驳回', '已结清', '已取消'][st] || ('状态' + st)
}

function fmtWan(v) {
  const n = Number(v || 0)
  return n >= 10000 ? (n / 10000).toFixed(2) + ' 万' : String(Math.round(n))
}

function finMax() {
  const b = Math.max(...(fin.value.bankDistribution || []).map((x) => Number(x.value) || 0), 1)
  const st = Math.max(...(fin.value.statusDistribution || []).map((x) => Number(x.value) || 0), 1)
  return Math.max(b, st)
}

function barWidth(v) {
  return Math.max(0, Math.min(100, Math.round((Number(v || 0) / finMax()) * 100)))
}

function provinceWidth(v) {
  const max = Math.max(...(s.value.productProvinceDist || []).map((x) => x.value), 1)
  return Math.max(6, Math.round((v / max) * 100))
}

function renderCharts() {
  /* 订单 + 交易额双轴 */
  const ot = s.value.orderTrend || []
  if (orderChartRef.value) {
    const c = echarts.init(orderChartRef.value)
    c.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 50, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: ot.map((x) => x.d) },
      yAxis: [
        { type: 'value', name: '订单', minInterval: 1 },
        { type: 'value', name: '交易额', axisLabel: { formatter: (v) => (v >= 10000 ? v / 10000 + '万' : v) } }
      ],
      series: [
        { name: '订单量', type: 'line', smooth: true, data: ot.map((x) => x.c), itemStyle: { color: '#c8161d' }, areaStyle: { opacity: 0.08 } },
        { name: '交易额', type: 'line', smooth: true, yAxisIndex: 1, data: ot.map((x) => x.v), itemStyle: { color: '#f5a623' } }
      ]
    })
  }
  /* 注册 + 内容 */
  const ut = s.value.userTrend || []
  const ft = s.value.feedTrend || []
  if (userChartRef.value) {
    const c = echarts.init(userChartRef.value)
    c.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 50, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: ut.map((x) => x.d) },
      yAxis: { type: 'value', minInterval: 1 },
      series: [
        { name: '新增注册', type: 'bar', data: ut.map((x) => x.c), itemStyle: { color: '#c8161d' } },
        { name: '发布内容', type: 'bar', data: ft.map((x) => x.c), itemStyle: { color: '#f5a623' } }
      ]
    })
  }
  /* 品类占比 */
  const cd = s.value.categoryDist || []
  if (categoryChartRef.value) {
    const c = echarts.init(categoryChartRef.value)
    c.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: ['42%', '68%'], center: ['50%', '45%'],
        label: { formatter: '{b}: {c}' },
        data: cd.map((x, i) => ({ name: x.name || '其他', value: x.value, itemStyle: { color: ['#c8161d', '#f5a623', '#8a6d3b', '#5c8a4a', '#b8860b', '#a0522d'][i % 6] } }))
      }]
    })
  }
}

onMounted(async () => {
  const [stats, dash, finStats] = await Promise.all([
    get('/api/admin/manage/stats').catch(() => null),
    get('/api/admin/dashboard').catch(() => null),
    get('/api/finance/stats').catch(() => null)
  ])
  s.value = stats?.data || {}
  fin.value = finStats?.data || {}
  await nextTick()
  renderCharts()
})
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.metric .label {
  color: var(--muted);
  font-size: 13px;
}

.metric .value {
  font-size: 30px;
  font-weight: 800;
  color: var(--brand);
  margin-top: 8px;
}

.metric .value .sub {
  font-size: 16px;
  color: var(--ink);
  font-weight: 600;
}

/* 风险提示 */
.risk-card {
  margin-top: 20px;
  padding: 14px 18px;
}

.risk-title {
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 10px;
}

.risk-items {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.risk-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  background: #faf8f4;
  border: 1px solid var(--line);
  font-size: 13px;
  cursor: pointer;
}

.risk-item.danger {
  border-color: rgba(200, 22, 29, 0.4);
  background: rgba(200, 22, 29, 0.05);
}

.risk-item b {
  font-size: 18px;
  color: var(--muted);
}

.risk-item.danger b {
  color: var(--brand);
}

.trend-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
  margin-top: 20px;
}

.chart {
  height: 300px;
}

.province-list {
  max-height: 300px;
  overflow: auto;
  padding-top: 6px;
}

.province-row {
  display: grid;
  grid-template-columns: 110px 1fr 70px;
  gap: 10px;
  align-items: center;
  padding: 5px 0;
  font-size: 12px;
}

.p-name {
  color: var(--ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.p-bar {
  height: 10px;
  background: #f1ece2;
}

.p-bar i {
  display: block;
  height: 100%;
  background: var(--brand);
}

.p-val {
  color: var(--muted);
  text-align: right;
}

.map-card {
  height: 520px;
  display: flex;
  flex-direction: column;
}

.map-body {
  flex: 1;
  min-height: 0;
}

/* 金融统计 */
.fin-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.fin-metric {
  background: var(--bg, #faf8f4);
  border-radius: 10px;
  padding: 12px 14px;
}

.fin-metric span {
  display: block;
  color: var(--muted);
  font-size: 12px;
  margin-bottom: 4px;
}

.fin-metric b {
  font-size: 22px;
  font-weight: 800;
  color: var(--brand);
}

.fin-body {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.fin-sub {
  font-size: 13px;
  font-weight: 700;
  margin-bottom: 10px;
}

.fin-bar-row {
  display: grid;
  grid-template-columns: 120px 1fr 120px;
  align-items: center;
  gap: 10px;
  padding: 5px 0;
  font-size: 12px;
}

.fin-bar-name {
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fin-bar {
  height: 10px;
  background: #f1ece2;
  border-radius: 999px;
  overflow: hidden;
}

.fin-bar i {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, var(--brand-accent, #f5a623), var(--brand));
  border-radius: 999px;
}

.fin-bar-gray i {
  background: var(--brand);
}

.fin-bar-val {
  color: var(--muted);
  text-align: right;
  white-space: nowrap;
}
</style>
