<template>
  <div>
    <h2 class="section-title">溯源管理</h2>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="q.keyword" placeholder="批次号 / 产品名" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="状态" clearable style="width: 150px">
          <el-option label="待审核" :value="1" />
          <el-option label="已发布" :value="2" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="batch_code" label="批次号" width="150" />
        <el-table-column prop="product_name" label="产品" min-width="150" show-overflow-tooltip />
        <el-table-column label="农户" width="150">
          <template #default="{ row }">{{ row.farmer_nick || row.farmer_name }}</template>
        </el-table-column>
        <el-table-column prop="node_count" label="环节记录" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : 'warning'">{{ row.status === 2 ? '已发布' : '待审核' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="audit_remark" label="审核备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="create_time" label="提交时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 2" size="small" type="success" plain @click="setStatus(row, 2)">通过</el-button>
            <el-button v-if="row.status !== 3" size="small" type="warning" plain @click="setStatus(row, 3)">驳回</el-button>
            <el-button size="small" type="danger" plain @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="q.pageSize" v-model:current-page="q.pageNum" @current-change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { get, put, del } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/admin/manage/traces', { ...q, keyword: q.keyword || undefined, status: q.status ?? undefined })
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
  let remark = ''
  if (status === 3) {
    const { value } = await ElMessageBox.prompt('请填写驳回原因', '驳回溯源批次', { inputPlaceholder: '驳回必填原因' })
    remark = value
  }
  await put(`/api/admin/manage/trace/${row.batch_id}/status?status=${status}&remark=${encodeURIComponent(remark || '')}`)
  ElMessage.success(status === 2 ? '已通过' : '已驳回')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除溯源批次「${row.batch_code}」？关联环节记录将一并删除`, '删除确认', { type: 'warning' })
  await del(`/api/admin/manage/trace/${row.batch_id}`)
  ElMessage.success('已删除')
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
