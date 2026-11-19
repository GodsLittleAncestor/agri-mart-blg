<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">专家问答</h2>
      <div class="head-actions">
        <el-button type="success" @click="ask">我要提问</el-button>
        <el-button plain type="success" @click="toggleMine">
          {{ mine ? '查看全部' : (isExpert ? '我的问答' : '我的提问') }}
        </el-button>
      </div>
    </div>

    <div class="filters">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button :label="0">待答复</el-radio-button>
        <el-radio-button :label="1">已答复</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="list">
      <div v-for="q in list" :key="q.id" class="qa card">
        <div class="q-head">
          <el-tag size="small" effect="plain">{{ q.plantName }}</el-tag>
          <span class="q-title">{{ q.title }}</span>
          <el-tag v-if="q.status === 1" size="small" type="success" effect="plain">已答复</el-tag>
          <el-tag v-else size="small" type="warning" effect="plain">待答复</el-tag>
          <el-button v-if="canAnswer(q)" size="small" type="success" plain @click="openReply(q)">
            {{ q.status === 1 ? '修改答复' : '专家回复' }}
          </el-button>
        </div>
        <div class="q-body">{{ q.question }}</div>
        <div v-if="q.answer" class="q-answer">
          <span class="expert">{{ q.expertName }}</span>：{{ q.answer }}
        </div>
      </div>
      <div v-if="!loading && !list.length" class="empty">
        {{ mine ? '你还没有提问' : '还没有人提问' }}
      </div>
    </div>

    <el-dialog v-model="replyVisible" title="专家答复" width="520px">
      <div class="reply-q">
        <el-tag size="small" effect="plain">{{ current.plantName }}</el-tag>
        <b style="margin-left: 8px">{{ current.title }}</b>
        <p class="muted" style="margin: 8px 0 0">{{ current.question }}</p>
      </div>
      <el-input v-model="answerText" type="textarea" :rows="4"
                placeholder="请输入专业答复，提交后将展示给提问用户" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="success" @click="submitAnswer">提交答复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../api'
import { useStore } from 'vuex'

const store = useStore()
const router = useRouter()
const list = ref([])
const loading = ref(true)
const status = ref('')
const mine = ref(false)
const replyVisible = ref(false)
const answerText = ref('')
const current = ref({})
const user = computed(() => store.state.user)
const isExpert = computed(() => ['expert', 'admin'].includes(user.value?.role))

function canAnswer(q) {
  return isExpert.value && q.status === 0
}

async function load() {
  loading.value = true
  try {
    const params = {}
    if (status.value !== '') params.status = status.value
    const res = await get(mine.value ? '/api/knowledge/questions/my' : '/api/knowledge/questions', params)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function reload() {
  load()
}

function toggleMine() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  mine.value = !mine.value
  load()
}

function openReply(q) {
  current.value = q
  answerText.value = ''
  replyVisible.value = true
}

async function submitAnswer() {
  if (!answerText.value.trim()) {
    ElMessage.warning('请输入答复内容')
    return
  }
  await post(`/api/knowledge/questions/${current.value.id}/answer`, { answer: answerText.value })
  ElMessage.success('答复已提交')
  replyVisible.value = false
  load()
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

.head-actions {
  display: flex;
  gap: 0;
}

.filters {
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

.reply-q {
  margin-bottom: 14px;
}
</style>
