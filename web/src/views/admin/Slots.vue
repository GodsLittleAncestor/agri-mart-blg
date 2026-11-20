<template>
  <div>
    <h2 class="section-title">档期管理</h2>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="q.keyword" placeholder="产品名 / 农户账号" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="状态" clearable style="width: 150px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="进行中" :value="2" />
          <el-option label="已结束" :value="4" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="product_name" label="产品" min-width="160" show-overflow-tooltip />
        <el-table-column label="农户" width="150">
          <template #default="{ row }">{{ row.farmer_nick || row.farmer_name }}</template>
        </el-table-column>
        <el-table-column prop="slot_open" label="预定开放" width="110" />
        <el-table-column prop="slot_close" label="预定截止" width="110" />
        <el-table-column prop="ship_start" label="发货开始" width="110" />
        <el-table-column label="额度（已售）" width="130">
          <template #default="{ row }">{{ row.quota }}（{{ row.sold }}）</template>
        </el-table-column>
        <el-table-column prop="presale_count" label="预购单" width="80" />
        <el-table-column label="定金比例" width="90">
          <template #default="{ row }">{{ row.deposit_rate }}%</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="slotTag[row.status] || 'info'">{{ slotNames[row.status] || ('状态' + row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 2" size="small" type="danger" plain @click="closeSlot(row)">强制关闭</el-button>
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

const slotNames = { 0: '待审核', 1: '已通过', 2: '进行中', 3: '待发货', 4: '已结束' }
const slotTag = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'primary', 4: 'info' }
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/admin/manage/slots', { ...q, keyword: q.keyword || undefined, status: q.status ?? undefined })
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

async function closeSlot(row) {
  await ElMessageBox.confirm(`确定强制关闭「${row.product_name}」档期？关闭后买家无法继续预定`, '操作确认', { type: 'warning' })
  await put(`/api/admin/manage/slot/${row.slot_id}/close`)
  ElMessage.success('档期已关闭')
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

.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
