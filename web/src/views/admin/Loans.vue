<template>
  <div>
    <h2 class="section-title">
      贷款数据（只读）
      <span class="muted" style="font-size: 13px; font-weight: 400; margin-left: 10px">
        贷款审批由银行端受理，管理员仅查看统计数据
      </span>
    </h2>

    <div class="stat-row">
      <div class="stat"><span>申请总笔数</span><b>{{ list.length }}</b></div>
      <div class="stat"><span>放款总额</span><b>¥{{ fmtWan(totalLoan) }}</b></div>
      <div class="stat"><span>放款笔数</span><b>{{ list.filter((r) => r.status === 3 || r.status === 5).length }}</b></div>
      <div class="stat"><span>待审笔数</span><b>{{ list.filter((r) => r.status <= 2 && r.status >= 0).length }}</b></div>
    </div>

    <h3 class="bank-title">各银行贷款维度统计</h3>
    <el-table :data="banks" size="large" style="margin-bottom: 18px">
      <el-table-column prop="bank_name" label="银行" width="200" />
      <el-table-column prop="product_name" label="产品" min-width="160" />
      <el-table-column prop="loan_count" label="申请笔数" width="100" />
      <el-table-column label="申请金额" width="130">
        <template #default="{ row }">¥{{ fmtWan(row.loan_amount) }}</template>
      </el-table-column>
      <el-table-column prop="pending_count" label="待受理" width="90" />
      <el-table-column prop="released_count" label="已放款" width="90" />
      <el-table-column prop="settled_count" label="已结清" width="90" />
      <el-table-column label="已驳回" width="90">
        <template #default="{ row }">
          <span :class="{ 'rej': row.rejected_count > 0 }">{{ row.rejected_count }}</span>
        </template>
      </el-table-column>
    </el-table>

    <h3 class="bank-title">贷款明细</h3>
    <el-table :data="list" size="large">
      <el-table-column prop="finance_id" label="编号" width="90" />
      <el-table-column prop="own_name" label="申请人" width="110" />
      <el-table-column prop="bank_name" label="银行" width="170" />
      <el-table-column prop="product_name" label="产品" width="140" />
      <el-table-column label="金额" width="120">
        <template #default="{ row }">¥{{ fmtWan(row.money) }}</template>
      </el-table-column>
      <el-table-column prop="rate" label="利率%" width="90" />
      <el-table-column prop="repayment" label="期限(月)" width="90" />
      <el-table-column prop="repay_method" label="还款方式" width="140" />
      <el-table-column prop="purpose" label="用途" min-width="120" />
      <el-table-column label="资质" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.level" type="success" effect="plain">{{ row.level }} 级</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contract_no" label="合同号" width="160" />
      <el-table-column label="状态" width="130">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="plain">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="!list.length" class="empty">暂无贷款数据</div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { get } from '../../api'

const list = ref([])
const banks = ref([])

const totalLoan = computed(() =>
  list.value
    .filter((r) => r.status === 3 || r.status === 5)
    .reduce((s, r) => s + Number(r.money || 0), 0)
)

function fmtWan(v) {
  const n = Number(v || 0)
  return n >= 10000 ? (n / 10000).toFixed(2) + ' 万' : n.toLocaleString('zh-CN')
}

function statusText(s) {
  return ['已提交·待受理', '审批中', '待签约', '已放款·还款中', '已驳回', '已结清', '已取消'][s] || '未知'
}

function statusType(s) {
  return ['warning', 'primary', 'warning', 'success', 'danger', 'info', 'info'][s] || 'info'
}

async function load() {
  const res = await get('/api/finance/list')
  list.value = res.data || []
  get('/api/admin/manage/finance/by-bank').then((r) => { banks.value = r.data || [] }).catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 18px;
}

.stat {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 14px 18px;
}

.stat span {
  display: block;
  color: var(--muted);
  font-size: 12px;
  margin-bottom: 6px;
}

.stat b {
  font-size: 20px;
  font-weight: 800;
  color: var(--brand);
}

.bank-title {
  margin: 4px 0 12px;
  font-size: 16px;
}

.rej {
  color: var(--brand);
  font-weight: 700;
}
</style>
