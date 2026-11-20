<template>
  <div class="page checkout-page">
    <!-- 步骤条 -->
    <el-steps :active="step" align-center finish-status="success" class="steps">
      <el-step title="我的购物车" />
      <el-step title="确认订单" />
      <el-step title="提交成功" />
    </el-steps>

    <!-- 确认订单 -->
    <template v-if="step === 1">
      <!-- 地址卡片 -->
      <div class="card block">
        <div class="block-head-row">
          <div class="section-title" style="margin: 0">收货地址</div>
          <el-button text type="success" @click="showAddAddr = !showAddAddr">
            {{ showAddAddr ? '收起' : '+ 新增地址' }}
          </el-button>
        </div>

        <div v-if="addresses.length" class="addr-grid">
          <div v-for="a in addresses" :key="a.id" class="addr-card"
               :class="{ on: address === a.addressDetail }" @click="address = a.addressDetail">
            <div class="addr-top">
              <b>{{ a.consignee }}</b>
              <span class="muted">{{ a.phone }}</span>
              <span v-if="a.isDefault === 1" class="default-tag">默认</span>
            </div>
            <div class="addr-detail">{{ a.addressDetail }}</div>
          </div>
        </div>
        <div v-else class="muted">还没有收货地址，请在下方新增</div>

        <div v-if="showAddAddr" class="add-addr">
          <el-form :model="addrForm" label-width="80px" style="max-width: 480px">
            <el-form-item label="收货人">
              <el-input v-model="addrForm.consignee" placeholder="收货人姓名" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="addrForm.phone" placeholder="联系电话" />
            </el-form-item>
            <el-form-item label="详细地址">
              <el-input v-model="addrForm.addressDetail" type="textarea" :rows="2" placeholder="省市区 + 详细地址" />
            </el-form-item>
            <el-form-item label="">
              <el-checkbox v-model="addrForm.isDefault">设为默认地址</el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button type="success" @click="addAddress">保存地址</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- 商品清单 -->
      <div class="card block">
        <div class="section-title" style="margin-bottom: 12px">商品清单</div>
        <div v-for="row in list" :key="row.shopping_id" class="goods-row">
          <div class="goods-thumb">
            <SmartImage :src="row.picture || ''" :placeholder="row.title" />
          </div>
          <div class="goods-title">{{ row.title }}</div>
          <div class="goods-price">¥{{ row.price }} × {{ row.count }}</div>
          <div class="goods-sub price">¥{{ (row.price * row.count).toFixed(2) }}</div>
        </div>
        <div v-if="!list.length" class="empty">
          购物车是空的
          <el-button text type="success" @click="$router.push('/shop')">去逛逛</el-button>
        </div>
      </div>

      <!-- 金额汇总 + 提交 -->
      <div v-if="list.length" class="card summary">
        <div class="summary-line"><span>商品总价</span><span>¥{{ totalPrice }}</span></div>
        <div class="summary-line"><span>运费</span><span class="free">免运费 · 产地直发</span></div>
        <div class="summary-line payable">
          <span>应付总额</span><span class="price">¥{{ totalPrice }}</span>
        </div>
        <div class="summary-actions">
          <el-button size="large" @click="$router.push('/cart')">返回购物车</el-button>
          <el-button type="success" size="large" :loading="submitting" @click="submit">提交订单</el-button>
        </div>
      </div>
    </template>

    <!-- 提交成功 -->
    <div v-if="step === 2" class="card success-card">
      <div class="success-icon">✓</div>
      <h2>订单提交成功</h2>
      <p class="muted">订单号：<b class="order-no">{{ orderNo }}</b></p>
      <p class="muted">商品将由产地直发，可在「我的」中查看订单进度</p>
      <div class="success-actions">
        <el-button @click="$router.push('/shop')">继续购物</el-button>
        <el-button type="success" @click="$router.push('/mine')">查看我的订单</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../api'
import SmartImage from '../components/SmartImage.vue'

const step = ref(1)
const list = ref([])
const addresses = ref([])
const address = ref('')
const showAddAddr = ref(false)
const submitting = ref(false)
const orderNo = ref('')
const addrForm = ref({ consignee: '', phone: '', addressDetail: '', isDefault: false })

const totalPrice = computed(() =>
  list.value.reduce((s, r) => s + Number(r.price) * Number(r.count), 0).toFixed(2)
)

async function load() {
  const [c, a] = await Promise.all([get('/api/cart/list'), get('/api/address/list')])
  list.value = c.data || []
  addresses.value = a.data || []
  if (addresses.value.length && !address.value) {
    const def = addresses.value.find((x) => x.isDefault === 1) || addresses.value[0]
    address.value = def.addressDetail
  }
  if (!list.value.length) {
    ElMessage.warning('购物车是空的，先去逛逛吧')
  }
}

async function addAddress() {
  const f = addrForm.value
  if (!f.consignee || !f.phone || !f.addressDetail) {
    ElMessage.warning('请完整填写收货人、电话和地址')
    return
  }
  await post('/api/address', {
    consignee: f.consignee,
    phone: f.phone,
    addressDetail: f.addressDetail,
    isDefault: f.isDefault ? 1 : 0
  })
  ElMessage.success('地址已保存')
  addrForm.value = { consignee: '', phone: '', addressDetail: '', isDefault: false }
  showAddAddr.value = false
  load()
}

async function submit() {
  if (!address.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  submitting.value = true
  try {
    const res = await post('/api/trade/checkout', { address: address.value })
    orderNo.value = res.data
    step.value = 2
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.checkout-page {
  max-width: 1400px;
}

.steps {
  margin: 10px 0 28px;
}

.block {
  margin-bottom: 20px;
  padding: 20px 24px;
}

.block-head-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

/* 地址卡片 */
.addr-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.addr-card {
  border: 2px solid var(--line);
  border-radius: 10px;
  padding: 14px 16px;
  cursor: pointer;
  transition: border-color 0.15s;
}

.addr-card.on {
  border-color: var(--brand);
  background: var(--brand-light);
}

.addr-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.default-tag {
  background: var(--brand);
  color: #fff;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 3px;
}

.addr-detail {
  font-size: 13px;
  color: #495057;
  line-height: 1.5;
}

.add-addr {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
}

/* 商品清单 */
.goods-row {
  display: grid;
  grid-template-columns: 72px 1fr 160px 120px;
  gap: 14px;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--line);
}

.goods-row:last-of-type {
  border-bottom: none;
}

.goods-thumb {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--line);
}

.goods-title {
  font-weight: 600;
}

.goods-price {
  color: #6b7280;
  font-size: 13px;
}

.goods-sub {
  text-align: right;
  font-weight: 700;
}

/* 汇总 */
.summary {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  padding: 20px 28px;
}

.summary-line {
  display: flex;
  gap: 40px;
  font-size: 14px;
  color: #495057;
  min-width: 260px;
  justify-content: space-between;
}

.free {
  color: #2f9e44;
}

.payable .price {
  font-size: 26px;
}

.summary-actions {
  margin-top: 12px;
  display: flex;
  gap: 12px;
}

/* 成功页 */
.success-card {
  text-align: center;
  padding: 60px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.success-icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #2f9e44;
  color: #fff;
  font-size: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.order-no {
  color: var(--brand);
}

.success-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}
</style>
