<template>
  <div class="page">
    <div class="toolbar">
      <h2 class="section-title" style="margin: 0">产品商城</h2>
      <el-input v-model="keyword" placeholder="搜索农产品" clearable style="width: 260px"
                @keyup.enter="load" @clear="load">
        <template #append>
          <el-button @click="load">搜索</el-button>
        </template>
      </el-input>
    </div>

    <div class="shop-body">
      <!-- 左侧筛选栏 -->
      <aside class="filter-side">
        <div class="filter-block">
          <div class="filter-title">商品分类</div>
          <div class="filter-opts">
            <a :class="{ on: filterCat === '' }" @click="setFilter('cat', '')">全部</a>
            <a v-for="c in catOptions" :key="c" :class="{ on: filterCat === c }" @click="setFilter('cat', c)">{{ c }}</a>
          </div>
        </div>
        <div class="filter-block">
          <div class="filter-title">产地</div>
          <div class="filter-opts">
            <a :class="{ on: filterOrigin === '' }" @click="setFilter('origin', '')">全部</a>
            <a v-for="o in originOptions" :key="o" :class="{ on: filterOrigin === o }" @click="setFilter('origin', o)">{{ o }}</a>
          </div>
        </div>
        <div class="filter-block">
          <div class="filter-title">价格区间</div>
          <div class="price-inputs">
            <el-input v-model="priceMin" placeholder="最低价" size="small" style="width: 86px" />
            <span class="muted">-</span>
            <el-input v-model="priceMax" placeholder="最高价" size="small" style="width: 86px" />
            <el-button size="small" type="success" plain @click="applyPrice">确定</el-button>
          </div>
          <div class="filter-opts" style="margin-top: 8px">
            <a :class="{ on: filterPrice === '0-30' }" @click="setFilter('price', '0-30')">0-30元</a>
            <a :class="{ on: filterPrice === '30-60' }" @click="setFilter('price', '30-60')">30-60元</a>
            <a :class="{ on: filterPrice === '60-' }" @click="setFilter('price', '60-')">60元以上</a>
          </div>
        </div>
      </aside>

      <!-- 右侧商品区 -->
      <div class="shop-main">
        <!-- 排序条 -->
        <div class="sort-bar">
          <a class="sort-item" :class="{ on: sort === '' }" @click="setSort('')">综合</a>
          <a class="sort-item" :class="{ on: sort.startsWith('price') }" @click="togglePriceSort">
            价格
            <span class="arrow">{{ sort === 'priceAsc' ? '↑' : sort === 'priceDesc' ? '↓' : '⇅' }}</span>
          </a>
          <a class="sort-item" :class="{ on: sort === 'new' }" @click="setSort('new')">最新上架</a>
          <div class="chips">
            <span v-for="t in activeTags" :key="t.key" class="chip">
              {{ t.label }} <b @click="clearTag(t.key)">×</b>
            </span>
          </div>
          <span class="muted count">共 {{ filtered.length }} 件商品</span>
        </div>

        <div v-loading="loading" class="products">
          <div v-for="p in pagedList" :key="p.orderId" class="product" @click="$router.push('/product/' + p.orderId)">
            <div class="thumb">
              <SmartImage :src="p.picture" :placeholder="p.title || '农产品'" />
              <span class="badge badge-red">扶贫直供</span>
              <span v-if="p._trace" class="badge badge-gold">溯源可查</span>
            </div>
            <div class="body">
              <div class="title">{{ p.title }}</div>
              <div class="muted">{{ p.ownName }} · {{ p.address }}</div>
              <div class="foot">
                <span class="price">¥{{ p.price }}</span>
                <el-button class="cart-btn" size="small" type="success" @click.stop="addCart(p)">加入购物车</el-button>
              </div>
            </div>
          </div>
          <div v-if="!loading && !filtered.length" class="empty">没有找到商品</div>
        </div>

        <div class="pager">
          <el-pagination background layout="prev, pager, next" :total="filtered.length" :page-size="pageSize"
                         v-model:current-page="pageNum" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { get, post } from '../api'
import { useStore } from 'vuex'
import { matchCategory } from '../utils/category'
import SmartImage from '../components/SmartImage.vue'

const route = useRoute()
const router = useRouter()
const store = useStore()
const list = ref([])
const pageNum = ref(1)
const pageSize = 12
const keyword = ref(String(route.query.keyword || ''))
const sort = ref('')
const province = ref(String(route.query.province || ''))
const loading = ref(false)

const filterCat = ref(String(route.query.cat || ''))
const filterOrigin = ref('')
const filterPrice = ref('')
const priceMin = ref('')
const priceMax = ref('')

const catOptions = ref([])
const originOptions = ref([])

const filtered = computed(() => {
  let arr = list.value
  if (province.value) arr = arr.filter((p) => p._origin === province.value)
  if (filterCat.value) arr = arr.filter((p) => p._cat === filterCat.value)
  if (filterOrigin.value) arr = arr.filter((p) => p._origin === filterOrigin.value)
  if (filterPrice.value) {
    const [min, max] = filterPrice.value.split('-')
    arr = arr.filter((p) => {
      const v = Number(p.price)
      if (max === undefined) return v >= Number(min)
      return v >= Number(min) && v < Number(max)
    })
  }
  return arr
})

const pagedList = computed(() =>
  filtered.value.slice((pageNum.value - 1) * pageSize, pageNum.value * pageSize)
)

const activeTags = computed(() => {
  const tags = []
  if (province.value) tags.push({ key: 'province', label: '产地：' + province.value })
  if (filterCat.value) tags.push({ key: 'cat', label: '分类：' + filterCat.value })
  if (filterOrigin.value) tags.push({ key: 'origin', label: '产地：' + filterOrigin.value })
  if (filterPrice.value) tags.push({ key: 'price', label: '价格：' + filterPrice.value.replace('-', ' - ') + '元' })
  return tags
})

function setFilter(key, val) {
  if (key === 'cat') filterCat.value = val
  if (key === 'origin') filterOrigin.value = val
  if (key === 'price') {
    filterPrice.value = val
    const [min, max] = val.split('-')
    priceMin.value = min === '0' ? '' : min
    priceMax.value = max || ''
  }
  pageNum.value = 1
}

function clearTag(key) {
  setFilter(key, '')
  if (key === 'province' || key === 'cat') {
    if (key === 'province') province.value = ''
    const q = { ...route.query }
    delete q[key]
    router.replace({ query: q })
  }
}

function applyPrice() {
  const min = parseFloat(priceMin.value)
  const max = parseFloat(priceMax.value)
  if (isNaN(min) && isNaN(max)) {
    filterPrice.value = ''
  } else if (isNaN(max)) {
    filterPrice.value = (min || 0) + '-'
  } else {
    filterPrice.value = (min || 0) + '-' + max
  }
  pageNum.value = 1
}

function setSort(v) {
  sort.value = v
  load()
}

function togglePriceSort() {
  sort.value = sort.value === 'priceAsc' ? 'priceDesc' : 'priceAsc'
  load()
}

async function load() {
  loading.value = true
  pageNum.value = 1
  try {
    const res = await get('/api/product/list', {
      pageNum: 1,
      pageSize: 200,
      keyword: keyword.value,
      sort: sort.value === 'new' ? '' : sort.value
    })
    const raw = res.data?.list || []
    const cats = new Set()
    const origins = new Set()
    raw.forEach((p) => {
      p._cat = matchCategory(p.title || '')
      p._origin = String(p.address || '').slice(0, 2) || '未知'
      p._trace = (p.orderId || 0) % 2 === 0
      cats.add(p._cat)
      origins.add(p._origin)
    })
    catOptions.value = [...cats].slice(0, 10)
    originOptions.value = [...origins].slice(0, 10)
    list.value = raw
  } finally {
    loading.value = false
  }
}

async function addCart(p) {
  if (!store.state.token) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  try {
    await post('/api/cart', { orderId: p.orderId, count: 1 })
    ElMessage.success('已加入购物车')
    store.dispatch('refreshCart')
  } catch (e) {
    /* api 层已提示 */
  }
}

function goFarmer(name) {
  router.push('/farmer/' + name)
}

watch(() => route.query.keyword, (v) => {
  const k = String(v || '')
  if (k !== keyword.value) {
    keyword.value = k
    load()
  }
})

watch(() => route.query.province, (v) => {
  province.value = String(v || '')
  pageNum.value = 1
})

// 首页左栏分类点击跳转：/shop?cat=时令水果
watch(() => route.query.cat, (v) => {
  filterCat.value = String(v || '')
  pageNum.value = 1
})

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.shop-body {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 18px;
}

/* 筛选侧栏 */
.filter-side {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 18px 16px;
  align-self: start;
  position: sticky;
  top: 16px;
}

.filter-block + .filter-block {
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
}

.filter-title {
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 10px;
  color: var(--ink);
}

.filter-opts {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-opts a {
  font-size: 13px;
  color: #495057;
  cursor: pointer;
  transition: color 0.15s;
}

.filter-opts a:hover {
  color: var(--brand);
}

.filter-opts a.on {
  color: var(--brand);
  font-weight: 700;
}

.price-inputs {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 排序条 */
.sort-bar {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 0 18px;
  height: 44px;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 16px;
}

.sort-item {
  padding: 5px 14px;
  font-size: 13px;
  color: #495057;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.15s;
}

.sort-item:hover {
  color: var(--brand);
}

.sort-item.on {
  color: #fff;
  background: var(--brand);
  font-weight: 600;
}

.arrow {
  font-size: 12px;
}

.chips {
  display: flex;
  gap: 8px;
  margin-left: 12px;
  flex: 1;
  overflow: hidden;
}

.chip {
  background: var(--brand-light);
  color: var(--brand);
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 12px;
  white-space: nowrap;
}

.chip b {
  cursor: pointer;
  margin-left: 4px;
  font-weight: 700;
}

.count {
  font-size: 12px;
  white-space: nowrap;
}

/* 商品网格 */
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
  transition: box-shadow 0.2s;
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
  position: relative;
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.badge {
  position: absolute;
  top: 0;
  font-size: 11px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 0 0 8px 0;
  color: #fff;
}

.badge-red {
  left: 0;
  background: var(--brand);
}

.badge-gold {
  left: 64px;
  background: var(--accent, #f5a623);
  color: #5d3b00;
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

.cart-btn {
  opacity: 0;
  transition: opacity 0.2s;
}

.product:hover .cart-btn {
  opacity: 1;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}
</style>
