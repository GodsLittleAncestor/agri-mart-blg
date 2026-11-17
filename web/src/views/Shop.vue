<template>
  <div class="page">
    <div class="toolbar">
      <h2 class="section-title" style="margin: 0">商城</h2>
      <el-input v-model="keyword" placeholder="搜索农产品" clearable style="width: 260px"
                @keyup.enter="load" @clear="load">
        <template #append>
          <el-button @click="load">搜索</el-button>
        </template>
      </el-input>
      <el-select v-model="sort" style="width: 140px" @change="load">
        <el-option label="最新上架" value="" />
        <el-option label="价格从低到高" value="priceAsc" />
        <el-option label="价格从高到低" value="priceDesc" />
      </el-select>
    </div>

    <div v-loading="loading" class="products">
      <div v-for="p in list" :key="p.orderId" class="product" @click="$router.push('/product/' + p.orderId)">
        <div class="thumb">
          <SmartImage :src="p.picture" :placeholder="p.title || '农产品'" />
        </div>
        <div class="body">
          <div class="title">{{ p.title }}</div>
          <div class="muted">{{ p.ownName }} · {{ p.address }}</div>
          <div class="foot">
            <span class="price">¥{{ p.price }}</span>
            <el-button size="small" text type="success" @click.stop="goFarmer(p.ownName)">进农户主页</el-button>
          </div>
        </div>
      </div>
      <div v-if="!loading && !list.length" class="empty">没有找到商品</div>
    </div>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                     v-model:current-page="pageNum" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { get } from '../api'
import SmartImage from '../components/SmartImage.vue'

const router = useRouter()
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 12
const keyword = ref('')
const sort = ref('')
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/product/list', {
      pageNum: pageNum.value,
      pageSize,
      keyword: keyword.value,
      sort: sort.value
    })
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function goFarmer(name) {
  router.push('/farmer/' + name)
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.products {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  min-height: 200px;
}

.product {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.product:hover {
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.08);
}

.thumb {
  height: 160px;
  background: var(--brand-light);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand);
  font-size: 30px;
  font-weight: 800;
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.body {
  padding: 14px;
}

.title {
  font-weight: 600;
  margin-bottom: 8px;
  height: 44px;
  overflow: hidden;
}

.foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}
</style>
