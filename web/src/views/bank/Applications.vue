<template>
  <div class="shell">
    <!-- 顶部深红工作台头 -->
    <header class="bk-header">
      <div class="bk-header-inner">
        <div class="bk-left">
          <Landmark :size="22" class="bk-logo-ico" />
          <div>
            <div class="bk-logo">融销通 · 银行信贷工作台</div>
            <div class="bk-sub">受理 · 尽调 · 审批 · 放款</div>
          </div>
        </div>
        <div class="bk-user">
          <span v-if="myBank" class="bk-product">{{ myBank.bankName }} · {{ myBank.productName }}</span>
          <span>{{ user?.realName }}</span>
          <el-button text class="bk-logout" @click="logout">退出</el-button>
        </div>
      </div>
    </header>

    <main class="page">
      <!-- 概览指标 -->
      <div class="bk-cards">
        <div class="bk-card"><div class="bk-label">待受理</div><div class="bk-num">{{ counts[0] || 0 }}</div></div>
        <div class="bk-card"><div class="bk-label">审批中</div><div class="bk-num">{{ counts[1] || 0 }}</div></div>
        <div class="bk-card"><div class="bk-label">待签约</div><div class="bk-num">{{ counts[2] || 0 }}</div></div>
        <div class="bk-card"><div class="bk-label">还款中</div><div class="bk-num">{{ counts[3] || 0 }}</div></div>
        <div class="bk-card"><div class="bk-label">逾期笔数</div><div class="bk-num" :class="{ 'bk-red': overdueCount > 0 }">{{ overdueCount }}</div></div>
        <div class="bk-card"><div class="bk-label">累计放款</div><div class="bk-num bk-money">{{ fmtWan(loanTotal) }}</div></div>
      </div>

      <!-- 状态筛选 + 搜索 -->
      <div class="bk-tabs">
        <el-radio-group v-model="status" @change="load">
          <el-radio-button :value="-1">全部</el-radio-button>
          <el-radio-button :value="0">待受理</el-radio-button>
          <el-radio-button :value="1">审批中</el-radio-button>
          <el-radio-button :value="2">待签约</el-radio-button>
          <el-radio-button :value="3">还款中</el-radio-button>
          <el-radio-button :value="4">已驳回</el-radio-button>
          <el-radio-button :value="5">已结清</el-radio-button>
          <el-radio-button :value="6">已取消</el-radio-button>
        </el-radio-group>
        <el-input v-model="keyword" class="bk-search" placeholder="搜索编号 / 申请人 / 手机号" clearable :prefix-icon="SearchIcon" />
      </div>

      <!-- 申请列表 -->
      <div class="card">
        <el-table :data="filteredList" size="large" v-loading="loading" @row-click="openDetail" class="bk-table">
          <el-table-column prop="finance_id" label="编号" width="80" />
          <el-table-column prop="own_name" label="申请人" width="100" />
          <el-table-column prop="product_name" label="产品" width="130" />
          <el-table-column label="金额" width="110">
            <template #default="{ row }">¥{{ fmtMoney(row.money) }}</template>
          </el-table-column>
          <el-table-column prop="rate" label="利率%" width="80" />
          <el-table-column prop="repayment" label="期限(月)" width="90" />
          <el-table-column prop="repay_method" label="还款方式" width="110" />
          <el-table-column prop="purpose" label="用途" min-width="120" />
          <el-table-column label="资质" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.level" type="success" effect="dark" size="small">{{ row.level }} 级</el-tag>
              <span v-else class="muted">未评定</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" effect="plain" size="small">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="还款进度" width="150">
            <template #default="{ row }">
              <template v-if="Number(row.total_terms) > 0">
                <span class="rp-text">{{ row.paid_terms }}/{{ row.total_terms }} 期</span>
                <el-tag v-if="Number(row.overdue_terms) > 0" type="danger" effect="dark" size="small" class="rp-tag">
                  逾期 {{ row.overdue_terms }} 期
                </el-tag>
              </template>
              <span v-else class="muted">—</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click.stop="openDetail(row)">详情</el-button>
              <el-button v-if="row.status === 0" size="small" type="primary" @click.stop="accept(row)">受理</el-button>
              <template v-if="row.status === 1">
                <el-button size="small" type="success" @click.stop="approve(row, true)">通过</el-button>
                <el-button size="small" type="danger" plain @click.stop="approve(row, false)">驳回</el-button>
              </template>
              <el-button v-if="row.status === 2 && row.sign_status === 1" size="small" type="warning" @click.stop="loan(row)">
                放款
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!loading && !filteredList.length" class="empty">暂无申请</div>
        <div class="muted tip">点击行查看尽调详情 · 审批操作仅银行端可执行</div>
      </div>
    </main>

    <!-- 尽调详情抽屉 -->
    <el-drawer v-model="detail.visible" size="640px" :title="'尽调详情 · 编号 ' + (detail.row?.finance_id || '')">
      <template v-if="detail.row">
        <div class="dt-section">
          <div class="dt-title"><UserRound :size="15" />农户经营档案（脱敏）</div>
          <div class="dt-grid">
            <div class="dt-item"><span>申请人</span><b>{{ detail.row.real_name || '—' }}</b></div>
            <div class="dt-item"><span>手机号</span><b>{{ maskPhone(detail.row.phone) }}</b></div>
            <div class="dt-item"><span>身份证</span><b>{{ maskId(detail.row.id_num) }}</b></div>
            <div class="dt-item"><span>产地</span><b>{{ detail.row.farmer_origin || '—' }}</b></div>
            <div class="dt-item"><span>资质等级</span>
              <b><el-tag v-if="detail.row.level" type="success" effect="dark" size="small">{{ detail.row.level }} 级 · {{ detail.row.level_score }} 分</el-tag>
              <span v-else>未评定</span></b>
            </div>
            <div class="dt-item"><span>土地面积</span><b>{{ detail.row.land_area ?? '—' }} 亩</b></div>
            <div class="dt-item"><span>年产值</span><b>{{ fmtMoney(detail.row.annual_output) }} 元</b></div>
            <div class="dt-item"><span>主营品类</span><b>{{ detail.row.crop_category || '—' }}</b></div>
            <div class="dt-item"><span>经营年限</span><b>{{ detail.row.years ?? '—' }} 年</b></div>
            <div class="dt-item"><span>农业保险</span><b>{{ detail.row.insurance === 1 ? '已投保' : '未投保' }}</b></div>
            <div class="dt-item"><span>固定资产</span><b>{{ detail.row.assets || '—' }}</b></div>
            <div class="dt-item"><span>负债</span><b>{{ fmtMoney(detail.row.debt) }} 元</b></div>
            <div class="dt-item"><span>负债率</span><b>{{ debtRatio(detail.row) }}</b></div>
          </div>
          <div class="muted dt-note"><ShieldCheck :size="13" style="vertical-align: -2px" /> 银行端仅展示汇总指标，身份证明文已脱敏</div>
        </div>

        <div class="dt-section">
          <div class="dt-title"><FileText :size="15" />借款信息</div>
          <div class="dt-grid">
            <div class="dt-item"><span>产品</span><b>{{ detail.row.bank_name }} · {{ detail.row.product_name }}</b></div>
            <div class="dt-item"><span>金额</span><b>¥{{ fmtMoney(detail.row.money) }}</b></div>
            <div class="dt-item"><span>利率</span><b>{{ detail.row.rate }}% 年化</b></div>
            <div class="dt-item"><span>期限</span><b>{{ detail.row.repayment }} 个月</b></div>
            <div class="dt-item"><span>还款方式</span><b>{{ detail.row.repay_method || '—' }}</b></div>
            <div class="dt-item"><span>用途</span><b>{{ detail.row.purpose || detail.row.remark || '—' }}</b></div>
            <div class="dt-item" v-if="detail.row.contract_no"><span>合同号</span><b>{{ detail.row.contract_no }}</b></div>
            <div class="dt-item" v-if="detail.row.status === 4"><span>驳回原因</span><b class="dt-red">{{ detail.row.remark }}</b></div>
          </div>
        </div>

        <div v-if="materialImgs.length" class="dt-section">
          <div class="dt-title"><FileText :size="15" />申请材料照片</div>
          <div v-for="g in materialImgs" :key="g.name" class="mat-sec">
            <div class="muted" style="margin-bottom: 6px">{{ g.name }}（{{ g.urls.length }} 张）</div>
            <div class="mat-sec-thumbs">
              <el-image v-for="(u, i) in g.urls" :key="u" :src="imgUrl(u)" fit="cover" class="mat-sec-thumb"
                        :preview-src-list="g.urls.map(imgUrl)" :initial-index="i" />
            </div>
          </div>
        </div>

        <div v-if="detail.plan.length" class="dt-section">
          <div class="dt-title"><Banknote :size="15" />还款计划（贷后管理）</div>
          <div class="plan-summary">
            <span>共 {{ detail.plan.length }} 期</span>
            <span>已还 <b>{{ paidCount }}</b> 期</span>
            <span>待收 <b>{{ unpaidCount }}</b> 期</span>
            <span v-if="overdueTerms > 0" class="plan-overdue">逾期 {{ overdueTerms }} 期，请尽快催收</span>
            <span class="plan-remain">剩余待收本息 <b>¥{{ fmtMoney(remainTotal) }}</b></span>
          </div>
          <el-table :data="detail.plan" size="small" class="plan-table">
            <el-table-column prop="termNo" label="期数" width="56" align="center" />
            <el-table-column prop="dueDate" label="应还日" width="100" align="center" />
            <el-table-column label="本金(元)" align="right">
              <template #default="{ row }">{{ fmtMoney(row.principal) }}</template>
            </el-table-column>
            <el-table-column label="利息(元)" align="right">
              <template #default="{ row }">{{ fmtMoney(row.interest) }}</template>
            </el-table-column>
            <el-table-column label="总额(元)" align="right">
              <template #default="{ row }"><b>{{ fmtMoney(row.total) }}</b></template>
            </el-table-column>
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="Number(row.status) === 1" type="success" effect="plain" size="small">已还</el-tag>
                <el-tag v-else-if="isOverdue(row)" type="danger" effect="dark" size="small">逾期</el-tag>
                <el-tag v-else type="warning" effect="plain" size="small">未还</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="实还时间" min-width="140">
              <template #default="{ row }">
                <span v-if="row.payTime" class="muted" style="font-size: 12px">{{ fmtTime(row.payTime) }}</span>
                <span v-else class="muted">—</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="dt-section">
          <div class="dt-title"><History :size="15" />流程时间线</div>
          <el-timeline v-if="detail.logs.length" style="padding-left: 4px">
            <el-timeline-item v-for="l in detail.logs" :key="l.logId" :timestamp="l.createTime"
                              :type="l.role === 'bank' ? 'primary' : l.role === 'farmer' ? 'success' : 'warning'">
              <div class="tl-action">{{ l.action }} <span class="tl-op">（{{ l.operator }}）</span></div>
              <div v-if="l.remark" class="tl-remark">{{ l.remark }}</div>
            </el-timeline-item>
          </el-timeline>
          <div v-else class="muted">暂无流程记录</div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../../api/bank'
import { Landmark, UserRound, FileText, History, ShieldCheck, Banknote, Search as SearchIcon } from 'lucide-vue-next'

const router = useRouter()
const list = ref([])
const all = ref([]) // 全量，用于统计
const banks = ref([])
const status = ref(-1)
const keyword = ref('')
const loading = ref(false)
const user = computed(() => JSON.parse(localStorage.getItem('bank_user') || 'null'))
const myBank = computed(() => banks.value.find((b) => b.bankId === user.value?.bankId))
const counts = ref({})
const detail = reactive({ visible: false, row: null, logs: [], plan: [] })

/* 关键词搜索：编号 / 申请人 / 手机号 */
const filteredList = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  if (!kw) return list.value
  return list.value.filter((r) =>
    String(r.finance_id).includes(kw) ||
    String(r.own_name || '').toLowerCase().includes(kw) ||
    String(r.real_name || '').toLowerCase().includes(kw) ||
    String(r.phone || '').includes(kw)
  )
})

/* 逾期笔数：存在逾期未还期的申请数 */
const overdueCount = computed(() =>
  all.value.filter((r) => Number(r.overdue_terms) > 0).length
)

/* 累计放款：还款中 + 已结清 */
const loanTotal = computed(() =>
  all.value.filter((r) => r.status === 3 || r.status === 5)
    .reduce((sum, r) => sum + Number(r.money || 0), 0)
)

/* 还款计划汇总 */
const paidCount = computed(() => detail.plan.filter((t) => Number(t.status) === 1).length)
const unpaidCount = computed(() => detail.plan.filter((t) => Number(t.status) === 0).length)
const overdueTerms = computed(() => detail.plan.filter((t) => isOverdue(t)).length)
const remainTotal = computed(() =>
  detail.plan.filter((t) => Number(t.status) === 0)
    .reduce((sum, t) => sum + Number(t.total || 0), 0)
)

function isOverdue(term) {
  if (Number(term.status) === 1 || !term.dueDate) return false
  return new Date(term.dueDate) < new Date(new Date().toDateString())
}

function fmtTime(v) {
  if (!v) return '—'
  return String(v).replace('T', ' ').slice(0, 16)
}

function fmtWan(v) {
  const n = Number(v || 0)
  return n >= 10000 ? (n / 10000).toLocaleString('zh-CN', { maximumFractionDigits: 1 }) + ' 万' : fmtMoney(n) + ' 元'
}

/* 申请材料照片：material_imgs 为 { 材料名: [url...] } 的 JSON 字符串 */
const baseUrl = import.meta.env.VITE_APP_Address || 'http://localhost:9090'

function imgUrl(url) {
  if (!url) return ''
  return url.startsWith('http') ? url : baseUrl + url
}

const materialImgs = computed(() => {
  const raw = detail.row?.material_imgs
  if (!raw) return []
  try {
    const obj = JSON.parse(raw)
    return Object.entries(obj)
      .map(([name, urls]) => ({ name, urls: Array.isArray(urls) ? urls.filter(Boolean) : [] }))
      .filter((g) => g.urls.length)
  } catch (e) {
    return []
  }
})

function statusText(s) {
  return ['已提交·待受理', '审批中', '待签约', '已放款·还款中', '已驳回', '已结清', '已取消'][s] || '未知'
}

function statusType(s) {
  return ['warning', 'primary', 'warning', 'success', 'danger', 'info', 'info'][s] || 'info'
}

function fmtMoney(v) {
  const n = Number(v || 0)
  return n.toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

function maskPhone(p) {
  if (!p) return '—'
  const s = String(p)
  return s.length === 11 ? s.slice(0, 3) + '****' + s.slice(7) : s.slice(0, 3) + '****'
}

function maskId(id) {
  if (!id) return '—'
  const s = String(id)
  return s.length > 8 ? s.slice(0, 4) + '******' + s.slice(-4) : '****'
}

function debtRatio(row) {
  const out = Number(row.annual_output || 0)
  const debt = Number(row.debt || 0)
  if (!out) return '—'
  return Math.round((debt / out) * 100) + '%'
}

async function load() {
  loading.value = true
  try {
    const params = {}
    if (status.value >= 0) params.status = status.value
    const res = await get('/api/bank/applications', params)
    list.value = res.data || []
    // 统计始终基于本行全量
    if (status.value === -1) {
      all.value = list.value
    } else {
      const full = await get('/api/bank/applications')
      all.value = full.data || []
    }
    const c = {}
    all.value.forEach((r) => { c[r.status] = (c[r.status] || 0) + 1 })
    counts.value = c
  } finally {
    loading.value = false
  }
}

async function openDetail(row) {
  detail.row = row
  detail.logs = []
  detail.plan = []
  detail.visible = true
  try {
    const res = await get('/api/finance/' + row.finance_id + '/logs')
    detail.logs = res.data || []
  } catch {
    detail.logs = []
  }
  // 放款后才存在还款计划
  if (Number(row.total_terms) > 0) {
    try {
      const res = await get('/api/bank/' + row.finance_id + '/plan')
      detail.plan = res.data || []
    } catch {
      detail.plan = []
    }
  }
}

async function accept(row) {
  await ElMessageBox.confirm(`受理编号 ${row.finance_id} 的申请（${row.own_name} · ¥${fmtMoney(row.money)}）？`, '受理申请')
  await post('/api/bank/accept', { financeId: row.finance_id })
  ElMessage.success('已受理，进入尽调审批')
  load()
}

async function approve(row, pass) {
  const { value } = await ElMessageBox.prompt(
    pass ? '审批意见（可空）' : '驳回原因（必填）',
    pass ? '审批通过' : '驳回申请',
    { inputPlaceholder: pass ? '如：等级 B 级，经营稳定，同意授信' : '请填写驳回原因' }
  )
  if (!pass && !String(value || '').trim()) {
    ElMessage.warning('驳回必须填写原因')
    return
  }
  await post('/api/bank/approve', { financeId: row.finance_id, pass, remark: value })
  ElMessage.success(pass ? '已通过，等待农户签约' : '已驳回')
  load()
}

async function loan(row) {
  await ElMessageBox.confirm(
    `确认放款 ¥${fmtMoney(row.money)} 至 ${row.real_name || row.own_name}？放款后自动生成 ${row.repayment} 期还款计划。`,
    '放款确认'
  )
  await post('/api/bank/loan', { financeId: row.finance_id })
  ElMessage.success('已放款，还款计划已生成')
  load()
}

function logout() {
  localStorage.removeItem('bank_token')
  localStorage.removeItem('bank_user')
  router.push('/login?role=bank')
}

onMounted(async () => {
  load()
  // 公开接口：显示本行产品名
  try {
    const res = await get('/api/finance/products')
    banks.value = res.data || []
  } catch {
    banks.value = []
  }
})
</script>

<style scoped>
.shell { min-height: 100vh; }

.bk-header {
  background: linear-gradient(120deg, #b01218, #c8161d);
  color: #fff;
}
.bk-header-inner {
  max-width: 1440px;
  margin: 0 auto;
  height: 76px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.bk-left { display: flex; align-items: center; gap: 12px; }
.bk-logo-ico { color: #ffd59e; }
.bk-logo { font-size: 18px; font-weight: 800; letter-spacing: 2px; }
.bk-sub { font-size: 11px; opacity: 0.8; letter-spacing: 3px; margin-top: 2px; }
.bk-user { display: flex; align-items: center; gap: 14px; font-size: 14px; }
.bk-product {
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.35);
  padding: 3px 10px;
  font-size: 12px;
}
.bk-logout { color: #fff; }

.page { max-width: 1440px; margin: 0 auto; padding: 20px 24px 40px; }

.bk-cards {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  margin-bottom: 18px;
}
.bk-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 16px 20px;
}
.bk-label { color: var(--muted); font-size: 13px; }
.bk-num {
  font-size: 30px;
  font-weight: 800;
  color: var(--brand);
  margin-top: 6px;
}
.bk-num.bk-red { color: #b01218; }
.bk-num.bk-money { font-size: 24px; line-height: 36px; }

.bk-tabs {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}
.bk-search { width: 260px; }

/* 还款进度列 */
.rp-text { font-size: 13px; font-weight: 600; color: var(--ink); }
.rp-tag { margin-left: 6px; }

/* 还款计划（贷后管理） */
.plan-summary {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-wrap: wrap;
  font-size: 13px;
  color: var(--muted);
  background: var(--bg, #faf8f4);
  border: 1px solid var(--line, #e5e2d9);
  padding: 10px 14px;
  margin-bottom: 10px;
}
.plan-summary b { color: var(--ink); }
.plan-overdue { color: #b01218; font-weight: 700; }
.plan-remain { margin-left: auto; }
.plan-remain b { color: var(--brand); }
.plan-table { width: 100%; }

.bk-table { cursor: pointer; }

.tip { font-size: 12px; padding: 10px 4px 0; }
.empty { padding: 40px 0; text-align: center; color: var(--muted); }
.muted { color: var(--muted); }

/* 抽屉 */
.dt-section { margin-bottom: 22px; }

/* 申请材料照片区块 */
.mat-sec { margin-bottom: 10px; }
.mat-sec-thumbs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.mat-sec-thumb {
  width: 92px;
  height: 69px;
  border: 1px solid var(--line, #e5e2d9);
  cursor: pointer;
}
.dt-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 12px;
  color: var(--ink);
}
.dt-title svg { color: var(--brand); }
.dt-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 18px;
}
.dt-item {
  background: var(--bg, #faf8f4);
  border-radius: 8px;
  padding: 10px 12px;
  font-size: 13px;
}
.dt-item span { display: block; color: var(--muted); font-size: 11px; margin-bottom: 4px; }
.dt-item b { font-weight: 600; color: var(--ink); word-break: break-all; }
.dt-red { color: var(--brand); }
.dt-note { font-size: 12px; margin-top: 10px; }

.tl-action { font-size: 13px; font-weight: 700; color: var(--ink); }
.tl-op { font-weight: 400; color: var(--muted); font-size: 12px; }
.tl-remark { font-size: 12px; color: #666; margin-top: 3px; line-height: 1.6; }
</style>
