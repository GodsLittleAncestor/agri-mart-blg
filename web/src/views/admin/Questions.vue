<template>
  <div>
    <h2 class="section-title">问答管理</h2>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="q.keyword" placeholder="问题标题 / 内容" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="q.status" placeholder="状态" clearable style="width: 150px">
          <el-option label="未回复" :value="0" />
          <el-option label="已回复" :value="1" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="问题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="question" label="描述" min-width="220" show-overflow-tooltip />
        <el-table-column prop="plant_name" label="咨询作物" width="110" />
        <el-table-column label="提问人" width="130">
          <template #default="{ row }">{{ row.asker_name || row.questioner }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column label="分配专家" width="120">
          <template #default="{ row }">
            <span v-if="row.expert_name" class="expert-tag">{{ row.expert_name }}</span>
            <span v-else class="muted">未分配</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.status === 1 ? '已回复' : '未回复' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain @click="assign(row)">{{ row.expert_name ? '改分配' : '分配专家' }}</el-button>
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
    const res = await get('/api/admin/manage/questions', { ...q, keyword: q.keyword || undefined, status: q.status ?? undefined })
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

async function assign(row) {
  const { value } = await ElMessageBox.prompt('请输入要分配的专家账号（如 expert01）', '分配专家', {
    inputValue: row.expert_name || '',
    inputPlaceholder: '专家账号',
    inputPattern: /^[\w-]{2,20}$/,
    inputErrorMessage: '请输入 2~20 位有效账号'
  })
  await put(`/api/admin/manage/question/${row.id}/assign?expert=${encodeURIComponent(value)}`)
  ElMessage.success('已分配给专家：' + value)
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除问题「${row.title}」？该操作不可恢复`, '删除确认', { type: 'warning' })
  await del(`/api/admin/manage/question/${row.id}`)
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

.expert-tag {
  color: var(--brand);
  font-weight: 600;
}

.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
