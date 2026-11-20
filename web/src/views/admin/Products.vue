<template>
  <div>
    <h2 class="section-title">商品管理</h2>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="q.keyword" placeholder="商品标题" clearable style="width: 200px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="状态" clearable style="width: 130px">
          <el-option label="在售" :value="0" />
          <el-option label="已下架" :value="1" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="prod-cell">
              <img v-if="firstImg(row.picture)" :src="firstImg(row.picture)" class="prod-img" />
              <div>
                <div class="prod-title">{{ row.title }}</div>
                <div class="muted">{{ row.address }} · {{ row.own_name }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">{{ typeNames[row.type] || row.type }}</template>
        </el-table-column>
        <el-table-column label="价格" width="110">
          <template #default="{ row }"><span class="price">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.order_status === 0 ? 'success' : 'info'">{{ row.order_status === 0 ? '在售' : '已下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="发布时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" :type="row.order_status === 0 ? 'warning' : 'success'" plain @click="toggleStatus(row)">
              {{ row.order_status === 0 ? '下架' : '上架' }}
            </el-button>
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

const typeNames = { 1: '商品', goods: '好物', needs: '需求', 3: '其他' }
const q = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

function firstImg(pic) {
  return pic ? String(pic).split(',')[0] : ''
}

async function load() {
  loading.value = true
  try {
    const res = await get('/api/admin/manage/products', { ...q, status: q.status ?? undefined })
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

async function toggleStatus(row) {
  const next = row.order_status === 0 ? 1 : 0
  await put(`/api/admin/manage/product/${row.order_id}/status?status=${next}`)
  ElMessage.success(next === 0 ? '已上架' : '已下架')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除商品「${row.title}」？该操作不可恢复`, '删除确认', { type: 'warning' })
  await del(`/api/admin/manage/product/${row.order_id}`)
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

.prod-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.prod-img {
  width: 52px;
  height: 40px;
  object-fit: cover;
}

.prod-title {
  font-weight: 600;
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
