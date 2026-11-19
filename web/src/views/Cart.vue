<template>
  <div class="page cart-page">
    <h2 class="section-title">购物车</h2>

    <div v-loading="loading" class="card">
      <template v-if="list.length">
        <div class="cart-head">
          <div class="col-check">
            <el-checkbox v-model="allChecked" @change="toggleAll">全选</el-checkbox>
          </div>
          <div class="col-goods">商品</div>
          <div class="col-price">单价</div>
          <div class="col-count">数量</div>
          <div class="col-subtotal">小计</div>
          <div class="col-op">操作</div>
        </div>

        <div v-for="row in list" :key="row.shopping_id" class="cart-row">
          <div class="col-check">
            <el-checkbox v-model="row._checked" />
          </div>
          <div class="col-goods">
            <div class="goods-thumb" @click="$router.push('/product/' + row.orderId)">
              <SmartImage :src="row.picture || ''" :placeholder="row.title" />
            </div>
            <div class="goods-title" @click="$router.push('/product/' + row.orderId)">{{ row.title }}</div>
          </div>
          <div class="col-price">¥{{ row.price }}</div>
          <div class="col-count">
            <el-input-number v-model="row.count" :min="1" size="small" @change="(v) => change(row, v)" />
          </div>
          <div class="col-subtotal price">¥{{ (row.price * row.count).toFixed(2) }}</div>
          <div class="col-op">
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
          </div>
        </div>
      </template>

      <div v-if="!loading && !list.length" class="empty empty-cart">
        <p>购物车还是空的</p>
        <el-button type="success" @click="$router.push('/shop')">去逛逛</el-button>
      </div>
    </div>

    <!-- 吸底结算栏 -->
    <div v-if="list.length" class="settle-bar">
      <div class="page settle-inner">
        <div class="settle-left">
          <el-checkbox v-model="allChecked" @change="toggleAll">全选</el-checkbox>
          <el-button text type="danger" :disabled="!checkedCount" @click="removeChecked">删除选中</el-button>
        </div>
        <div class="settle-right">
          <span class="muted">已选 <b class="hl">{{ checkedCount }}</b> 件商品</span>
          <span class="total">合计：<span class="price">¥{{ checkedTotal }}</span></span>
          <el-button type="success" size="large" :disabled="!checkedCount" @click="goCheckout">
            去结算
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, put, del } from '../api'
import SmartImage from '../components/SmartImage.vue'

const router = useRouter()
const list = ref([])
const loading = ref(true)

const checkedRows = computed(() => list.value.filter((r) => r._checked))
const checkedCount = computed(() => checkedRows.value.reduce((s, r) => s + Number(r.count), 0))
const checkedTotal = computed(() =>
  checkedRows.value.reduce((s, r) => s + Number(r.price) * Number(r.count), 0).toFixed(2)
)

const allChecked = computed({
  get: () => list.value.length > 0 && list.value.every((r) => r._checked),
  set: () => {}
})

function toggleAll(v) {
  list.value.forEach((r) => (r._checked = !!v))
}

async function load() {
  loading.value = true
  try {
    const c = await get('/api/cart/list')
    list.value = (c.data || []).map((r) => ({ ...r, _checked: true }))
  } finally {
    loading.value = false
  }
}

async function change(row, v) {
  await put('/api/cart/' + row.shopping_id + '?count=' + v)
}

async function remove(row) {
  await del('/api/cart/' + row.shopping_id)
  ElMessage.success('已删除')
  load()
}

async function removeChecked() {
  const rows = checkedRows.value
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${rows.length} 种商品吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  for (const r of rows) {
    await del('/api/cart/' + r.shopping_id)
  }
  ElMessage.success('已删除')
  load()
}

function goCheckout() {
  router.push('/checkout')
}

onMounted(load)
</script>

<style scoped>
.cart-page {
  padding-bottom: 90px;
}

.cart-head,
.cart-row {
  display: grid;
  grid-template-columns: 70px 1fr 110px 150px 130px 80px;
  align-items: center;
  padding: 14px 18px;
}

.cart-head {
  background: #faf7f0;
  border-bottom: 1px solid var(--line);
  border-radius: 12px 12px 0 0;
  font-size: 13px;
  color: #6b7280;
}

.cart-row {
  border-bottom: 1px solid var(--line);
}

.cart-row:last-child {
  border-bottom: none;
}

.col-goods {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.goods-thumb {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
  border: 1px solid var(--line);
}

.goods-title {
  font-weight: 600;
  cursor: pointer;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.goods-title:hover {
  color: var(--brand);
}

.col-price,
.col-subtotal {
  font-size: 14px;
}

.col-subtotal {
  font-weight: 700;
}

.empty-cart {
  padding: 50px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

/* 吸底结算栏 */
.settle-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  border-top: 1px solid var(--line);
  box-shadow: 0 -4px 16px rgba(0, 0, 0, 0.06);
  z-index: 50;
}

.settle-inner {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.settle-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.settle-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.hl {
  color: var(--brand);
}

.total .price {
  font-size: 24px;
}
</style>
