<template>
  <div class="page">
    <div class="head card">
      <el-avatar :size="64">{{ (user?.nickName || 'U').slice(0, 1) }}</el-avatar>
      <div class="head-info">
        <div class="name">
          {{ user?.nickName }}
          <el-tag v-if="user?.farmerLevel" type="success" effect="plain">{{ user.farmerLevel }} 级农户</el-tag>
          <el-tag v-else-if="user?.role === 'expert'" type="warning" effect="plain">专家</el-tag>
          <el-tag v-else type="info" effect="plain">买家</el-tag>
        </div>
        <div class="muted">账号 {{ user?.userName }} · {{ user?.realName || '未填写实名' }}</div>
      </div>
      <el-button plain @click="$router.push('/workbench')" v-if="user?.farmer">农户工作台</el-button>
    </div>

    <el-tabs v-model="tab" class="tabs">
      <el-tab-pane label="我的预定" name="presale">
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
      </el-tab-pane>

      <el-tab-pane label="我的订单" name="purchase">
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
      </el-tab-pane>

      <el-tab-pane label="收货地址" name="address">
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
      </el-tab-pane>

      <el-tab-pane label="我的提问" name="question">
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
      </el-tab-pane>

      <el-tab-pane label="营养报告" name="nutrition">
        <div class="tab-toolbar">
          <span class="muted">每笔订单完成后按食材营养库自动计算</span>
          <el-button size="small" text type="success" @click="$router.push('/nutrition')">浏览食材营养库<ArrowRight :size="13" style="vertical-align: -2px" /></el-button>
        </div>
        <el-table :data="advices" size="large">
          <el-table-column prop="purchaseId" label="关联订单" width="110" />
          <el-table-column label="热量" width="100">
            <template #default="{ row }">{{ row.energy }} 千卡</template>
          </el-table-column>
          <el-table-column label="蛋白质" width="110">
            <template #default="{ row }">{{ row.protein }} g</template>
          </el-table-column>
          <el-table-column label="膳食纤维" width="110">
            <template #default="{ row }">{{ row.fiber }} g</template>
          </el-table-column>
          <el-table-column label="食材种类" width="100">
            <template #default="{ row }">{{ row.varietyCount }} 种</template>
          </el-table-column>
          <el-table-column prop="adviceText" label="膳食建议" min-width="220" />
        </el-table>
        <div v-if="!advices.length" class="empty">订单完成后会自动生成营养报告</div>
      </el-tab-pane>

      <el-tab-pane label="农户认证" name="farmer">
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
      </el-tab-pane>
    </el-tabs>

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
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, del } from '../api'
import { ArrowRight } from 'lucide-vue-next'

const store = useStore()
const user = computed(() => store.state.user)
const tab = ref('presale')
const presales = ref([])
const purchases = ref([])
const addresses = ref([])
const rules = ref([])
const profile = ref(null)
const advice = ref(null)
const adviceVisible = ref(false)
const myQuestions = ref([])
const advices = ref([])
const addrVisible = ref(false)
const addrForm = reactive({ id: null, consignee: '', phone: '', addressDetail: '', isDefault: 0 })
const form = reactive({
  realName: '', phone: '', origin: '', landArea: 0, cropCategory: '',
  years: 0, annualOutput: 0, assets: '', insurance: 0, debt: 0
})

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
  get('/api/nutrition/history').then((res) => { advices.value = res.data || [] }).catch(() => {})
  try {
    const prof = await get('/api/farmer/profile')
    profile.value = prof.data
    Object.assign(form, prof.data)
    form.insurance = prof.data.insurance || 0
  } catch (e) {
    profile.value = null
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
.head {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.head-info {
  flex: 1;
}

.name {
  font-size: 20px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.tabs {
  background: #fff;
  border-radius: 12px;
  padding: 8px 20px 20px;
  border: 1px solid var(--line);
}

.advice .metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.advice .metrics div {
  background: var(--brand-light);
  border-radius: 10px;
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
