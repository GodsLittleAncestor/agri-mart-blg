<template>
  <div class="shell">
    <header class="header">
      <div class="page header-inner">
        <div class="logo">融销通 · 银行端</div>
        <div class="user">
          <span>{{ user?.realName }}</span>
          <el-tag size="small" effect="plain">银行编号 {{ user?.bankId }}</el-tag>
          <el-button text @click="logout">退出</el-button>
        </div>
      </div>
    </header>

    <main class="page">
      <div class="tabs">
        <el-radio-group v-model="status" @change="load">
          <el-radio-button :value="-1">全部</el-radio-button>
          <el-radio-button :value="0">待审批</el-radio-button>
          <el-radio-button :value="1">已通过</el-radio-button>
          <el-radio-button :value="3">已放款</el-radio-button>
          <el-radio-button :value="4">已驳回</el-radio-button>
        </el-radio-group>
      </div>

      <div class="card">
        <el-table :data="list" size="large" v-loading="loading">
          <el-table-column prop="finance_id" label="编号" width="90" />
          <el-table-column prop="own_name" label="申请人" width="120" />
          <el-table-column prop="real_name" label="姓名" width="110" />
          <el-table-column prop="money" label="申请金额" width="130">
            <template #default="{ row }">¥{{ row.money }}</template>
          </el-table-column>
          <el-table-column prop="rate" label="利率%" width="100" />
          <el-table-column prop="repayment" label="期限(月)" width="100" />
          <el-table-column label="资质等级" width="110">
            <template #default="{ row }">
              <el-tag v-if="row.level" type="success" effect="dark">{{ row.level }} 级</el-tag>
              <span v-else class="muted">未认证</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" effect="plain">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="用途 / 备注" />
          <el-table-column label="操作" width="210">
            <template #default="{ row }">
              <template v-if="row.status === 0">
                <el-button size="small" type="primary" @click="approve(row, true)">通过</el-button>
                <el-button size="small" type="danger" plain @click="approve(row, false)">驳回</el-button>
              </template>
              <el-button v-else-if="row.status === 1" size="small" type="success" @click="loan(row)">
                放款
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!loading && !list.length" class="empty">暂无申请</div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../../api/bank'

const router = useRouter()
const list = ref([])
const status = ref(-1)
const loading = ref(false)
const user = computed(() => JSON.parse(localStorage.getItem('bank_user') || 'null'))

function statusText(s) {
  return ['待审批', '已通过', '放款中', '已放款', '已驳回', '已结清'][s] || '未知'
}

function statusType(s) {
  return ['warning', 'success', 'success', 'success', 'danger', 'info'][s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const params = {}
    if (status.value >= 0) params.status = status.value
    const res = await get('/api/bank/applications', params)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function approve(row, pass) {
  const { value } = await ElMessageBox.prompt('请填写审批意见', pass ? '通过申请' : '驳回申请', {
    inputPlaceholder: '驳回必填原因'
  })
  await post('/api/bank/approve', { financeId: row.finance_id, pass, remark: value })
  ElMessage.success('已处理')
  load()
}

async function loan(row) {
  await post('/api/bank/loan', { financeId: row.finance_id })
  ElMessage.success('已标记放款')
  load()
}

function logout() {
  localStorage.removeItem('bank_token')
  localStorage.removeItem('bank_user')
  router.push('/login?role=bank')
}

onMounted(load)
</script>

<style scoped>
.shell {
  min-height: 100vh;
}

.header {
  background: #fff;
  border-bottom: 1px solid var(--line);
}

.header-inner {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 18px;
  font-weight: 800;
  color: var(--brand);
}

.user {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.tabs {
  margin: 20px 0 16px;
}

.muted {
  color: var(--muted);
}

.empty {
  padding: 40px 0;
  text-align: center;
  color: var(--muted);
}
</style>
