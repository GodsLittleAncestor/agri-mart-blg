<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">农户资质中心</h2>
      <span class="muted">经营档案 · 等级评定 · 贷款推荐 · 审批参考</span>
    </div>

    <el-alert type="info" :closable="false" style="margin-bottom: 20px"
              title="平台只做助贷：提供获客、资质评估与贷后协助，资金由合作银行发放，平台不放贷、不吸存。" />

    <div class="top-grid">
      <!-- 等级卡 -->
      <div class="card level-card">
        <div class="level-badge" :class="levelClass">{{ profile?.level || '—' }}</div>
        <div class="level-info">
          <div class="level-title">经营资质等级</div>
          <template v-if="profile?.level">
            <div class="level-score">{{ profile.levelScore }} <span>分</span></div>
            <div class="bar"><i :style="{ width: scorePercent + '%' }"></i></div>
            <div class="muted">综合土地、产值、资产、保单等因子加权评定</div>
          </template>
          <div v-else class="muted">尚未提交经营档案，填写并通过认证后即可获得等级评定</div>
        </div>
      </div>

      <!-- 认证状态 -->
      <div class="card">
        <div class="t">认证状态</div>
        <el-alert v-if="profile?.certStatus === 2" type="success" :closable="false"
                  title="认证已通过，可以发布商品、档期与作品，也能申请贷款" />
        <el-alert v-else-if="profile?.certStatus === 1" type="warning" :closable="false"
                  title="认证审核中，请等待平台审核" />
        <el-alert v-else type="info" :closable="false"
                  title="尚未提交认证，完善下方经营档案后提交" />
        <div class="ref-grid">
          <div class="ref-item"><b>{{ profile?.landArea || 0 }}</b><span>土地(亩)</span></div>
          <div class="ref-item"><b>{{ fmtWan(profile?.annualOutput) }}</b><span>年产值(万)</span></div>
          <div class="ref-item"><b>{{ debtRatio }}</b><span>负债产值比</span></div>
          <div class="ref-item"><b>{{ profile?.insurance === 1 ? '已投保' : '未投保' }}</b><span>农业保险</span></div>
        </div>
        <div class="muted" style="margin-top: 10px">
          <ShieldCheck :size="13" style="vertical-align: -2px" />
          银行端默认只看等级与以上汇总指标，不展示身份证明文
        </div>
      </div>
    </div>

    <div class="main-grid">
      <!-- 左：经营档案表单 -->
      <div class="card">
        <div class="t" style="margin-bottom: 16px">经营档案</div>
        <el-alert v-if="profile?.certStatus === 2" type="success" :closable="false"
                  title="认证已通过，以下信息提交后将重新评定等级" style="margin-bottom: 14px" />
        <el-form :model="form" label-width="120px" class="profile-form">
          <el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="产地"><el-input v-model="form.origin" placeholder="如 四川省宜宾市兴文县仙峰山片区" /></el-form-item>
          <el-form-item label="土地面积(亩)"><el-input-number v-model="form.landArea" :min="0" :precision="1" /></el-form-item>
          <el-form-item label="主营品类"><el-input v-model="form.cropCategory" placeholder="如 春笋" /></el-form-item>
          <el-form-item label="经营年限"><el-input-number v-model="form.years" :min="0" /></el-form-item>
          <el-form-item label="年产值(元)"><el-input-number v-model="form.annualOutput" :min="0" :step="10000" /></el-form-item>
          <el-form-item label="固定资产"><el-input v-model="form.assets" placeholder="如 竹林20亩、冷库1座" /></el-form-item>
          <el-form-item label="是否有保险">
            <el-switch v-model="form.insurance" :active-value="1" :inactive-value="0" />
          </el-form-item>
          <el-form-item label="负债(元)"><el-input-number v-model="form.debt" :min="0" :step="10000" /></el-form-item>
          <el-form-item>
            <el-button type="success" @click="save">提交并重新评定</el-button>
            <span class="muted" style="margin-left: 12px">敏感信息仅用于等级评定与银行审批参考，展示层脱敏</span>
          </el-form-item>
        </el-form>
      </div>

      <!-- 右：规则 + 推荐 -->
      <div class="right-col">
        <div class="card">
          <div class="t" style="margin-bottom: 12px">等级评定规则</div>
          <div v-for="(r, i) in rules" :key="i" class="rule">
            <span class="rule-name">{{ r.name }}</span>
            <span class="rule-desc">{{ r.desc }}</span>
          </div>
        </div>

        <div class="card">
          <div class="t" style="margin-bottom: 12px">
            为你推荐
            <span class="muted" style="font-size: 12px; font-weight: 400">依据等级与经营数据匹配</span>
          </div>
          <template v-if="recommendations.length">
            <div v-for="b in recommendations" :key="b.bankId" class="bank">
              <div class="bank-head">
                <span class="bank-name">{{ b.bankName }}</span>
                <span class="tag-soft">推荐</span>
              </div>
              <div class="bank-meta">
                <span class="price">{{ b.rate }}%</span><span class="muted">起年化</span>
                <span class="muted" style="margin-left: auto">最高 {{ (b.money / 10000).toFixed(0) }} 万 · {{ b.repayment }} 期</span>
              </div>
            </div>
            <el-button type="success" plain style="width: 100%; margin-top: 8px" @click="$router.push('/finance')">
              去申请贷款 <ArrowRight :size="14" style="vertical-align: -2px" />
            </el-button>
          </template>
          <div v-else class="empty" style="padding: 24px 0">
            {{ profile?.level ? '暂无匹配产品' : '完成认证后，按等级为你推荐贷款产品' }}
          </div>
        </div>
      </div>
    </div>

    <!-- 审批参考 -->
    <div class="card" style="margin-top: 18px">
      <div class="t" style="margin-bottom: 10px">
        <Landmark :size="16" style="vertical-align: -3px; margin-right: 6px" />审批参考说明
      </div>
      <p class="muted" style="line-height: 2; margin: 0">
        平台按 A / B / C / D 四档输出资质等级，银行受理申请时以等级与上方汇总指标作为参考，
        不接触身份证号、手机号等身份证明文；土地、产值、资产与保单信息仅采集贷款申请必需项，
        采集前单独授权、支持撤回。平台不接入真实征信，放款为课程演示的模拟流程，不具法律效力。
      </p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../api'
import { ArrowRight, Landmark, ShieldCheck } from 'lucide-vue-next'

const profile = ref(null)
const rules = ref([])
const recommendations = ref([])
const form = reactive({
  realName: '', phone: '', origin: '', landArea: 0, cropCategory: '',
  years: 0, annualOutput: 0, assets: '', insurance: 0, debt: 0
})

const levelClass = computed(() => ({ A: 'lv-a', B: 'lv-b', C: 'lv-c', D: 'lv-d' }[profile.value?.level] || 'lv-none'))

const scorePercent = computed(() => {
  const s = Number(profile.value?.levelScore || 0)
  return Math.max(0, Math.min(100, s))
})

const debtRatio = computed(() => {
  const out = Number(form.annualOutput || 0)
  const debt = Number(form.debt || 0)
  if (!out) return '—'
  return Math.round((debt / out) * 100) + '%'
})

function fmtWan(v) {
  const n = Number(v || 0)
  return n >= 10000 ? (n / 10000).toFixed(1) : n
}

async function load() {
  const r = await get('/api/farmer/rules')
  rules.value = r.data || []
  try {
    const prof = await get('/api/farmer/profile')
    profile.value = prof.data
    Object.assign(form, prof.data)
    form.insurance = prof.data.insurance || 0
    get('/api/farmer/recommend')
      .then((res) => { recommendations.value = res.data || [] })
      .catch(() => { recommendations.value = [] })
  } catch (e) {
    profile.value = null
  }
}

async function save() {
  if (!form.realName.trim() || !form.phone.trim()) {
    ElMessage.warning('请至少填写真实姓名与联系电话')
    return
  }
  const res = await post('/api/farmer/profile', form)
  ElMessage.success(`已提交，系统评定 ${res.data.level} 级（${res.data.levelScore} 分）`)
  load()
}

onMounted(load)
</script>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 14px;
}

.t {
  font-weight: 700;
  font-size: 15px;
}

.top-grid {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 18px;
  margin-bottom: 18px;
}

/* 等级卡 */
.level-card {
  display: flex;
  align-items: center;
  gap: 22px;
  background: linear-gradient(135deg, #fff 0%, var(--brand-light) 100%);
}
.level-badge {
  width: 92px;
  height: 92px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 44px;
  font-weight: 800;
  color: #fff;
  flex-shrink: 0;
}
.lv-a { background: linear-gradient(135deg, #10b981, #34d399); }
.lv-b { background: linear-gradient(135deg, var(--brand-accent), #f7c948); }
.lv-c { background: linear-gradient(135deg, #6366f1, #818cf8); }
.lv-d { background: linear-gradient(135deg, #9ca3af, #d1d5db); }
.lv-none { background: linear-gradient(135deg, #d1d5db, #e5e7eb); }
.level-title {
  font-size: 15px;
  font-weight: 700;
  margin-bottom: 6px;
}
.level-score {
  font-size: 30px;
  font-weight: 800;
  color: var(--brand);
  margin-bottom: 6px;
}
.level-score span { font-size: 13px; font-weight: 400; color: var(--muted); }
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
}

/* 汇总指标 */
.ref-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-top: 14px;
}
.ref-item {
  background: var(--bg);
  border-radius: 10px;
  padding: 12px 8px;
  text-align: center;
}
.ref-item b {
  display: block;
  font-size: 17px;
  color: var(--brand);
  margin-bottom: 3px;
}
.ref-item span {
  font-size: 12px;
  color: var(--muted);
}

/* 主体两栏 */
.main-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 18px;
}
.right-col {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.profile-form { max-width: 520px; }

/* 规则 */
.rule {
  display: flex;
  gap: 12px;
  padding: 9px 0;
  border-bottom: 1px dashed var(--line);
  font-size: 13px;
}
.rule:last-child { border-bottom: none; }
.rule-name {
  flex-shrink: 0;
  font-weight: 700;
  color: var(--brand);
  min-width: 84px;
}
.rule-desc { color: var(--muted); line-height: 1.7; }

/* 推荐银行 */
.bank {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 10px;
}
.bank-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.bank-name { font-weight: 700; font-size: 15px; }
.bank-meta {
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-size: 13px;
}
.bank-meta .price { font-size: 20px; }
</style>
