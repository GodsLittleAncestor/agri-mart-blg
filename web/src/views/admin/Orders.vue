<template>
  <div>
    <h2 class="section-title">订单管理</h2>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="q.keyword" placeholder="买家账号 / 收货地址" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="订单状态" clearable style="width: 150px">
          <el-option v-for="(t, i) in statusNames" :key="i" :label="t" :value="i" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="purchase_id" label="订单号" width="90" />
        <el-table-column label="买家" width="140">
          <template #default="{ row }">{{ row.buyer_name || row.own_name }}</template>
        </el-table-column>
        <el-table-column prop="item_count" label="商品数" width="80" />
        <el-table-column label="金额" width="120">
          <template #default="{ row }"><span class="price">¥{{ row.total_price }}</span></template>
        </el-table-column>
        <el-table-column label="收货地址" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ row.address || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTag[row.purchase_status] || 'info'">{{ statusNames[row.purchase_status] || ('状态' + row.purchase_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="下单时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.purchase_status < 3" size="small" type="success" plain @click="setStatus(row, 3)">标记完成</el-button>
            <el-button v-if="row.purchase_status < 3" size="small" type="danger" plain @click="setStatus(row, 4)">取消订单</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="q.pageSize" v-model:current-page="q.pageNum" @current-change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { get, put } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const statusNames = ['待付款', '已付款·待发货', '已发货·待收货', '已完成', '已取消']
const statusTag = ['warning', 'primary', 'primary', 'success', 'info']
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/admin/manage/orders', { ...q, keyword: q.keyword || undefined, status: q.status ?? undefined })
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function onPage(p) {
  q.pageNum = p
  load()
}

async function setStatus(row, status) {
  const tip = status === 3 ? '标记为已完成' : '取消该订单'
  await ElMessageBox.confirm(`确定将订单 #${row.purchase_id} ${tip}？`, '操作确认', { type: 'warning' })
  await put(`/api/admin/manage/order/${row.purchase_id}/status?status=${status}`)
  ElMessage.success('订单状态已更新')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}

.price {
  color: var(--brand);
  font-weight: 700;
}

.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
