<template>
  <div class="page">
    <h2 class="section-title">助农金融</h2>
    <div class="fin-head">
      <el-alert type="info" :closable="false"
                title="平台只做助贷：提供获客、资质评估与贷后协助，资金由银行发放，平台不放贷、不吸存。" />
      <el-button plain type="success" @click="$router.push('/qualification')">资质中心 · 等级评定</el-button>
    </div>

    <template v-if="recommendations.length">
      <h2 class="section-title" style="margin-bottom: 16px">
        为你推荐
        <span class="muted" style="font-size: 13px; font-weight: 400; margin-left: 10px">
          依据你的资质等级与经营数据智能匹配
        </span>
      </h2>
      <div class="grid rec-grid">
        <div v-for="b in recommendations" :key="b.bankId" class="bank card rec">
          <div class="rec-badge">推荐</div>
          <div class="bank-name">{{ b.bankName }}</div>
          <div class="muted">{{ b.introduce }}</div>
          <div class="bank-meta">
            <div><span class="big-price">{{ b.rate }}%</span><span class="muted">起年化</span></div>
            <div class="muted">最高 {{ (b.money / 10000).toFixed(0) }} 万 · {{ b.repayment }} 期</div>
          </div>
          <el-button type="success" style="width: 100%" @click="apply(b)">立即申请</el-button>
        </div>
      </div>
    </template>

    <h2 class="section-title" style="margin-top: 36px; margin-bottom: 16px">全部贷款产品</h2>
    <div class="grid">
      <div v-for="b in banks" :key="b.bankId" class="bank card">
        <div class="bank-name">{{ b.bankName }}</div>
        <div class="muted">{{ b.introduce }}</div>
        <div class="bank-meta">
          <div><span class="big-price">{{ b.rate }}%</span><span class="muted">起年化</span></div>
          <div class="muted">最高 {{ (b.money / 10000).toFixed(0) }} 万 · {{ b.repayment }} 期</div>
        </div>
        <el-button type="success" plain style="width: 100%" @click="apply(b)">申请贷款</el-button>
      </div>
    </div>

    <h2 class="section-title" style="margin-top: 36px">我的申请</h2>
    <el-table :data="myApplications" size="large">
      <el-table-column prop="financeId" label="编号" width="90" />
      <el-table-column prop="bankName" label="银行" width="200" />
      <el-table-column prop="money" label="金额" width="120" />
      <el-table-column prop="rate" label="利率%" width="100" />
      <el-table-column label="资质等级" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.level" type="success" effect="plain">{{ row.level }} 级</el-tag>
          <span v-else class="muted">未认证</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="plain">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
    </el-table>
    <div v-if="!myApplications.length" class="empty">还没有申请记录</div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../api'

const router = useRouter()
const banks = ref([])
const myApplications = ref([])
const recommendations = ref([])

function statusText(s) {
  return ['待审批', '已通过', '放款中', '已放款', '已驳回', '已结清'][s] || '未知'
}

function statusType(s) {
  return ['warning', 'success', 'success', 'success', 'danger', 'info'][s] || 'info'
}

async function apply(bank) {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  try {
    const { value } = await ElMessageBox.prompt(
      `向 ${bank.bankName} 申请贷款，请填写借款用途`, '提交申请',
      { inputPlaceholder: '如 春耕备耕，购买有机肥' }
    )
    await post('/api/finance/apply', {
      bankId: bank.bankId,
      money: bank.money,
      repayment: bank.repayment,
      remark: value
    })
    ElMessage.success('申请已提交，等待银行审批')
    load()
  } catch (e) {
    /* 取消 */
  }
}

async function load() {
  const [b, m] = await Promise.all([
    get('/api/finance/products'),
    localStorage.getItem('token') ? get('/api/finance/my').catch(() => ({ data: [] })) : { data: [] }
  ])
  banks.value = b.data || []
  myApplications.value = m.data || []
  if (localStorage.getItem('token')) {
    get('/api/farmer/recommend')
      .then((res) => { recommendations.value = res.data || [] })
      .catch(() => { recommendations.value = [] })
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

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.rec {
  position: relative;
  border-color: var(--brand);
}

.rec-badge {
  position: absolute;
  top: -10px;
  right: 14px;
  background: var(--brand);
  color: #fff;
  font-size: 12px;
  border-radius: 999px;
  padding: 2px 12px;
}

.bank-name {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
}

.bank .muted {
  line-height: 1.7;
  min-height: 66px;
}

.bank-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin: 12px 0 16px;
}

.big-price {
  font-size: 26px;
  font-weight: 800;
  color: var(--brand);
  margin-right: 4px;
}
</style>
