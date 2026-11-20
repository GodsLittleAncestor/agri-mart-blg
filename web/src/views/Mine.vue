<template>
  <div class="page profile-page">
    <!-- 顶部横幅背景图 -->
    <div class="hero-banner"></div>

    <!-- 个人信息区：头像叠加在横幅上 -->
    <div class="profile-head">
      <div class="head-left">
        <el-avatar :size="88" class="avatar" :src="avatarUrl">{{ (user?.nickName || 'U').slice(0, 1) }}</el-avatar>
        <div class="head-info">
          <div class="name">
            {{ user?.nickName }}
            <span v-if="user?.farmerLevel" class="lv-badge">{{ user.farmerLevel }} 级农户</span>
            <span v-else-if="user?.role === 'expert'" class="lv-badge lv-expert">专家</span>
            <span v-else-if="user?.role === 'admin'" class="lv-badge lv-admin">管理员</span>
            <span v-else class="lv-badge lv-buyer">买家</span>
          </div>
          <div class="stat-row">
            <div class="stat" @click="switchTab('presale')"><b>{{ presales.length }}</b><span>预定</span></div>
            <div class="stat" @click="switchTab('purchase')"><b>{{ purchases.length }}</b><span>订单</span></div>
            <div class="stat" @click="switchTab('question')"><b>{{ myQuestions.length }}</b><span>提问</span></div>
            <div class="stat" @click="switchTab('address')"><b>{{ addresses.length }}</b><span>地址</span></div>
            <div v-if="user?.farmer" class="stat" @click="switchTab('works')"><b>{{ myPosts.length }}</b><span>作品</span></div>
            <div v-if="isCertifiedFarmer" class="stat" @click="switchTab('myslots')"><b>{{ mySlots.length }}</b><span>档期</span></div>
            <div v-if="isCertifiedFarmer" class="stat" @click="switchTab('myloans')"><b>{{ myLoans.length }}</b><span>贷款</span></div>
          </div>
          <div class="bio-row">
            账号 {{ user?.userName }}
            <template v-if="profile?.origin"> · {{ profile.origin }}</template>
            <template v-else-if="user?.realName"> · 已实名（{{ user.realName }}）</template>
            <template v-else> · 未填写实名信息</template>
          </div>
        </div>
      </div>
      <div class="head-actions">
        <el-button v-if="user?.role === 'admin'" plain @click="$router.push('/admin/dashboard')">管理后台</el-button>
        <el-button v-if="user?.farmer" plain @click="$router.push('/workbench')">农户工作台</el-button>
        <el-button plain type="danger" @click="doLogout">退出登录</el-button>
      </div>
    </div>

    <!-- 抖音式横向 Tab：文字 + 数量 + 红色下划线 -->
    <div class="dy-tabs">
      <div v-for="t in visibleTabs" :key="t.name" class="dy-tab" :class="{ active: tab === t.name }"
           @click="switchTab(t.name)">
        {{ t.label }}<span v-if="t.count !== null" class="tab-count">{{ t.count }}</span>
      </div>
    </div>

    <div class="tab-body card">
      <div v-show="tab === 'presale'">
        <el-table :data="presales" size="large">
          <el-table-column prop="presaleNo" label="预定单号" width="180" />
          <el-table-column prop="count" label="份数" width="80" />
          <el-table-column label="总价 / 定金" width="180">
            <template #default="{ row }">¥{{ row.totalAmount }} / ¥{{ row.depositAmount }}</template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="payType(row.payStatus)" effect="plain">{{ payText(row.payStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.payStatus === 0" size="small" type="success" @click="payDeposit(row)">付定金</el-button>
              <el-button v-if="row.payStatus === 1" size="small" type="warning" @click="payBalance(row)">补尾款</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!presales.length" class="empty">还没有预定</div>
      </div>

      <div v-show="tab === 'purchase'">
        <el-table :data="purchases" size="large">
          <el-table-column prop="purchaseId" label="订单号" width="120" />
          <el-table-column prop="totalPrice" label="金额" width="120" />
          <el-table-column prop="address" label="收货地址" />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="row.purchaseStatus === 2 ? 'success' : 'warning'" effect="plain">
                {{ row.purchaseStatus === 2 ? '已完成' : '待发货' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220">
            <template #default="{ row }">
              <el-button v-if="row.purchaseStatus === 1" size="small" @click="pay(row)">模拟支付</el-button>
              <el-button size="small" text type="success" @click="$router.push('/order/' + row.purchaseId)">详情</el-button>
              <el-button v-if="row.purchaseStatus === 2" size="small" text type="success" @click="viewAdvice(row)">营养卡片</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!purchases.length" class="empty">还没有订单</div>
        <el-dialog v-model="adviceVisible" title="这一单的营养卡片" width="520px">
          <div v-if="advice" class="advice">
            <div class="metrics">
              <div><b>{{ advice.energy }}</b><span>千卡</span></div>
              <div><b>{{ advice.protein }}</b><span>蛋白质(g)</span></div>
              <div><b>{{ advice.fiber }}</b><span>膳食纤维(g)</span></div>
              <div><b>{{ advice.varietyCount }}</b><span>食材种类</span></div>
            </div>
            <p class="advice-text">{{ advice.adviceText }}</p>
          </div>
        </el-dialog>
      </div>

      <div v-show="tab === 'address'">
        <div class="addr-head">
          <el-button type="success" plain @click="openAddress()">新增地址</el-button>
        </div>
        <el-table :data="addresses" size="large">
          <el-table-column prop="consignee" label="收货人" width="120" />
          <el-table-column prop="phone" label="电话" width="160" />
          <el-table-column prop="addressDetail" label="地址" />
          <el-table-column label="默认" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isDefault === 1" type="success" size="small">默认</el-tag>
              <el-button v-else size="small" text type="success" @click="setDefault(row)">设默认</el-button>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140">
            <template #default="{ row }">
              <el-button size="small" text type="success" @click="openAddress(row)">编辑</el-button>
              <el-button size="small" text type="danger" @click="removeAddress(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-show="tab === 'question'">
        <el-table :data="myQuestions" size="large">
          <el-table-column prop="plantName" label="作物" width="110" />
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column prop="question" label="问题描述" min-width="220" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag v-if="row.status === 1" type="success" effect="plain" size="small">已答复</el-tag>
              <el-tag v-else type="warning" effect="plain" size="small">待答复</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="answer" label="专家答复" min-width="200">
            <template #default="{ row }">
              <span v-if="row.answer"><b>{{ row.expertName }}</b>：{{ row.answer }}</span>
              <span v-else class="muted">等待专家回复</span>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!myQuestions.length" class="empty">还没有提问，去「问答」页提问吧</div>
      </div>

      <!-- 我的作品：推广内容缩略图网格 -->
      <div v-show="tab === 'works'">
        <div class="works-grid">
          <div v-for="p in myPosts" :key="p.postId" class="work-card" @click="$router.push('/feed/' + p.postId)">
            <div class="work-cover">
              <SmartImage :src="p.cover" :placeholder="p.title" />
            </div>
            <div class="work-title">{{ p.title }}</div>
            <div class="work-sub"><span>{{ p.viewCount }} 次浏览</span><span>{{ p.createTime?.slice(0, 10) }}</span></div>
          </div>
        </div>
        <div v-if="!myPosts.length" class="empty">还没有发布推广作品，去工作台发布第一条内容吧</div>
      </div>

      <!-- 农户橱窗：在售商品网格 -->
      <div v-show="tab === 'showcase'">
        <div class="works-grid">
          <div v-for="p in myProducts" :key="p.orderId" class="work-card" @click="$router.push('/product/' + p.orderId)">
            <div class="work-cover">
              <SmartImage :src="p.picture" :placeholder="p.title" />
            </div>
            <div class="work-title">{{ p.title }}</div>
            <div class="work-sub"><span class="work-price">¥{{ p.price }}</span><span class="work-origin">{{ p.address }}</span></div>
          </div>
        </div>
        <div v-if="!myProducts.length" class="empty">橱窗还没有上架商品，去工作台发布第一个商品吧</div>
      </div>

      <div v-if="isCertifiedFarmer" v-show="tab === 'myslots'">
        <div class="tab-toolbar">
          <span class="muted">我发布的时令档期，可在农户工作台管理</span>
          <el-button size="small" text type="success" @click="$router.push('/workbench')">去工作台发布<ArrowRight :size="13" style="vertical-align: -2px" /></el-button>
        </div>
        <el-table :data="mySlots" size="large">
          <el-table-column prop="slotNo" label="档期编号" width="170" />
          <el-table-column prop="productName" label="商品" width="140" />
          <el-table-column prop="category" label="品类" width="90" />
          <el-table-column prop="origin" label="产地" min-width="150" />
          <el-table-column label="上市时间" width="110">
            <template #default="{ row }">{{ (row.shipStart || '').slice(0, 10) }}</template>
          </el-table-column>
          <el-table-column label="已锁/额度" width="110">
            <template #default="{ row }">{{ row.sold }} / {{ row.quota }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : row.status === 4 ? 'info' : 'warning'" effect="plain" size="small">
                {{ ['待审核', '已驳回', '预售中', '已售罄', '已上市'][row.status] || '未知' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!mySlots.length" class="empty">还没有发布档期，去工作台发布第一个档期</div>
      </div>

      <div v-if="isCertifiedFarmer" v-show="tab === 'myloans'">
        <div class="tab-toolbar">
          <span class="muted">认证农户专享助农贷款，A 级最高 30 万、利率下浮 10%</span>
          <el-button size="small" text type="success" @click="$router.push('/finance')">去申请贷款<ArrowRight :size="13" style="vertical-align: -2px" /></el-button>
        </div>
        <el-table :data="myLoans" size="large">
          <el-table-column prop="financeId" label="编号" width="90" />
          <el-table-column label="金额" width="130">
            <template #default="{ row }">¥{{ row.money }}</template>
          </el-table-column>
          <el-table-column label="年利率" width="100">
            <template #default="{ row }">{{ (row.rate * 100).toFixed(2) }}%</template>
          </el-table-column>
          <el-table-column label="期限(月)" width="100">
            <template #default="{ row }">{{ row.repayment }}</template>
          </el-table-column>
          <el-table-column prop="purpose" label="用途" min-width="150" />
          <el-table-column label="状态" width="130">
            <template #default="{ row }">
              <el-tag :type="finStatusType(row.status)" effect="plain" size="small">{{ finStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button size="small" text type="success" @click="$router.push('/finance')">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!myLoans.length" class="empty">还没有贷款申请</div>
      </div>

      <div v-show="tab === 'expert'">
        <el-alert v-if="expertCert?.status === 2" type="success" :closable="false"
                  title="专家认证已通过，可在问答区答复农户提问" style="margin-bottom: 16px" />
        <el-alert v-else-if="expertCert?.status === 1" type="warning" :closable="false"
                  title="专家认证审核中，请等待平台审核" style="margin-bottom: 16px" />
        <el-alert v-else-if="expertCert?.status === 3" type="error" :closable="false"
                  :title="`专家认证被驳回${expertCert.auditRemark ? '：' + expertCert.auditRemark : ''}，可前往资质中心修改后重新提交`"
                  style="margin-bottom: 16px" />
        <el-alert v-else-if="user?.role === 'expert'" type="success" :closable="false"
                  title="您的账号已具有专家身份，可在问答区答复农户提问" style="margin-bottom: 16px" />
        <el-alert v-else type="info" :closable="false"
                  title="尚未提交专家认证，前往资质中心提交职称与证书材料，通过后即可在问答区答疑"
                  style="margin-bottom: 16px" />
        <el-descriptions v-if="expertCert" :column="1" border style="margin-bottom: 16px">
          <el-descriptions-item label="真实姓名">{{ expertCert.realName }}</el-descriptions-item>
          <el-descriptions-item label="职称">{{ expertCert.title }}</el-descriptions-item>
          <el-descriptions-item label="擅长领域">{{ expertCert.fields }}</el-descriptions-item>
          <el-descriptions-item label="所属机构">{{ expertCert.org || '—' }}</el-descriptions-item>
          <el-descriptions-item label="个人简介">{{ expertCert.intro || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-button plain type="success" @click="$router.push('/qualification')">资质中心<ArrowRight :size="13" style="vertical-align: -2px" /></el-button>
      </div>

      <div v-show="tab === 'farmer'">
        <el-alert v-if="profile?.certStatus === 2" type="success" :closable="false"
                  title="认证已通过，可以发布商品、档期与作品，也能申请贷款" style="margin-bottom: 16px" />
        <el-alert v-else-if="profile?.certStatus === 1" type="warning" :closable="false"
                  title="认证审核中，请等待平台审核" style="margin-bottom: 16px" />
        <el-table :data="rules" size="small" style="margin-bottom: 20px">
          <el-table-column prop="name" label="评分项" width="140" />
          <el-table-column prop="desc" label="规则" />
        </el-table>
        <el-form :model="form" label-width="120px" class="farmer-form">
          <el-form-item label="真实姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="产地"><el-input v-model="form.origin" placeholder="如 四川省宜宾市兴文县仙峰山片区" /></el-form-item>
          <el-form-item label="土地面积(亩)"><el-input-number v-model="form.landArea" :min="0" :precision="1" /></el-form-item>
          <el-form-item label="主营品类"><el-input v-model="form.cropCategory" placeholder="如 春笋" /></el-form-item>
          <el-form-item label="经营年限"><el-input-number v-model="form.years" :min="0" /></el-form-item>
          <el-form-item label="年产值(元)"><el-input-number v-model="form.annualOutput" :min="0" :step="10000" /></el-form-item>
          <el-form-item label="固定资产"><el-input v-model="form.assets" placeholder="如 竹林20亩、冷库1座" /></el-form-item>
          <el-form-item label="是否有保险">
            <el-switch v-model="form.insurance" :active-value="1" :inactive-value="0" />
          </el-form-item>
          <el-form-item label="负债(元)"><el-input-number v-model="form.debt" :min="0" :step="10000" /></el-form-item>
          <el-form-item>
            <el-button type="success" @click="saveProfile">提交认证</el-button>
            <el-button plain type="success" @click="$router.push('/qualification')">资质中心<ArrowRight :size="13" style="vertical-align: -2px" /></el-button>
            <span v-if="profile?.level" class="muted" style="margin-left: 12px">
              当前等级 {{ profile.level }}（{{ profile.levelScore }} 分）
            </span>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <el-dialog v-model="addrVisible" :title="addrForm.id ? '编辑地址' : '新增地址'" width="480px">
      <el-form :model="addrForm" label-width="90px">
        <el-form-item label="收货人"><el-input v-model="addrForm.consignee" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="addrForm.phone" /></el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addrForm.addressDetail" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addrForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addrVisible = false">取消</el-button>
        <el-button type="success" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, del } from '../api'
import SmartImage from '../components/SmartImage.vue'
import { ArrowRight } from 'lucide-vue-next'

const store = useStore()
const router = useRouter()
const user = computed(() => store.state.user)

function doLogout() {
  store.dispatch('logout')
  ElMessage.success('已退出登录')
  router.push('/home')
}
const tab = ref('presale')

/* 头像：数据库存相对路径时拼接后端地址 */
const baseUrl = import.meta.env.VITE_APP_Address || 'http://localhost:9090'
const avatarUrl = computed(() => {
  const a = user.value?.avatar
  if (!a) return ''
  return a.startsWith('http') ? a : baseUrl + a
})

/* 抖音式 Tab：文案 + 数量徽标 */
const visibleTabs = computed(() => {
  const list = [
    { name: 'presale', label: '我的预定', count: presales.value.length },
    { name: 'purchase', label: '我的订单', count: purchases.value.length },
    { name: 'address', label: '收货地址', count: addresses.value.length },
    { name: 'question', label: '我的提问', count: myQuestions.value.length }
  ]
  if (user.value?.farmer) {
    list.push({ name: 'works', label: '我的作品', count: myPosts.value.length })
    list.push({ name: 'showcase', label: '农户橱窗', count: myProducts.value.length })
  }
  if (isCertifiedFarmer.value) {
    list.push({ name: 'myslots', label: '我的档期', count: mySlots.value.length })
    list.push({ name: 'myloans', label: '我的贷款', count: myLoans.value.length })
  }
  if (user.value?.role === 'expert') {
    list.push({ name: 'expert', label: '专家认证', count: null })
  } else {
    list.push({ name: 'farmer', label: '农户认证', count: null })
    /* 买家：同时提供专家认证入口 */
    if (user.value?.role === 'user') {
      list.push({ name: 'expert', label: '专家认证', count: null })
    }
  }
  return list
})

function switchTab(name) {
  /* 农户专属 Tab 仅认证农户可见 */
  const allowed = visibleTabs.value.some((t) => t.name === name)
  if (allowed) tab.value = name
}

const presales = ref([])
const purchases = ref([])
const addresses = ref([])
const rules = ref([])
const profile = ref(null)
const expertCert = ref(null)
const advice = ref(null)
const adviceVisible = ref(false)
const myQuestions = ref([])
const mySlots = ref([])
const myProducts = ref([])
const myPosts = ref([])
const myLoans = ref([])
const addrVisible = ref(false)
const addrForm = reactive({ id: null, consignee: '', phone: '', addressDetail: '', isDefault: 0 })
const form = reactive({
  realName: '', phone: '', origin: '', landArea: 0, cropCategory: '',
  years: 0, annualOutput: 0, assets: '', insurance: 0, debt: 0
})

/* 认证农户：个人中心展示更多专属内容 */
const isCertifiedFarmer = computed(() => !!(user.value?.farmer && profile.value?.certStatus === 2))

function finStatusText(s) {
  return { 0: '已提交', 1: '审批中', 2: '待签约', 3: '还款中', 4: '已驳回', 5: '已结清', 6: '已取消' }[s] || '未知'
}

function finStatusType(s) {
  return { 0: 'warning', 1: 'warning', 2: 'primary', 3: 'success', 4: 'danger', 5: 'success', 6: 'info' }[s] || 'info'
}

function payText(s) {
  return ['待定金', '已定金', '已尾款', '已关闭'][s] || '未知'
}

function payType(s) {
  return ['warning', 'success', 'success', 'info'][s] || 'info'
}

async function load() {
  const [p, o, a, r] = await Promise.all([
    get('/api/season/my'),
    get('/api/trade/purchases'),
    get('/api/address/list'),
    get('/api/farmer/rules')
  ])
  presales.value = p.data || []
  purchases.value = o.data || []
  addresses.value = a.data || []
  rules.value = r.data || []
  get('/api/knowledge/questions/my').then((res) => { myQuestions.value = res.data || [] }).catch(() => {})
  try {
    if (user.value?.role === 'expert') {
      /* 专家：拉取自己的专家认证状态，不走农户档案接口 */
      const cert = await get('/api/expert/cert/my')
      expertCert.value = cert.data
    } else {
      const prof = await get('/api/farmer/profile')
      profile.value = prof.data
      Object.assign(form, prof.data)
      form.insurance = prof.data.insurance || 0
      /* 买家：同时拉取专家认证状态，供「专家认证」页签展示 */
      if (user.value?.role === 'user') {
        get('/api/expert/cert/my').then((res) => { expertCert.value = res.data }).catch(() => {})
      }
    }
  } catch (e) {
    profile.value = null
    expertCert.value = null
  }
  /* 农户加载作品与橱窗商品 */
  if (user.value?.farmer) {
    get('/api/product/my').then((res) => { myProducts.value = res.data || [] }).catch(() => {})
    get('/api/feed/my').then((res) => { myPosts.value = res.data || [] }).catch(() => {})
  }
  /* 认证农户加载专属数据 */
  if (user.value?.farmer && profile.value?.certStatus === 2) {
    get('/api/season/my-slots').then((res) => { mySlots.value = res.data || [] }).catch(() => {})
    get('/api/finance/my').then((res) => { myLoans.value = res.data || [] }).catch(() => {})
  }
}

async function payDeposit(row) {
  await post(`/api/season/presale/${row.presaleId}/deposit`)
  ElMessage.success('定金支付成功')
  load()
}

async function payBalance(row) {
  await post(`/api/season/presale/${row.presaleId}/balance`)
  ElMessage.success('尾款结清，已生成正式订单')
  load()
}

async function pay(row) {
  await post('/api/trade/pay/' + row.purchaseId)
  ElMessage.success('支付成功')
  load()
}

async function viewAdvice(row) {
  const res = await get('/api/nutrition/advice/' + row.purchaseId)
  advice.value = res.data
  adviceVisible.value = true
}

function openAddress(row) {
  if (row) {
    Object.assign(addrForm, {
      id: row.id, consignee: row.consignee, phone: row.phone,
      addressDetail: row.addressDetail, isDefault: row.isDefault || 0
    })
  } else {
    Object.assign(addrForm, { id: null, consignee: '', phone: '', addressDetail: '', isDefault: 0 })
  }
  addrVisible.value = true
}

async function saveAddress() {
  if (!addrForm.consignee.trim() || !addrForm.addressDetail.trim()) {
    ElMessage.warning('请填写收货人和详细地址')
    return
  }
  await post('/api/address', { ...addrForm })
  ElMessage.success('已保存')
  addrVisible.value = false
  load()
}

async function setDefault(row) {
  await post('/api/address', { ...row, isDefault: 1 })
  ElMessage.success('已设为默认地址')
  load()
}

async function removeAddress(row) {
  await ElMessageBox.confirm('确定删除该收货地址吗？', '删除地址', { type: 'warning' })
  await del('/api/address/' + row.id)
  ElMessage.success('已删除')
  load()
}

async function saveProfile() {
  const res = await post('/api/farmer/profile', form)
  ElMessage.success(`已提交，系统评定 ${res.data.level} 级（${res.data.levelScore} 分）`)
  load()
}

onMounted(load)
</script>

<style scoped>
/* 抖音个人主页式布局：横幅 + 头像信息区 + 横向 Tab */
.profile-page {
  padding: 0 0 24px;
  max-width: none;
}

.hero-banner {
  height: 220px;
  background: url('/images/profile-banner.jpg') center 30% / cover no-repeat;
}

.profile-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  padding: 0 28px 18px;
  margin-top: -44px;
  position: relative;
  z-index: 2;
}

.head-left {
  display: flex;
  align-items: flex-end;
  gap: 20px;
}

.avatar {
  border: 4px solid #fff;
  background: var(--brand-light);
  color: var(--brand);
  font-size: 30px;
  font-weight: 700;
  flex-shrink: 0;
}

.head-info {
  flex: 1;
  padding-bottom: 2px;
}

.name {
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

/* 身份徽章：红底白字小徽标 */
.lv-badge {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  background: var(--brand);
  padding: 2px 8px;
  line-height: 18px;
}
.lv-badge.lv-expert { background: #b45309; }
.lv-badge.lv-admin { background: #343a40; }
.lv-badge.lv-buyer { background: #6c757d; }

/* 统计行：数字 + 标签 横排，可点击跳转对应 Tab */
.stat-row {
  display: flex;
  gap: 26px;
  margin-bottom: 6px;
}
.stat {
  cursor: pointer;
  display: flex;
  align-items: baseline;
  gap: 5px;
}
.stat b {
  font-size: 19px;
  font-weight: 800;
  color: #212529;
}
.stat span {
  font-size: 12px;
  color: var(--muted);
}
.stat:hover b { color: var(--brand); }

.bio-row {
  font-size: 13px;
  color: var(--muted);
}

.head-actions {
  display: flex;
  gap: 10px;
  padding-bottom: 4px;
}

/* 横向 Tab：文字 + 数量，激活项红色下划线 */
.dy-tabs {
  display: flex;
  gap: 30px;
  padding: 0 28px;
  margin-top: 14px;
  border-bottom: 1px solid var(--line);
}
.dy-tab {
  position: relative;
  font-size: 15px;
  color: #495057;
  padding: 10px 2px 12px;
  cursor: pointer;
  user-select: none;
}
.dy-tab:hover { color: var(--brand); }
.dy-tab.active {
  color: #212529;
  font-weight: 700;
}
.dy-tab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 3px;
  background: var(--brand);
}
.tab-count {
  font-size: 13px;
  font-weight: 600;
  color: var(--muted);
  margin-left: 4px;
}
.dy-tab.active .tab-count { color: var(--brand); }

.tab-body {
  margin: 18px 20px 0;
  padding: 20px;
  border-radius: 0;
}

/* 我的作品：抖音式缩略图网格 */
.works-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}
.work-card {
  cursor: pointer;
  border: 1px solid var(--line);
  background: #fff;
  transition: box-shadow 0.2s;
}
.work-card:hover {
  box-shadow: 0 8px 22px rgba(200, 22, 29, 0.14);
}
.work-card:hover .work-cover :deep(img) {
  transform: scale(1.05);
}
.work-cover {
  aspect-ratio: 4 / 3;
  overflow: hidden;
}
.work-cover :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.work-title {
  font-size: 14px;
  font-weight: 600;
  color: #212529;
  padding: 10px 12px 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.work-sub {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  padding: 0 12px 10px;
  font-size: 12px;
  color: var(--muted);
}
.work-price {
  color: var(--brand);
  font-size: 15px;
  font-weight: 700;
}

.advice .metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.advice .metrics div {
  background: var(--brand-light);
  padding: 12px;
  text-align: center;
}

.advice b {
  display: block;
  font-size: 20px;
  color: var(--brand);
}

.advice span {
  font-size: 12px;
  color: var(--muted);
}

.advice-text {
  line-height: 1.9;
  color: #343a40;
}

.addr-head {
  margin-bottom: 12px;
}

.tab-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.farmer-form {
  max-width: 640px;
}
</style>
