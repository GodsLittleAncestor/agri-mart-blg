<template>
  <div class="page">
    <h2 class="section-title">助农金融</h2>
    <div class="fin-head">
      <el-alert type="info" :closable="false"
                title="平台只做助贷：提供获客、资质评估与贷后协助，资金由银行发放，平台不放贷、不吸存。" />
      <el-button type="primary" class="btn-brand" plain @click="router.push('/qualification')">
        资质中心 · 等级评定
      </el-button>
    </div>

    <!-- 1.1 授信概览（登录后） -->
    <template v-if="loggedIn && summary">
      <div v-if="summary.qualified" class="card credit-banner">
        <div class="lv-badge" :class="'lv-' + String(summary.level || '').toLowerCase()">{{ summary.level }}</div>
        <div class="credit-main">
          <div class="credit-title">
            <BadgeCheck :size="16" style="color: var(--brand)" />
            资质等级 {{ summary.level }} 级 · 授信概览
          </div>
          <div class="credit-nums">
            <div class="cnum">
              <span class="clabel">可贷上限</span>
              <span class="cval"><b>{{ moneyWan(summary.limit) }}</b> 万元</span>
            </div>
            <div class="cnum">
              <span class="clabel">在途借款</span>
              <span class="cval cval-debt"><b>{{ moneyWan(summary.activeDebt || 0) }}</b> 万元</span>
            </div>
            <div class="cnum">
              <span class="clabel">剩余可贷</span>
              <span class="cval cval-avail"><b>{{ moneyWan(summary.available || 0) }}</b> 万元</span>
            </div>
            <div class="cnum">
              <span class="clabel">利率折扣</span>
              <span class="cval">{{ rateFactorText(summary.rateFactor) }}</span>
            </div>
            <div class="cnum">
              <span class="clabel">符合资质产品</span>
              <span class="cval">{{ (summary.banks || []).length }} 款</span>
            </div>
          </div>
        </div>
        <div class="credit-tip">
          <Info :size="14" />
          利率以银行最终审批为准
        </div>
      </div>
      <div v-else class="credit-warn">
        <AlertTriangle :size="18" class="warn-ico" />
        <span class="warn-text">{{ summary.message }}</span>
        <el-button size="small" type="primary" class="btn-brand" @click="router.push('/qualification')">
          去资质中心评定等级
        </el-button>
      </div>
    </template>

    <!-- 1.2 产品列表（公开） -->
    <h2 class="section-title" style="margin-top: 32px">贷款产品</h2>
    <div class="muted prod-tip">利率额度参照各行公开产品页，课程演示数据，实际以银行审批为准</div>
    <div class="grid">
      <div v-for="b in products" :key="b.bankId" class="prod card">
        <div v-if="qualifiedBankIds.has(b.bankId)" class="match-flag">
          <BadgeCheck :size="12" />符合资质
        </div>
        <div class="prod-head">
          <Landmark :size="18" class="prod-ico" />
          <span class="prod-bank">{{ b.bankName }}</span>
          <span class="tag-soft">{{ b.productName }}</span>
        </div>
        <div class="prod-intro muted">{{ b.introduce }}</div>
        <div class="prod-meta">
          <div>
            <span class="big-price">{{ b.rate }}</span><span class="pct">%</span><span class="muted">起年化</span>
          </div>
          <div class="prod-limit">最高 <b>{{ moneyWan(b.money) }}</b> 万</div>
        </div>
        <div class="prod-tags">
          <el-tag size="small" effect="plain">{{ b.guarantee || '信用' }}</el-tag>
          <el-tag size="small" type="warning" effect="plain">{{ b.minLevel }} 级起</el-tag>
        </div>
        <div class="prod-terms muted">期限 {{ termText(b) }}</div>
        <div class="prod-cond muted" :title="b.applyCondition">{{ b.applyCondition }}</div>
        <el-button type="primary"
                   :class="loggedIn && !summary?.qualified ? 'btn-lock' : 'btn-brand'"
                   @click="apply(b)">立即申请</el-button>
      </div>
    </div>
    <div v-if="!products.length" class="empty">暂无贷款产品</div>

    <!-- 1.4 我的申请（登录后） -->
    <template v-if="loggedIn">
      <h2 class="section-title" style="margin-top: 36px">我的申请</h2>
      <template v-if="mine.length">
        <div v-for="row in mine" :key="row.finance_id" class="app-card card">
          <div class="app-head">
            <div class="app-title">
              <Landmark :size="16" class="prod-ico" />
              <span class="app-name">{{ row.bank_name }}</span>
              <span class="tag-soft">{{ row.product_name || '贷款产品' }}</span>
            </div>
            <el-tag :type="statusType(row.status)" effect="plain">{{ statusText(row.status) }}</el-tag>
          </div>
          <div class="app-grid">
            <div class="ai"><span>借款金额</span><b>{{ moneyText(row.money) }}</b></div>
            <div class="ai"><span>年化利率</span><b>{{ row.rate }}%</b></div>
            <div class="ai"><span>借款期限</span><b>{{ row.repayment }} 期</b></div>
            <div class="ai"><span>还款方式</span><b>{{ row.repay_method || '—' }}</b></div>
            <div class="ai"><span>借款用途</span><b>{{ row.purpose || '—' }}</b></div>
            <div class="ai"><span>资质等级</span><b>{{ row.level_snapshot ? row.level_snapshot + ' 级' : '—' }}</b></div>
          </div>
          <div v-if="row.contract_no" class="app-extra muted">
            合同号 {{ row.contract_no }}<template v-if="row.sign_time"> · 签约时间 {{ fmtTime(row.sign_time) }}</template>
          </div>
          <div v-if="row.loan_time" class="app-extra muted">放款时间 {{ fmtTime(row.loan_time) }}</div>
          <div v-if="Number(row.status) === 4 && row.remark" class="app-extra app-reject">驳回原因：{{ row.remark }}</div>
          <div class="app-foot">
            <span class="muted">提交于 {{ fmtTime(row.create_time) }}</span>
            <div class="app-actions">
              <el-button v-if="Number(row.status) === 0" size="small" @click="cancelApply(row)">撤回</el-button>
              <el-button v-if="Number(row.status) === 2 && Number(row.sign_status) === 0"
                         size="small" type="primary" class="btn-brand" @click="signApply(row)">签约确认</el-button>
              <el-button v-if="Number(row.status) === 3"
                         size="small" type="primary" class="btn-brand" plain @click="openPlan(row)">还款计划</el-button>
              <el-button size="small" text bg @click="toggleLogs(row)">
                流程时间线
                <ChevronDown :size="14" class="chev" :class="{ open: logsOpen[row.finance_id] }" />
              </el-button>
            </div>
          </div>
          <div v-if="logsOpen[row.finance_id]" class="app-logs">
            <el-timeline v-if="logsCache[row.finance_id] && logsCache[row.finance_id].length">
              <el-timeline-item v-for="lg in logsCache[row.finance_id]" :key="lg.logId"
                                :timestamp="fmtTime(lg.createTime)" placement="top"
                                :color="lg.role === 'bank' ? 'var(--brand)' : 'var(--brand-accent)'">
                <div class="log-line">
                  <b>{{ lg.action }}</b>
                  <span class="muted">{{ roleText(lg.role) }} · {{ lg.operator }}</span>
                </div>
                <div v-if="lg.remark" class="muted log-remark">{{ lg.remark }}</div>
              </el-timeline-item>
            </el-timeline>
            <div v-else class="muted" style="padding: 6px 0">暂无流程记录</div>
          </div>
        </div>
      </template>
      <div v-else class="empty">还没有申请记录</div>
    </template>

    <!-- 1.3 五步申请向导 -->
    <el-dialog v-model="wizardVisible" width="720px" :close-on-click-modal="false"
               :title="`贷款申请 · ${currentBank?.bankName || ''} ${currentBank?.productName || ''}`">
      <el-steps :active="step" align-center class="wz-steps">
        <el-step title="实名信息" />
        <el-step title="借款信息" />
        <el-step title="紧急联系人" />
        <el-step title="材料确认" />
        <el-step title="确认提交" />
      </el-steps>

      <div v-if="step === 0" class="wz">
        <el-form label-width="90px">
          <el-form-item label="真实姓名" required>
            <el-input v-model="form.realName" placeholder="与身份证一致的姓名" maxlength="20" />
          </el-form-item>
          <el-form-item label="身份证号" required>
            <el-input v-model="form.idNum" placeholder="18 位身份证号码" maxlength="18" />
          </el-form-item>
          <el-form-item label="手机号" required>
            <div class="sms-row">
              <el-input v-model="form.phone" placeholder="常用手机号" maxlength="11" />
              <el-button :disabled="smsCountdown > 0" @click="sendSms">
                {{ smsCountdown > 0 ? smsCountdown + 's 后重发' : '获取验证码' }}
              </el-button>
            </div>
            <div v-if="smsVerified" class="sms-ok">
              <ShieldCheck :size="13" /> 短信验证已通过
            </div>
          </el-form-item>
        </el-form>
      </div>

      <div v-else-if="step === 1" class="wz">
        <el-form label-width="90px">
          <el-form-item label="借款金额" required>
            <el-input-number v-model="form.money" :min="1000" :max="moneyMax" :step="1000" :precision="0"
                             controls-position="right" style="width: 200px" placeholder="借款金额" />
            <span class="muted wz-hint">元 · 等级上限 {{ moneyWan(moneyMax) }} 万</span>
          </el-form-item>
          <el-form-item label="借款期限" required>
            <el-select v-model="form.repayment" style="width: 200px" placeholder="选择期限">
              <el-option v-for="t in termList" :key="t" :label="t + ' 期'" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="借款用途" required>
            <el-select v-model="form.purpose" style="width: 260px" placeholder="请选择用途">
              <el-option v-for="p in PURPOSES" :key="p" :label="p" :value="p" />
            </el-select>
          </el-form-item>
          <el-form-item label="还款方式" required>
            <el-radio-group v-model="form.repayMethod">
              <el-radio value="等额本息">等额本息</el-radio>
              <el-radio value="按期付息到期还本">按期付息到期还本</el-radio>
            </el-radio-group>
            <div class="muted wz-tip">
              等额本息：每期还款金额固定，同时归还本金与利息；按期付息到期还本：每期仅支付利息，最后一期一次性归还全部本金。
            </div>
          </el-form-item>
        </el-form>
      </div>

      <div v-else-if="step === 2" class="wz">
        <el-form label-width="90px">
          <el-form-item label="联系人 1" required>
            <div class="contact-row">
              <el-input v-model="form.combinationName1" placeholder="姓名" maxlength="20" />
              <el-input v-model="form.combinationPhone1" placeholder="手机号" maxlength="11" />
            </div>
          </el-form-item>
          <el-form-item label="联系人 2">
            <div class="contact-row">
              <el-input v-model="form.combinationName2" placeholder="姓名（选填）" maxlength="20" />
              <el-input v-model="form.combinationPhone2" placeholder="手机号（选填）" maxlength="11" />
            </div>
          </el-form-item>
          <div class="muted wz-tip" style="margin-left: 90px">
            紧急联系人仅用于贷后联络与风险提醒，不会向对方披露您的借款信息
          </div>
        </el-form>
      </div>

      <div v-else-if="step === 3" class="wz">
        <div class="muted" style="margin-bottom: 12px">请确认已备齐以下申请材料，勾选并上传对应材料照片后才能进入下一步：</div>
        <div class="mat-group">
          <div v-for="m in MATERIALS" :key="m" class="mat-block">
            <el-checkbox :model-value="form.materials.includes(m)"
                         @update:model-value="toggleMaterial(m, $event)">
              <FileText :size="14" class="mat-ico" />{{ m }}
            </el-checkbox>
            <!-- 勾选材料后显示对应照片上传区 -->
            <div v-if="form.materials.includes(m)" class="mat-uploads">
              <div v-for="(img, i) in materialImgs[m]" :key="img" class="mat-thumb-item">
                <el-image :src="imgUrl(img)" fit="cover" :preview-src-list="materialImgs[m].map(imgUrl)"
                          :initial-index="i" style="width: 100%; height: 100%" />
                <span class="mat-thumb-del" @click="removeMaterialImg(m, i)">×</span>
              </div>
              <el-upload v-if="(materialImgs[m] || []).length < 3" :action="uploadUrl" :headers="uploadHeaders"
                         :show-file-list="false" accept="image/*" :before-upload="beforeImgUpload"
                         :on-success="(res) => onImgUploaded(res, m)" class="mat-thumb-add">
                <div class="mat-add-cta"><Plus :size="18" /><span>上传</span></div>
              </el-upload>
              <span v-if="!(materialImgs[m] || []).length" class="mat-empty-hint">请上传{{ m }}照片（1~3 张）</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="wz">
        <el-descriptions :column="2" border class="sum-desc">
          <el-descriptions-item label="贷款产品" :span="2">
            {{ currentBank?.bankName }} · {{ currentBank?.productName }}
          </el-descriptions-item>
          <el-descriptions-item label="借款金额">{{ moneyText(form.money) }}</el-descriptions-item>
          <el-descriptions-item label="借款期限">{{ form.repayment }} 期</el-descriptions-item>
          <el-descriptions-item label="参考年化利率">{{ estRate }}%（{{ rateFactorText(summary?.rateFactor) }}，以银行最终审批为准）</el-descriptions-item>
          <el-descriptions-item label="还款方式">{{ form.repayMethod }}</el-descriptions-item>
          <el-descriptions-item label="借款用途">{{ form.purpose }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ form.realName }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ form.idNum }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ form.phone }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系人 1">{{ form.combinationName1 }} {{ form.combinationPhone1 }}</el-descriptions-item>
          <el-descriptions-item label="紧急联系人 2">{{ contact2Text }}</el-descriptions-item>
          <el-descriptions-item label="申请材料" :span="2">
            {{ form.materials.map((m) => `${m}（${(materialImgs[m] || []).length} 张）`).join('、') }}
          </el-descriptions-item>
        </el-descriptions>
        <div class="agree-box">
          <el-checkbox v-model="form.agreeCredit">我已阅读并同意《个人征信授权书》，授权银行查询个人信用记录</el-checkbox>
          <el-checkbox v-model="form.agreeContract">我已阅读并同意《借款合同（示范文本）》</el-checkbox>
        </div>
      </div>

      <template #footer>
        <el-button v-if="step > 0" @click="step--">上一步</el-button>
        <el-button v-if="step < 4" type="primary" class="btn-brand" @click="next">下一步</el-button>
        <el-button v-else type="primary" class="btn-brand" :loading="submitting" @click="submit">同意并提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 还款计划抽屉 -->
    <el-drawer v-model="planVisible" size="760px" :title="`还款计划 · ${planRow?.product_name || ''}`">
      <div v-loading="planLoading" class="drawer-body">
        <el-table :data="planRows">
          <el-table-column prop="termNo" label="期数" width="60" align="center" />
          <el-table-column prop="dueDate" label="应还日" width="110" align="center" />
          <el-table-column label="本金(元)" align="right">
            <template #default="{ row }">{{ num2(row.principal) }}</template>
          </el-table-column>
          <el-table-column label="利息(元)" align="right">
            <template #default="{ row }">{{ num2(row.interest) }}</template>
          </el-table-column>
          <el-table-column label="总额(元)" align="right">
            <template #default="{ row }"><b class="tot">{{ num2(row.total) }}</b></template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="Number(row.status) === 1 ? 'success' : 'warning'" effect="plain" size="small">
                {{ Number(row.status) === 1 ? '已还' : '未还' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="110" align="center">
            <template #default="{ row }">
              <el-button v-if="Number(row.status) === 0" size="small" type="primary" class="btn-brand" plain
                         @click="repayTerm(row)">还款</el-button>
              <span v-else class="muted" style="font-size: 12px">{{ fmtTime(row.payTime) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <div class="drawer-foot">
          <span class="muted">共 {{ planRows.length }} 期 · 未还 {{ unpaidCount }} 期</span>
          <el-button type="primary" class="btn-brand" :disabled="unpaidCount === 0" @click="repayAll">一键结清</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../api'
import { AlertTriangle, BadgeCheck, ChevronDown, FileText, Info, Landmark, Plus, ShieldCheck } from 'lucide-vue-next'

const router = useRouter()
const loggedIn = !!localStorage.getItem('token')

const products = ref([])
const summary = ref(null)
const mine = ref([])

/* 状态机文案（全站统一） */
const STATUS = {
  0: { text: '已提交·待受理', type: 'warning' },
  1: { text: '审批中', type: 'primary' },
  2: { text: '待签约', type: 'warning' },
  3: { text: '已放款·还款中', type: 'success' },
  4: { text: '已驳回', type: 'danger' },
  5: { text: '已结清', type: 'info' },
  6: { text: '已取消', type: 'info' }
}
const PURPOSES = ['春耕备耕', '购置农机', '扩大种养殖', '收购农产品', '其他']
const MATERIALS = ['身份证复印件', '土地承包合同或营业执照', '农业保险保单（如适用）']

/* 申请材料照片：每类材料 1~3 张，materialImgs 形如 { 材料名: [url, ...] } */
const baseUrl = import.meta.env.VITE_APP_Address || 'http://localhost:9090'
const uploadUrl = baseUrl + '/api/upload'
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + (localStorage.getItem('token') || '') }))
const materialImgs = reactive({})

function imgUrl(url) {
  if (!url) return ''
  return url.startsWith('http') ? url : baseUrl + url
}

function toggleMaterial(m, checked) {
  if (checked) {
    if (!form.materials.includes(m)) form.materials.push(m)
    if (!materialImgs[m]) materialImgs[m] = []
  } else {
    const i = form.materials.indexOf(m)
    if (i > -1) form.materials.splice(i, 1)
  }
}

function beforeImgUpload(file) {
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('单张图片不能超过 5MB')
    return false
  }
  return true
}

function onImgUploaded(res, m) {
  if (res.code === 200) {
    if (!materialImgs[m]) materialImgs[m] = []
    if (materialImgs[m].length >= 3) {
      ElMessage.warning('每类材料最多上传 3 张')
      return
    }
    materialImgs[m].push(res.data)
    ElMessage.success('材料照片已上传')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

function removeMaterialImg(m, i) {
  materialImgs[m].splice(i, 1)
}

function statusText(s) { return STATUS[Number(s)]?.text || '未知' }
function statusType(s) { return STATUS[Number(s)]?.type || 'info' }
function moneyWan(v) {
  const n = Number(v || 0)
  return n >= 10000 ? (n / 10000).toFixed(0) : String(n)
}
function moneyText(v) { return Number(v || 0).toLocaleString('zh-CN') + ' 元' }
function num2(v) { return Number(v || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }
function fmtTime(t) { return t ? String(t).replace('T', ' ').slice(0, 16) : '—' }
function rateFactorText(f) {
  const n = Number(f)
  if (n && n < 1) return '基准下浮 ' + Math.round((1 - n) * 100) + '%'
  if (n && n > 1) return '基准上浮 ' + Math.round((n - 1) * 100) + '%'
  return '基准利率'
}
function roleText(r) { return { farmer: '农户', bank: '银行', admin: '平台' }[r] || r || '' }
function termText(b) {
  const arr = String(b.termOptions || '').split(',').map((s) => s.trim()).filter(Boolean)
  return (arr.length ? arr : [b.repayment]).join('/') + ' 期'
}

const qualifiedBankIds = computed(() => new Set((summary.value?.banks || []).map((b) => b.bankId)))

/* ============ 五步申请向导 ============ */
const wizardVisible = ref(false)
const step = ref(0)
const currentBank = ref(null)
const submitting = ref(false)
const smsVerified = ref(false)
const smsCountdown = ref(0)
let smsTimer = null

const form = reactive({
  realName: '', idNum: '', phone: '',
  money: null, repayment: null, purpose: '', repayMethod: '等额本息',
  materials: [], agreeCredit: false, agreeContract: false,
  combinationName1: '', combinationPhone1: '', combinationName2: '', combinationPhone2: ''
})

const termList = computed(() => {
  const b = currentBank.value
  if (!b) return []
  const arr = String(b.termOptions || '').split(',').map((s) => Number(s.trim())).filter((n) => n > 0)
  return arr.length ? arr : [b.repayment].filter((n) => n > 0)
})
const moneyMax = computed(() => {
  if (!currentBank.value) return 0
  return Math.min(Number(summary.value?.available ?? summary.value?.limit ?? 0), Number(currentBank.value.money || 0))
})
const estRate = computed(() => {
  if (!currentBank.value) return '—'
  return (Number(currentBank.value.rate) * Number(summary.value?.rateFactor || 1)).toFixed(2)
})
const contact2Text = computed(() =>
  form.combinationName2 || form.combinationPhone2
    ? `${form.combinationName2 || '—'} ${form.combinationPhone2}`.trim()
    : '—'
)

function apply(b) {
  if (!loggedIn) {
    router.push('/login')
    return
  }
  if (!summary.value?.qualified) {
    ElMessage.warning(summary.value?.message || '请先到资质中心完成资质等级评定')
    return
  }
  openWizard(b)
}

function openWizard(b) {
  currentBank.value = b
  step.value = 0
  Object.assign(form, {
    realName: summary.value?.profile?.realName || '',
    idNum: '',
    phone: summary.value?.profile?.phone || '',
    money: null, repayment: null, purpose: '', repayMethod: '等额本息',
    materials: [], agreeCredit: false, agreeContract: false,
    combinationName1: '', combinationPhone1: '', combinationName2: '', combinationPhone2: ''
  })
  Object.keys(materialImgs).forEach((k) => delete materialImgs[k])
  form.repayment = termList.value[0] || null
  smsVerified.value = false
  wizardVisible.value = true
}

function sendSms() {
  if (smsCountdown.value > 0) return
  if (!/^1\d{10}$/.test(form.phone.trim())) {
    ElMessage.warning('请先填写正确的手机号')
    return
  }
  smsVerified.value = true
  ElMessage.success('验证码已发送（演示环境默认验证通过）')
  smsCountdown.value = 60
  clearInterval(smsTimer)
  smsTimer = setInterval(() => {
    smsCountdown.value--
    if (smsCountdown.value <= 0) clearInterval(smsTimer)
  }, 1000)
}

function next() {
  if (step.value === 0) {
    if (!form.realName.trim()) return ElMessage.warning('请填写真实姓名')
    if (!/^\d{17}[\dXx]$/.test(form.idNum.trim())) return ElMessage.warning('请填写 18 位身份证号')
    if (!/^1\d{10}$/.test(form.phone.trim())) return ElMessage.warning('请填写正确的手机号')
    if (!smsVerified.value) return ElMessage.warning('请先点击「获取验证码」完成短信验证')
  } else if (step.value === 1) {
    if (!form.money || form.money <= 0) return ElMessage.warning('请填写借款金额')
    if (form.money > moneyMax.value) return ElMessage.warning('借款金额不能超过等级可贷上限')
    if (!form.repayment) return ElMessage.warning('请选择借款期限')
    if (!form.purpose) return ElMessage.warning('请选择借款用途')
  } else if (step.value === 2) {
    if (!form.combinationName1.trim()) return ElMessage.warning('请填写紧急联系人 1 的姓名')
    if (!/^1\d{10}$/.test(form.combinationPhone1.trim())) return ElMessage.warning('请填写紧急联系人 1 的手机号')
    if (form.combinationName2.trim() || form.combinationPhone2.trim()) {
      if (!form.combinationName2.trim()) return ElMessage.warning('请填写紧急联系人 2 的姓名')
      if (!/^1\d{10}$/.test(form.combinationPhone2.trim())) return ElMessage.warning('请填写紧急联系人 2 的手机号')
    }
  } else if (step.value === 3) {
    if (form.materials.length < MATERIALS.length) return ElMessage.warning('请确认已备齐全部申请材料')
    for (const m of form.materials) {
      if (!form.materials.includes(m)) continue
      if (!(materialImgs[m] || []).length) return ElMessage.warning(`请上传「${m}」的照片`)
    }
  }
  step.value++
}

async function submit() {
  if (!form.agreeCredit) return ElMessage.warning('请勾选同意《个人征信授权书》')
  if (!form.agreeContract) return ElMessage.warning('请勾选同意《借款合同（示范文本）》')
  submitting.value = true
  try {
    const res = await post('/api/finance/apply', {
      bankId: currentBank.value.bankId,
      realName: form.realName.trim(),
      idNum: form.idNum.trim(),
      phone: form.phone.trim(),
      money: form.money,
      repayment: form.repayment,
      purpose: form.purpose,
      repayMethod: form.repayMethod,
      fileInfo: form.materials.join('、'),
      materialImgs: JSON.stringify(
        Object.fromEntries(form.materials.map((m) => [m, materialImgs[m] || []]))
      ),
      combinationName1: form.combinationName1.trim(),
      combinationPhone1: form.combinationPhone1.trim(),
      combinationName2: form.combinationName2.trim(),
      combinationPhone2: form.combinationPhone2.trim()
    })
    ElMessage.success(res.message || '申请已提交，等待银行受理')
    wizardVisible.value = false
    loadMine()
  } catch (e) {
    /* 失败文案由 api 层统一弹出 */
  } finally {
    submitting.value = false
  }
}

onUnmounted(() => clearInterval(smsTimer))

/* ============ 我的申请：时间线 / 撤回 / 签约 ============ */
const logsOpen = reactive({})
const logsCache = reactive({})

async function toggleLogs(row) {
  const id = row.finance_id
  if (logsOpen[id]) {
    logsOpen[id] = false
    return
  }
  if (!logsCache[id]) {
    try {
      const res = await get(`/api/finance/${id}/logs`)
      logsCache[id] = res.data || []
    } catch (e) {
      logsCache[id] = []
    }
  }
  logsOpen[id] = true
}

async function cancelApply(row) {
  try {
    await ElMessageBox.confirm('撤回后本次申请将终止，确认撤回吗？', '撤回申请',
      { confirmButtonText: '确认撤回', cancelButtonText: '取消', type: 'warning' })
  } catch (e) { return }
  try {
    await post('/api/finance/cancel', { financeId: row.finance_id })
    ElMessage.success('已撤回')
    loadMine()
  } catch (e) { /* api 已提示 */ }
}

async function signApply(row) {
  try {
    await ElMessageBox.confirm(
      `模拟合同摘要 —— 借款金额：${moneyText(row.money)}；年化利率：${row.rate}%；期限：${row.repayment} 期；还款方式：${row.repay_method}。确认签署《个人征信授权书》与《借款合同（示范文本）》？`,
      '签约确认',
      { confirmButtonText: '确认签约', cancelButtonText: '再考虑一下', type: 'warning' }
    )
  } catch (e) { return }
  try {
    await post('/api/finance/sign', { financeId: row.finance_id })
    ElMessage.success('签约成功，等待银行放款')
    loadMine()
  } catch (e) { /* api 已提示 */ }
}

/* ============ 还款计划抽屉 ============ */
const planVisible = ref(false)
const planLoading = ref(false)
const planRow = ref(null)
const planRows = ref([])

const unpaidCount = computed(() => planRows.value.filter((r) => Number(r.status) === 0).length)

async function openPlan(row) {
  planRow.value = row
  planVisible.value = true
  await loadPlan(row)
}

async function loadPlan(row) {
  planLoading.value = true
  try {
    const res = await get(`/api/finance/${row.finance_id}/plan`)
    planRows.value = res.data || []
  } catch (e) {
    planRows.value = []
  } finally {
    planLoading.value = false
  }
}

async function repayTerm(r) {
  try {
    await post('/api/finance/repay', { financeId: planRow.value.finance_id, repaymentId: r.id })
    ElMessage.success('还款成功')
    await loadPlan(planRow.value)
    loadMine()
  } catch (e) { /* api 已提示 */ }
}

async function repayAll() {
  try {
    await ElMessageBox.confirm('将一次性结清全部未还期数，确认继续吗？', '一键结清',
      { confirmButtonText: '确认结清', cancelButtonText: '取消', type: 'warning' })
  } catch (e) { return }
  try {
    await post('/api/finance/repay', { financeId: planRow.value.finance_id })
    ElMessage.success('已结清全部剩余期数')
    await loadPlan(planRow.value)
    loadMine()
  } catch (e) { /* api 已提示 */ }
}

/* ============ 数据加载 ============ */
async function load() {
  try {
    const p = await get('/api/finance/products')
    products.value = p.data || []
  } catch (e) {
    products.value = []
  }
  if (loggedIn) {
    try {
      const s = await get('/api/finance/credit-summary')
      summary.value = s.data || null
    } catch (e) {
      summary.value = null
    }
    loadMine()
  }
}

async function loadMine() {
  if (!loggedIn) return
  try {
    const m = await get('/api/finance/my')
    mine.value = m.data || []
  } catch (e) {
    mine.value = []
  }
}

onMounted(load)
</script>

<style scoped>
.fin-head {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  margin-bottom: 20px;
}

.fin-head .el-alert { flex: 1; }

/* 品牌红按钮 */
.btn-brand {
  --el-button-bg-color: var(--brand);
  --el-button-border-color: var(--brand);
  --el-button-hover-bg-color: #e0434a;
  --el-button-hover-border-color: #e0434a;
  --el-button-active-bg-color: #a91218;
  --el-button-active-border-color: #a91218;
}
.btn-brand.is-plain {
  --el-button-bg-color: #fff;
  --el-button-text-color: var(--brand);
  --el-button-border-color: var(--brand);
  --el-button-hover-text-color: #fff;
  --el-button-hover-bg-color: var(--brand);
  --el-button-hover-border-color: var(--brand);
  --el-button-active-text-color: #fff;
}
.btn-lock {
  --el-button-bg-color: #f5f5f5;
  --el-button-border-color: var(--line);
  --el-button-text-color: #b3b3b3;
  --el-button-hover-bg-color: #f5f5f5;
  --el-button-hover-border-color: var(--line);
  --el-button-hover-text-color: #b3b3b3;
  --el-button-active-bg-color: #f5f5f5;
  --el-button-active-border-color: var(--line);
  --el-button-active-text-color: #b3b3b3;
  cursor: not-allowed;
}

/* 授信概览横幅 */
.credit-banner {
  display: flex;
  align-items: center;
  gap: 22px;
  background: linear-gradient(135deg, #fff 0%, var(--brand-light) 100%);
  margin-bottom: 20px;
}
.lv-badge {
  width: 74px;
  height: 74px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34px;
  font-weight: 800;
  color: #fff;
  flex-shrink: 0;
}
.lv-a { background: linear-gradient(135deg, #10b981, #34d399); }
.lv-b { background: linear-gradient(135deg, var(--brand-accent), #f7c948); }
.lv-c { background: linear-gradient(135deg, #6366f1, #818cf8); }
.lv-d { background: linear-gradient(135deg, #9ca3af, #d1d5db); }
.credit-main { flex: 1; min-width: 0; }
.credit-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 12px;
}
.credit-nums { display: flex; gap: 44px; flex-wrap: wrap; }
.clabel {
  display: block;
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 4px;
}
.cval { font-size: 14px; font-weight: 600; }
.cval-debt b { color: #d97706 !important; }
.cval-avail b { color: #16a34a !important; }
.cval b {
  font-size: 26px;
  font-weight: 800;
  color: var(--brand);
  margin-right: 2px;
}
.credit-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
  flex-shrink: 0;
}
.credit-warn {
  display: flex;
  align-items: center;
  gap: 12px;
  background: var(--brand-light);
  border: 1px solid #f2c3c6;
  border-radius: 12px;
  padding: 14px 18px;
  margin-bottom: 20px;
}
.credit-warn .el-button { margin-left: auto; flex-shrink: 0; }
.warn-ico { color: var(--brand); flex-shrink: 0; }
.warn-text { color: var(--brand); font-size: 14px; }

/* 产品列表 */
.prod-tip { margin-bottom: 14px; }
.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}
.prod { position: relative; display: flex; flex-direction: column; }
.match-flag {
  position: absolute;
  top: -10px;
  right: 14px;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, var(--brand-accent), #f7c948);
  color: #fff;
  font-size: 12px;
  border-radius: 999px;
  padding: 3px 12px;
}
.prod-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.prod-ico { color: var(--brand); flex-shrink: 0; }
.prod-bank {
  font-size: 17px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.prod-head .tag-soft { flex-shrink: 0; margin-left: auto; }
.prod-intro {
  line-height: 1.7;
  min-height: 44px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.prod-meta {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin: 12px 0 10px;
}
.big-price {
  font-size: 28px;
  font-weight: 800;
  color: var(--brand);
}
.pct {
  font-size: 15px;
  font-weight: 700;
  color: var(--brand);
  margin: 0 4px 0 2px;
}
.prod-limit { font-size: 13px; color: var(--muted); }
.prod-limit b { color: var(--brand); font-size: 15px; font-weight: 700; }
.prod-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.prod-terms { margin-bottom: 8px; }
.prod-cond {
  font-size: 12px;
  line-height: 1.6;
  min-height: 38px;
  border-top: 1px dashed var(--line);
  padding-top: 8px;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.prod .el-button { margin-top: auto; width: 100%; }

/* 我的申请 */
.app-card { margin-bottom: 16px; }
.app-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.app-title { display: flex; align-items: center; gap: 8px; min-width: 0; }
.app-name {
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.app-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  margin-bottom: 12px;
}
.ai span {
  display: block;
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 3px;
}
.ai b { font-size: 14px; font-weight: 600; }
.app-extra { font-size: 13px; margin-bottom: 4px; }
.app-reject { color: var(--brand); }
.app-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  border-top: 1px solid var(--line);
  padding-top: 12px;
}
.app-actions { display: flex; align-items: center; gap: 8px; }
.chev { transition: transform 0.2s; }
.chev.open { transform: rotate(180deg); }
.app-logs {
  border-top: 1px dashed var(--line);
  margin-top: 12px;
  padding-top: 14px;
}
.log-line {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}
.log-line b { font-size: 14px; }
.log-remark { margin-top: 2px; line-height: 1.6; }

/* 五步向导 */
.wz-steps { --el-color-primary: var(--brand); margin-bottom: 24px; }
.wz { --el-color-primary: var(--brand); }
.sms-row { display: flex; gap: 10px; width: 100%; }
.sms-row .el-input { flex: 1; }
.sms-ok {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 6px;
  color: #16a34a;
  font-size: 12px;
  width: 100%;
}
.wz-hint { margin-left: 10px; }
.wz-tip { line-height: 1.7; margin-top: 4px; width: 100%; }
.contact-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  width: 100%;
}
.mat-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}
.mat-block {
  border: 1px dashed var(--line);
  padding: 10px 12px;
}
.mat-block :deep(.el-checkbox) {
  height: auto;
}
.mat-ico { vertical-align: -2px; margin-right: 6px; color: var(--brand-accent); }

/* 材料照片上传：缩略图 + 添加按钮 */
.mat-uploads {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}
.mat-thumb-item {
  position: relative;
  width: 76px;
  height: 57px;
  border: 1px solid var(--line);
  overflow: hidden;
}
.mat-thumb-del {
  position: absolute;
  top: 0;
  right: 0;
  width: 18px;
  height: 18px;
  line-height: 16px;
  text-align: center;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 13px;
  cursor: pointer;
}
.mat-thumb-del:hover { background: var(--brand); }
.mat-thumb-add {
  width: 76px;
  height: 57px;
  border: 1px dashed var(--line);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.mat-thumb-add:hover { border-color: var(--brand); }
.mat-add-cta {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  font-size: 11px;
  color: var(--muted);
}
.mat-empty-hint {
  font-size: 12px;
  color: #c8161d;
}
.agree-box {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 还款抽屉 */
.drawer-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 120px;
}
.drawer-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 4px;
}
.tot { color: var(--brand); }
</style>
