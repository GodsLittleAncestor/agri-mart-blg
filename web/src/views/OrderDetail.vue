<template>
  <div v-loading="loading" class="page">
    <el-breadcrumb separator="/" style="margin-bottom: 16px">
      <el-breadcrumb-item :to="{ path: '/mine' }">我的</el-breadcrumb-item>
      <el-breadcrumb-item>订单详情</el-breadcrumb-item>
    </el-breadcrumb>

    <template v-if="data">
      <div class="card head">
        <div>
          <div class="title">订单 #{{ data.purchase.purchaseId }}</div>
          <div class="muted">下单时间 {{ data.purchase.createTime }} · 收货地址 {{ data.purchase.address }}</div>
        </div>
        <div class="right">
          <el-tag :type="data.purchase.purchaseStatus === 2 ? 'success' : 'warning'" effect="plain">
            {{ data.purchase.purchaseStatus === 2 ? '已完成' : '待发货' }}
          </el-tag>
          <div class="total">¥{{ data.purchase.totalPrice }}</div>
        </div>
      </div>

      <div class="card">
        <div class="block-title">商品明细</div>
        <el-table :data="data.details" size="large">
          <el-table-column label="商品">
            <template #default="{ row }">
              <router-link :to="'/product/' + row.order_id" class="link">{{ row.title }}</router-link>
            </template>
          </el-table-column>
          <el-table-column prop="farmer_name" label="农户" width="140" />
          <el-table-column prop="unin_price" label="单价" width="120" />
          <el-table-column prop="count" label="数量" width="90" />
          <el-table-column prop="sum_price" label="小计" width="120" />
        </el-table>
      </div>

      <div class="card">
        <div class="block-head">
          <div class="block-title">这一单的营养卡片</div>
          <div>
            <el-button size="small" text type="success" @click="$router.push('/nutrition')">食材营养库</el-button>
            <el-button size="small" type="success" plain @click="loadAdvice">生成 / 查看</el-button>
          </div>
        </div>
        <div v-if="advice" class="advice">
          <div class="metrics">
            <div><b>{{ advice.energy }}</b><span>千卡</span></div>
            <div><b>{{ advice.protein }}</b><span>蛋白质(g)</span></div>
            <div><b>{{ advice.fiber }}</b><span>膳食纤维(g)</span></div>
            <div><b>{{ advice.varietyCount }}</b><span>食材种类</span></div>
          </div>
          <p class="advice-text">{{ advice.adviceText }}</p>
        </div>
        <div v-else class="muted">点击右上角按钮，按食材营养库算一次</div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { get } from '../api'

const route = useRoute()
const data = ref(null)
const advice = ref(null)
const loading = ref(true)

async function loadAdvice() {
  const res = await get('/api/nutrition/advice/' + route.params.id)
  advice.value = res.data
}

onMounted(async () => {
  try {
    const res = await get('/api/trade/purchase/' + route.params.id)
    data.value = res.data
    if (data.value.purchase.purchaseStatus === 2) {
      loadAdvice()
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 6px;
}

.right {
  text-align: right;
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
}

.total {
  font-size: 24px;
  font-weight: 800;
  color: #e03131;
}

.block-title {
  font-weight: 700;
  margin-bottom: 12px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.link {
  color: var(--brand);
}

.metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 14px;
}

.metrics div {
  background: var(--brand-light);
  border-radius: 10px;
  padding: 12px;
  text-align: center;
}

.metrics b {
  display: block;
  font-size: 20px;
  color: var(--brand);
}

.metrics span {
  font-size: 12px;
  color: var(--muted);
}

.advice-text {
  line-height: 1.9;
  color: #343a40;
}
</style>
