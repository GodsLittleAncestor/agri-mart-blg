<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">专家问答</h2>
      <el-button type="success" @click="ask">我要提问</el-button>
    </div>

    <div v-loading="loading" class="list">
      <div v-for="q in list" :key="q.id" class="qa card">
        <div class="q-head">
          <el-tag size="small" effect="plain">{{ q.plantName }}</el-tag>
          <span class="q-title">{{ q.title }}</span>
          <el-tag v-if="q.status === 1" size="small" type="success" effect="plain">已答复</el-tag>
          <el-tag v-else size="small" type="warning" effect="plain">待答复</el-tag>
        </div>
        <div class="q-body">{{ q.question }}</div>
        <div v-if="q.answer" class="q-answer">
          <span class="expert">{{ q.expertName }}</span>：{{ q.answer }}
        </div>
      </div>
      <div v-if="!loading && !list.length" class="empty">还没有人提问</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../api'

const router = useRouter()
const list = ref([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/knowledge/questions')
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function ask() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  try {
    const { value: plant } = await ElMessageBox.prompt('作物名称', '提问 · 第一步', { inputValue: '春笋' })
    const { value: title } = await ElMessageBox.prompt('问题标题', '提问 · 第二步',
      { inputValue: '春笋收到后能放几天' })
    const { value: question } = await ElMessageBox.prompt('补充说明', '提问 · 第三步',
      { inputValue: '放冰箱冷藏可以吗' })
    await post('/api/knowledge/questions', { plantName: plant, title, question })
    ElMessage.success('已提交，等待专家答复')
    load()
  } catch (e) {
    /* 取消 */
  }
}

onMounted(load)
</script>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.q-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.q-title {
  font-weight: 700;
  flex: 1;
}

.q-body {
  color: #495057;
  line-height: 1.8;
}

.q-answer {
  margin-top: 12px;
  background: var(--brand-light);
  border-radius: 8px;
  padding: 12px 14px;
  line-height: 1.8;
  color: #2b8a3e;
}

.expert {
  font-weight: 700;
}
</style>
