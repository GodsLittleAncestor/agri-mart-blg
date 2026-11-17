<template>
  <div v-loading="loading" class="page">
    <el-breadcrumb separator="/" style="margin-bottom: 18px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/shop' }">商城</el-breadcrumb-item>
      <el-breadcrumb-item>{{ product.title }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="detail">
      <div class="gallery card">
        <div class="big">
          <SmartImage :src="product.picture" :placeholder="product.title" />
        </div>
      </div>

      <div class="info">
        <h1>{{ product.title }}</h1>
        <p class="muted">{{ product.content }}</p>
        <div class="price-row">
          <span class="price big">¥{{ product.price }}</span>
          <span class="muted">{{ slot ? '/ ' + slot.slot.unit : '' }}</span>
        </div>

        <!-- 档期卡 -->
        <div v-if="slot" class="block slot-card">
          <div class="block-head">
            <span class="tag-soft">本季档期</span>
            <span class="countdown">{{ slotText }}</span>
          </div>
          <div class="slot-line">
            <span>开订 {{ fmt(slot.slot.slotOpen) }}</span>
            <span>截止 {{ fmt(slot.slot.slotClose) }}</span>
            <span>上市 {{ fmt(slot.slot.shipStart) }}</span>
          </div>
          <div class="slot-foot">
            <div>
              <span class="price">定价金 ¥{{ depositPreview() }}</span>
              <span class="muted">（定金比例 {{ (slot.slot.depositRate * 100).toFixed(0) }}%）</span>
            </div>
            <div class="muted">剩 {{ slot.remain }} 份</div>
          </div>
          <div class="buy">
            <el-input-number v-model="count" :min="1" :max="Math.max(slot.remain, 1)" />
            <el-button type="success" :disabled="slot.phase !== 'onSale'" @click="presale">
              {{ slot.phase === 'onSale' ? '立即预定' : slot.phase === 'notOpen' ? '还未开订' : '本季已截止' }}
            </el-button>
          </div>
        </div>

        <!-- 溯源摘要 -->
        <div v-if="trace" class="block">
          <div class="block-head">
            <span class="tag-soft">产地溯源</span>
            <el-button text type="success" @click="$router.push('/trace/' + trace.batch.batchNo)">查看完整溯源</el-button>
          </div>
          <div class="trace-grid">
            <div class="trace-meta">
              <div><b>{{ trace.batch.origin }}</b></div>
              <div class="muted">批次 {{ trace.batch.batchNo }} · 共 {{ trace.nodeTotal }} 个节点</div>
              <div class="climate">
                <span>海拔 {{ trace.batch.altitude }}m</span>
                <span>年均温 {{ trace.batch.avgTemp }}℃</span>
                <span>年降水 {{ trace.batch.rainfall }}mm</span>
              </div>
              <div class="climate-note">{{ trace.batch.climateNote }}</div>
            </div>
            <div class="trace-nodes">
              <div v-for="n in trace.nodes" :key="n.node.nodeId" class="trace-node">
                <span class="dot"></span>
                <div>
                  <div class="node-title">{{ n.typeName }} · {{ n.node.startDate }}</div>
                  <div class="muted small">{{ n.node.title }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 农户卡 -->
        <div v-if="farmer" class="block farmer-card">
          <el-avatar :size="52" :src="farmerUser?.avatar">
            {{ (farmer.realName || farmer.farmerName).slice(0, 1) }}
          </el-avatar>
          <div class="farmer-info">
            <div class="farmer-name">
              {{ farmer.realName || farmer.farmerName }}
              <el-tag v-if="farmer.level" size="small" type="success" effect="plain">{{ farmer.level }} 级</el-tag>
            </div>
            <div class="muted">{{ farmer.origin }} · {{ farmer.cropCategory }} · {{ farmer.landArea }} 亩</div>
          </div>
          <el-button plain @click="$router.push('/farmer/' + product.ownName)">进入农户主页</el-button>
        </div>

        <div class="actions">
          <el-button size="large" @click="addCart">加入购物车</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../api'
import SmartImage from '../components/SmartImage.vue'

const route = useRoute()
const router = useRouter()
const product = ref({})
const slot = ref(null)
const trace = ref(null)
const farmer = ref(null)
const farmerUser = ref(null)
const count = ref(1)
const loading = ref(true)

const slotText = computed(() => {
  if (!slot.value) return ''
  if (slot.value.phase === 'onSale') return '距上市 ' + slot.value.daysToShip + ' 天'
  if (slot.value.phase === 'notOpen') return '即将开订'
  if (slot.value.phase === 'closed') return '已截止，待上市'
  return '已上市'
})

function fmt(v) {
  return v ? String(v).slice(0, 10) : '-'
}

function depositPreview() {
  if (!slot.value) return '0.00'
  return (product.value.price * count.value * slot.value.slot.depositRate).toFixed(2)
}

async function presale() {
  if (!localStorage.getItem('token')) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  try {
    const { value } = await ElMessageBox.prompt('请填写收货地址', '确认预定', {
      inputValue: '四川省成都市武侯区天府大道 1 号',
      confirmButtonText: '提交预定',
      cancelButtonText: '再看看'
    })
    const res = await post('/api/season/presale', {
      slotId: slot.value.slot.slotId,
      count: count.value,
      address: value
    })
    const presaleId = res.data.presaleId
    await ElMessageBox.confirm(
      `预定成功，需支付定金 ¥${res.data.depositAmount}，是否现在支付？`,
      '支付定金',
      { confirmButtonText: '立即支付', cancelButtonText: '稍后支付' }
    )
    await post(`/api/season/presale/${presaleId}/deposit`)
    ElMessage.success('定金支付成功，可在「我的」查看预定')
    router.push('/mine')
  } catch (e) {
    /* 用户取消 */
  }
}

async function addCart() {
  if (!localStorage.getItem('token')) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  await post('/api/cart', { orderId: product.value.orderId, count: count.value })
  ElMessage.success('已加入购物车')
}

onMounted(async () => {
  try {
    const res = await get('/api/product/detail/' + route.params.id)
    product.value = res.data
    const [cal, tr] = await Promise.all([
      get('/api/season/calendar'),
      get('/api/trace/summary/' + route.params.id).catch(() => ({ data: null }))
    ])
    slot.value = (cal.data || []).find((x) => x.slot.orderId === product.value.orderId) || null
    trace.value = tr.data
    const home = await get('/api/farmer/home/' + product.value.ownName).catch(() => ({ data: null }))
    farmer.value = home.data?.profile || null
    farmerUser.value = home.data?.user || null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.detail {
  display: grid;
  grid-template-columns: 460px 1fr;
  gap: 28px;
}

.gallery .big {
  height: 420px;
  border-radius: 10px;
  background: var(--brand-light);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
  color: var(--brand);
  font-weight: 800;
  overflow: hidden;
}

.gallery .big img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info h1 {
  font-size: 26px;
  margin: 0 0 10px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin: 18px 0;
}

.price.big {
  font-size: 32px;
}

.block {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 16px 18px;
  margin-bottom: 16px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.slot-card {
  border-color: #c3e6cb;
  background: #f8fdf9;
}

.countdown {
  color: var(--warn);
  font-size: 13px;
}

.slot-line {
  display: flex;
  gap: 18px;
  font-size: 13px;
  color: #495057;
  margin-bottom: 12px;
}

.slot-foot {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 14px;
}

.buy {
  display: flex;
  gap: 12px;
}

.trace-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.climate {
  display: flex;
  gap: 12px;
  margin: 10px 0;
  font-size: 13px;
  color: #495057;
}

.climate span {
  background: #f1f3f5;
  padding: 4px 10px;
  border-radius: 6px;
}

.climate-note {
  font-size: 13px;
  color: var(--brand);
  line-height: 1.6;
}

.trace-nodes {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.trace-node {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--brand);
  margin-top: 6px;
}

.node-title {
  font-size: 14px;
  font-weight: 600;
}

.small {
  font-size: 12px;
}

.farmer-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.farmer-info {
  flex: 1;
}

.farmer-name {
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.actions {
  display: flex;
  gap: 12px;
}
</style>
