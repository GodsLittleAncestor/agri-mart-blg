<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">小融与专家</h2>
      <span class="muted">膳食搭配 · 订单食材分析 · 农产品时令科普 · 农贷指引</span>
    </div>

    <!-- 对话窗口 -->
    <div class="chat-card" :style="{ height: chatHeight + 'px' }">
      <div class="chat-top">
        <div class="bot-badge"><Bot :size="16" /></div>
        <div>
          <div class="bot-name">小融 · 融销一体助手</div>
          <div class="bot-status"><span class="dot"></span>在线</div>
        </div>
        <el-button v-if="messages.length" text size="small" style="margin-left: auto" @click="clearChat">清空对话</el-button>
      </div>

      <div class="chat-body" ref="bodyRef">
        <!-- 欢迎语 -->
        <div class="row ai">
          <div class="avatar"><Bot :size="18" /></div>
          <div class="bubble ai-bubble">
            你好，我是小融，融销一体平台的智能助手。可以问我怎么吃、怎么搭、怎么存，
            也可以让我分析你订单里的食材，聊聊地里的事（时令、种植、采收），或者咨询助农贷款怎么申请。
          </div>
        </div>

        <div v-for="(m, i) in messages" :key="i" class="row" :class="m.role">
          <div v-if="m.role === 'ai'" class="avatar"><Bot :size="18" /></div>
          <div class="bubble" :class="m.role === 'ai' ? 'ai-bubble' : 'user-bubble'" v-text="m.content"></div>
        </div>

        <!-- 加载动画 + 思考文案 -->
        <div v-if="loading" class="row ai">
          <div class="avatar"><Bot :size="18" /></div>
          <div class="bubble ai-bubble typing">
            <span class="tdot"></span><span class="tdot"></span><span class="tdot"></span>
            <span class="think-text">{{ thinkingText }}</span>
          </div>
        </div>
      </div>

      <!-- 快捷提问 -->
      <div class="quick" v-if="!loading">
        <button v-for="q in suggests" :key="q" class="q-chip" @click="ask(q)">{{ q }}</button>
      </div>

      <!-- 输入区 -->
      <div class="chat-input">
        <el-input
          v-model="draft"
          type="textarea"
          :rows="2"
          resize="none"
          maxlength="500"
          show-word-limit
          placeholder="输入你的问题，例如：帮我配一日减脂餐"
          @keydown.enter.exact.prevent="ask(draft)"
        />
        <el-button type="primary" class="send-btn" :loading="loading" @click="ask(draft)">
          <SendHorizonal :size="15" style="margin-right: 4px" /> 发送
        </el-button>
      </div>
      <div class="chat-foot muted">膳食内容仅供参考，不构成医疗诊断；孕妇、慢性病、过敏人群请遵医嘱</div>
    </div>
    <!-- 拖拽调整对话窗口高度 -->
    <div class="resize-handle" title="按住拖动可调整对话窗口高度" @mousedown="startResize">
      <span class="grip"></span>
    </div>

    <!-- 真实专家问答 -->
    <h2 class="section-title" style="margin: 28px 0 4px">专家问诊</h2>
    <p class="muted" style="margin: 0 0 16px; font-size: 13px">
      小融能答日常问题，疑难杂症找真人专家：提交问题后专家会在线答复，答复内容同步到问答区
    </p>
    <div v-loading="expertsLoading" class="expert-grid">
      <div v-for="e in experts" :key="e.id" class="expert-card card">
        <div class="ex-top">
          <img class="ex-avatar" :src="exAvatar(e.avatar)" :alt="e.displayName" />
          <div class="ex-base">
            <div class="ex-name">{{ e.displayName }}</div>
            <div class="ex-title">{{ e.title }}</div>
          </div>
        </div>
        <div class="ex-fields">
          <span v-for="f in e.fields.split(',')" :key="f" class="ex-field">{{ f }}</span>
        </div>
        <div class="muted ex-org">{{ e.org }}</div>
        <p class="ex-intro">{{ e.intro }}</p>
        <div class="ex-foot">
          <span class="muted">累计答复 {{ e.consultCount }} 次</span>
          <el-button type="danger" size="small" @click="openAsk(e)">向他提问</el-button>
        </div>
      </div>
    </div>
    <div v-if="!expertsLoading && !experts.length" class="empty">暂无入驻专家</div>

    <div class="qa-entry">
      <span class="muted">农户提交的问题会实时同步到专家工作台</span>
      <el-button text type="danger" @click="$router.push('/qa')">查看问答区 / 专家入口 →</el-button>
    </div>

    <!-- 提问弹窗 -->
    <el-dialog v-model="askVisible" :title="`向 ${askExpert?.displayName || ''} 提问`" width="540px">
      <el-form label-width="82px">
        <el-form-item label="作物/主题">
          <el-input v-model="askForm.plantName" placeholder="例如：春笋、柑橘、茶叶" maxlength="30" />
        </el-form-item>
        <el-form-item label="问题标题">
          <el-input v-model="askForm.title" placeholder="一句话说清问题" maxlength="60" />
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input v-model="askForm.question" type="textarea" :rows="4"
                    placeholder="把症状、种植阶段、地块情况写清楚，专家答复更有针对性" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="askVisible = false">取消</el-button>
        <el-button type="danger" :loading="askSubmitting" @click="submitAsk">提交给专家</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post, postLong } from '../api'
import { Bot, SendHorizonal } from 'lucide-vue-next'

const draft = ref('')
const loading = ref(false)
const messages = ref([])
const suggests = ref(['帮我配一日减脂餐', '分析一下我订单里的食材', '菠菜几月上市，怎么种'])
const bodyRef = ref(null)
const loggedIn = computed(() => !!localStorage.getItem('token'))

// ---- 专家问诊 ----
const experts = ref([])
const expertsLoading = ref(true)
const askVisible = ref(false)
const askSubmitting = ref(false)
const askExpert = ref(null)
const askForm = ref({ plantName: '', title: '', question: '' })

function exAvatar(avatar) {
  if (!avatar) return '/upload/avatar/expert01.png'
  if (avatar.startsWith('/') || avatar.startsWith('http')) return avatar
  return '/upload/avatar/' + avatar
}

function openAsk(e) {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再向专家提问')
    return
  }
  askExpert.value = e
  askForm.value = { plantName: '', title: '', question: '' }
  askVisible.value = true
}

async function submitAsk() {
  const f = askForm.value
  if (!f.plantName.trim() || !f.title.trim()) {
    ElMessage.warning('请填写作物/主题和问题标题')
    return
  }
  askSubmitting.value = true
  try {
    await post('/api/knowledge/questions', {
      plantName: f.plantName.trim(),
      title: f.title.trim(),
      question: f.question.trim(),
      expertName: askExpert.value?.userName
    })
    ElMessage.success(`已提交给${askExpert.value?.displayName || '专家'}，答复后可在问答区查看`)
    askVisible.value = false
  } finally {
    askSubmitting.value = false
  }
}

// ---- 加载节奏控制：思考文案轮换 + 打字机输出 ----
const thinkingText = ref('')
const thinkSteps = ['正在理解你的问题…', '正在查阅食材档案…', '正在整理搭配思路…', '马上就好，再等等…']
let thinkTimer = null
// 会话序号：清空对话或开启新提问时递增，旧的打字机自动终止
const chatSession = ref(0)

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

// ---- 对话窗口高度：可拖拽调整，localStorage 持久化 ----
const savedHeight = parseInt(localStorage.getItem('nutritionChatHeight'))
const chatHeight = ref(savedHeight >= 420 ? savedHeight : Math.floor(window.innerHeight * 0.72))

function startResize(e) {
  e.preventDefault()
  const startY = e.clientY
  const startH = chatHeight.value
  const onMove = (ev) => {
    const max = Math.floor(window.innerHeight * 0.88)
    chatHeight.value = Math.max(420, Math.min(max, startH + (ev.clientY - startY)))
  }
  const onUp = () => {
    document.removeEventListener('mousemove', onMove)
    document.removeEventListener('mouseup', onUp)
    localStorage.setItem('nutritionChatHeight', String(chatHeight.value))
  }
  document.addEventListener('mousemove', onMove)
  document.addEventListener('mouseup', onUp)
}

function startThinking() {
  stopThinking()
  let i = 0
  thinkingText.value = thinkSteps[0]
  thinkTimer = setInterval(() => {
    i = Math.min(i + 1, thinkSteps.length - 1)
    thinkingText.value = thinkSteps[i]
  }, 900)
}

function stopThinking() {
  if (thinkTimer) {
    clearInterval(thinkTimer)
    thinkTimer = null
  }
}

/** 逐字打印回答，模拟流式输出；被新提问/清空打断时立即停止 */
async function typeOut(text, session) {
  messages.value.push({ role: 'ai', content: '' })
  const msg = messages.value[messages.value.length - 1]
  const chars = [...text]
  for (let i = 0; i < chars.length; i += 3) {
    if (session !== chatSession.value) {
      return
    }
    msg.content = chars.slice(0, i + 3).join('')
    scrollBottom()
    await sleep(20)
  }
  msg.content = text
}

function scrollBottom() {
  nextTick(() => {
    if (bodyRef.value) bodyRef.value.scrollTop = bodyRef.value.scrollHeight
  })
}

async function ask(q) {
  const question = (q || '').trim()
  if (!question || loading.value) return
  draft.value = ''
  const session = ++chatSession.value
  messages.value.push({ role: 'user', content: question })
  loading.value = true
  scrollBottom()
  startThinking()
  try {
    // 无论接口多快，"思考"阶段至少持续 1~2 秒，节奏更自然
    const [res] = await Promise.all([
      postLong('/api/ai/chat', { question }),
      sleep(1000 + Math.random() * 1000)
    ])
    stopThinking()
    if (session !== chatSession.value) return
    loading.value = false
    if (res.data && res.data.answer) {
      await typeOut(res.data.answer, session)
    } else {
      messages.value.push({ role: 'ai', content: '这个问题我没接住，换个问法试试？' })
    }
  } catch (e) {
    if (session === chatSession.value) {
      stopThinking()
      loading.value = false
      messages.value.push({ role: 'ai', content: '网络开小差了，稍后再试一次。' })
    }
  } finally {
    stopThinking()
    if (session === chatSession.value) {
      loading.value = false
      scrollBottom()
    }
  }
}

function clearChat() {
  chatSession.value++
  stopThinking()
  loading.value = false
  messages.value = []
}

onMounted(() => {
  get('/api/ai/suggest')
    .then((res) => { if (res.data && res.data.length) suggests.value = res.data })
    .catch(() => {})
  if (loggedIn.value) {
    get('/api/ai/history')
      .then((res) => {
        const logs = res.data || []
        for (const log of logs) {
          messages.value.push({ role: 'user', content: log.question })
          messages.value.push({ role: 'ai', content: log.answer })
        }
        scrollBottom()
      })
      .catch(() => {})
    // 专家名片
    get('/api/expert/list')
      .then((res) => { experts.value = res.data || [] })
      .catch(() => {})
      .finally(() => { expertsLoading.value = false })
  }
})
</script>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 14px;
}

/* 专家问诊 */
.expert-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  min-height: 160px;
}
.expert-card {
  padding: 18px;
  transition: box-shadow 0.2s;
}
.expert-card:hover { box-shadow: 0 8px 24px rgba(200, 22, 29, 0.12); }
.ex-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.ex-avatar {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border: 2px solid #f1e7d6;
}
.ex-name {
  font-size: 16px;
  font-weight: 700;
}
.ex-title {
  font-size: 12px;
  color: var(--brand);
  margin-top: 2px;
}
.ex-fields {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 8px;
}
.ex-field {
  font-size: 11px;
  background: var(--brand-light);
  color: var(--brand);
  padding: 1px 8px;
}
.ex-org {
  font-size: 12px;
  margin-bottom: 8px;
}
.ex-intro {
  font-size: 13px;
  color: var(--muted);
  line-height: 1.6;
  margin: 0 0 14px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.ex-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid var(--line);
  padding-top: 12px;
}
.qa-entry {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  margin-top: 14px;
  font-size: 13px;
}

/* 对话卡片 */
.chat-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  min-height: 420px;
  overflow: hidden;
}
/* 拖拽把手 */
.resize-handle {
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: ns-resize;
  user-select: none;
}
.grip {
  width: 64px;
  height: 4px;
  background: #ddd6c8;
  transition: background 0.15s;
}
.resize-handle:hover .grip {
  background: var(--brand);
}
.chat-top {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-bottom: 1px solid var(--line);
  background: linear-gradient(90deg, var(--brand-light), #fffaf0);
}
.bot-badge {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--brand);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.bot-name {
  font-weight: 700;
  font-size: 14px;
}
.bot-status {
  font-size: 12px;
  color: var(--muted);
  display: flex;
  align-items: center;
  gap: 4px;
}
.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #2eaa5e;
  display: inline-block;
}

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 18px;
  background: var(--bg, #f7f8fa);
}

.row {
  display: flex;
  margin-bottom: 14px;
  align-items: flex-start;
}
.row.user {
  justify-content: flex-end;
}
.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--brand);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.row.ai .avatar {
  margin-right: 10px;
}

.bubble {
  max-width: 76%;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}
.ai-bubble {
  background: #fff;
  border: 1px solid var(--line);
  border-top-left-radius: 4px;
}
.user-bubble {
  background: var(--brand);
  color: #fff;
  border-top-right-radius: 4px;
}

/* 打字动画 */
.typing {
  display: flex;
  gap: 5px;
  align-items: center;
  padding: 14px 16px;
}
.think-text {
  margin-left: 6px;
  font-size: 12px;
  color: var(--muted);
  white-space: nowrap;
}
.tdot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--brand);
  opacity: 0.4;
  animation: blink 1.2s infinite;
}
.tdot:nth-child(2) { animation-delay: 0.2s; }
.tdot:nth-child(3) { animation-delay: 0.4s; }
@keyframes blink {
  0%, 80%, 100% { opacity: 0.3; transform: translateY(0); }
  40% { opacity: 1; transform: translateY(-3px); }
}

/* 快捷提问 */
.quick {
  display: flex;
  gap: 8px;
  padding: 10px 18px 0;
  flex-wrap: wrap;
  background: #fff;
}
.q-chip {
  border: 1px solid var(--brand);
  color: var(--brand);
  background: #fff;
  border-radius: 999px;
  font-size: 12px;
  padding: 4px 12px;
  cursor: pointer;
  transition: all 0.15s;
}
.q-chip:hover {
  background: var(--brand);
  color: #fff;
}

/* 输入区 */
.chat-input {
  display: flex;
  gap: 10px;
  padding: 12px 18px 6px;
  align-items: flex-end;
  background: #fff;
}
.chat-input :deep(.el-textarea__inner) {
  border-radius: 8px;
}
.send-btn {
  height: 52px;
  border-radius: 8px;
  font-weight: 600;
  flex-shrink: 0;
  background: var(--brand);
  border-color: var(--brand);
}
.send-btn:hover,
.send-btn:focus {
  background: #a01217;
  border-color: #a01217;
}
.chat-foot {
  text-align: center;
  font-size: 12px;
  padding: 4px 18px 10px;
}
</style>
