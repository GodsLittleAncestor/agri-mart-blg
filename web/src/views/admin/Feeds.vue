<template>
  <div>
    <h2 class="section-title">内容审核</h2>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="q.farmer" placeholder="农户账号" clearable style="width: 180px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column label="封面" width="120">
          <template #default="{ row }">
            <el-image v-if="row.cover" :src="row.cover" :preview-src-list="[row.cover]" fit="cover" class="cover" preview-teleported />
            <span v-else class="muted">无图</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
        <el-table-column label="发布者" width="150">
          <template #default="{ row }">
            <div class="farmer-cell">
              <el-avatar :size="26" :src="row.avatar">{{ (row.nick_name || row.farmer_name || '?').slice(0, 1) }}</el-avatar>
              <span>{{ row.nick_name || row.farmer_name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="view_count" label="浏览" width="80" />
        <el-table-column prop="like_count" label="点赞" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="['warning', 'success', 'danger'][row.status] || 'info'">
              {{ ['待审核', '已通过', '已驳回'][row.status] || ('状态' + row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="发布时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 1" size="small" type="success" plain @click="setStatus(row, 1)">通过</el-button>
            <el-button v-if="row.status !== 2" size="small" type="warning" plain @click="setStatus(row, 2)">驳回</el-button>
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

const q = reactive({ pageNum: 1, pageSize: 10, farmer: '', status: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/admin/manage/feeds', { ...q, farmer: q.farmer || undefined, status: q.status ?? undefined })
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
  if (status === 2) {
    await ElMessageBox.confirm(`确定驳回「${row.title}」？驳回后前台不再展示`, '驳回确认', { type: 'warning' })
  }
  await put(`/api/admin/manage/feed/${row.post_id}/status?status=${status}`)
  ElMessage.success(status === 1 ? '已通过' : '已驳回')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除内容「${row.title}」？该操作不可恢复`, '删除确认', { type: 'warning' })
  await del(`/api/admin/manage/feed/${row.post_id}`)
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

.cover {
  width: 88px;
  height: 60px;
  border: 1px solid var(--line);
}

.farmer-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
