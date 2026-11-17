<template>
  <div class="page">
    <h2 class="section-title">购物车</h2>
    <div v-loading="loading" class="card">
      <el-table :data="list" size="large">
        <el-table-column label="商品">
          <template #default="{ row }">{{ row.title }}</template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" width="160">
          <template #default="{ row }">
            <el-input-number v-model="row.count" :min="1" size="small" @change="(v) => change(row, v)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="140">
          <template #default="{ row }">¥{{ (row.price * row.count).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!list.length" class="empty">购物车是空的</div>

      <div v-if="list.length" class="foot">
        <div class="total">合计：<span class="price">¥{{ total }}</span></div>
        <div class="addr">
          <el-select v-model="address" placeholder="选择收货地址" style="width: 320px">
            <el-option v-for="a in addresses" :key="a.id"
                       :label="a.consignee + ' ' + a.phone + ' ' + a.addressDetail" :value="a.addressDetail" />
          </el-select>
          <el-button type="success" @click="checkout">去结算</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { get, post, put, del } from '../api'

const router = useRouter()
const list = ref([])
const addresses = ref([])
const address = ref('')
const loading = ref(true)

const total = computed(() =>
  list.value.reduce((s, r) => s + Number(r.price) * Number(r.count), 0).toFixed(2)
)

async function load() {
  loading.value = true
  try {
    const [c, a] = await Promise.all([get('/api/cart/list'), get('/api/address/list')])
    list.value = c.data || []
    addresses.value = a.data || []
    if (addresses.value.length && !address.value) {
      const def = addresses.value.find((x) => x.isDefault === 1) || addresses.value[0]
      address.value = def.addressDetail
    }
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

async function checkout() {
  if (!address.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  const res = await post('/api/trade/checkout', { address: address.value })
  ElMessage.success('下单成功，订单号 ' + res.data)
  router.push('/mine')
}

onMounted(load)
</script>

<style scoped>
.foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
}

.total {
  font-size: 16px;
}

.total .price {
  font-size: 24px;
}

.addr {
  display: flex;
  gap: 12px;
}
</style>
