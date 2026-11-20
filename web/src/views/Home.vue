<template>
  <div class="home-page">

    <!-- ========== 顶部三栏：分类筛选 / 商品轮播 / 地区天气节气 ========== -->
    <section class="hero-banner">
      <div class="hero-grid">
        <!-- 左：商品分类（点击跳商城筛选，京东式） -->
        <aside class="hero-cats">
          <div class="cats-head">商品分类</div>
          <a v-for="c in categories" :key="c.name" class="cat-link" @click="goCat(c.name)">
            <component :is="c.icon" :size="16" class="cat-ico" />
            <span class="cat-name">{{ c.name }}</span>
            <ChevronRight :size="13" class="cat-arrow" />
          </a>
        </aside>

        <!-- 中：真实农产品图片轮播 -->
        <el-carousel height="460px" arrow="hover" :interval="4000" class="hero-carousel">
          <el-carousel-item v-for="p in carouselProducts" :key="p.id">
            <div class="hero-slide" @click="goProduct(p.id)">
              <div class="hero-slide-img" :style="{ backgroundImage: `url(${p.img})` }"></div>
              <div class="hero-slide-cap">
                <div class="cap-info">
                  <div class="cap-name">{{ p.name }}</div>
                  <div class="cap-origin"><MapPin :size="12" />{{ p.origin }}</div>
                </div>
                <div class="cap-price">¥<b>{{ p.price }}</b></div>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>

        <!-- 右：当前地区天气 + 最近节气 -->
        <aside class="hero-side">
          <div class="side-block">
            <div class="side-head">
              <MapPin :size="15" class="side-ico" />当前地区
              <el-select v-model="city" size="small" class="city-select">
                <el-option v-for="c in selectOptions" :key="c.name" :label="c.name" :value="c.name" />
              </el-select>
            </div>
            <div v-if="weather" class="weather-main">
              <component :is="weatherMeta.i" :size="38" class="w-ico" />
              <div class="w-temp">{{ weather.temp }}<span>°C</span></div>
              <div class="w-desc">{{ weatherMeta.t }}</div>
              <div class="w-meta">{{ weather.windDir }}风 {{ weather.wind }} km/h · 湿度 {{ weather.humidity }}%</div>
            </div>
            <div v-else class="weather-empty">天气数据加载中…</div>
          </div>
          <div class="side-block">
            <div class="side-head"><Sprout :size="15" class="side-ico" />农时节气</div>
            <div class="term-cur">
              <span class="term-name">{{ termInfo.current }}</span>
              <span class="term-since">{{ termInfo.sinceText }}</span>
            </div>
            <div class="term-next">下一节气「{{ termInfo.next }}」· 还有 {{ termInfo.days }} 天</div>
          </div>
        </aside>
      </div>
    </section>

    <!-- ========== 为你推荐 ========== -->
    <section class="floor-section">
      <div class="recommend-title">
        <Gift :size="19" class="rt-icon" />为你推荐
      </div>
      <div class="product-grid">
        <div v-for="p in productList" :key="p.id" class="product-card" @click="goProduct(p.orderId)">
          <div class="product-img" :style="{ backgroundImage: `url(${p.img})` }">
            <span class="product-tag" :style="{ background: p.tagColor || 'var(--brand-accent)' }">{{ p.tag }}</span>
            <span class="product-img-text">{{ p.shortName }}</span>
          </div>
          <div class="product-info">
            <h4 class="product-name">{{ p.name }}</h4>
            <div class="product-origin"><MapPin :size="11" />{{ p.origin }}</div>
            <div class="product-bottom">
              <div class="product-price"><span class="pp-symbol">¥</span><span class="pp-num">{{ p.price }}</span></div>
              <div class="product-sales">已售 {{ p.sales }}件</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== 3F 扶贫金融 & 行情 ========== -->
    <section class="floor-3-section">
      <div class="floor-3-wrapper">
        <!-- 左侧：扶贫金融专区 -->
        <div class="finance-section">
          <div class="floor-title">
            <h3>
              <span class="floor-badge finance-badge">3F</span>
              扶贫金融服务
              <span class="floor-sub">专项扶贫贷款 · 低息扶持 · 助力农户</span>
            </h3>
            <a class="more-link" @click="$router.push('/finance')">更多金融产品 <ChevronRight :size="14" /></a>
          </div>
          <div class="finance-grid">
            <div v-for="b in financeProducts" :key="b.bankId" class="finance-card">
              <div class="finance-bank">
                <div class="bank-logo" :style="{ background: b.logoBg }">{{ b.logoChar }}</div>
                <div class="bank-info">
                  <h4 class="bank-name">{{ b.bankName }}</h4>
                  <span class="bank-tag">{{ b.productName }}</span>
                </div>
              </div>
              <div class="finance-rate">
                <span class="rate-num">{{ b.rate }}</span><span class="rate-unit">%</span>
                <span class="rate-label">年利率</span>
              </div>
              <div class="finance-desc">最高{{ b.moneyText }} · 最长{{ b.termText }} · {{ b.minLevel }}级起</div>
              <button class="finance-btn" @click="$router.push('/finance')">立即申请</button>
            </div>
          </div>
        </div>

        <!-- 右侧：行情速览 -->
        <div class="market-section">
          <div class="market-header">
            <h3 class="market-title">
              <TrendingUp :size="18" />
              农产品行情速览
            </h3>
            <span class="market-source">数据来源：全国农产品批发市场</span>
          </div>
          <div class="market-list">
            <div v-for="item in marketList" :key="item.name" class="market-item">
              <span class="mk-name">{{ item.name }}</span>
              <span class="mk-price">¥{{ item.price }}<span class="mk-unit">/{{ item.unit }}</span></span>
              <span class="mk-change" :class="item.change > 0 ? 'up' : 'down'">
                <TrendingUp v-if="item.change > 0" :size="12" />
                <TrendingDown v-else :size="12" />
                {{ Math.abs(item.change) }}%
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== 4F 扶贫资讯 & 通知 ========== -->
    <section class="news-section">
      <div class="news-left">
        <div class="news-header">
          <h3 class="news-title"><Newspaper :size="18" />扶贫资讯</h3>
          <a href="#" class="more-link">更多 <ChevronRight :size="14" /></a>
        </div>
        <div class="news-main">
          <div class="news-carousel">
            <div
              v-for="(s, i) in newsSlides"
              :key="i"
              class="news-slide"
              :class="{ active: newsIdx === i }"
              :style="{ backgroundImage: 'url(' + s.img + ')' }"
            ></div>
            <div class="news-dots">
              <span
                v-for="(s, i) in newsSlides"
                :key="i"
                class="news-dot"
                :class="{ on: newsIdx === i }"
                @click="switchNews(i)"
              ></span>
            </div>
          </div>
          <template v-if="newsSlides.length">
            <h4 class="news-title-text">{{ newsSlides[newsIdx].title }}</h4>
            <p class="news-desc">{{ newsSlides[newsIdx].desc }}</p>
          </template>
          <p v-else class="news-desc">资讯内容加载中…</p>
        </div>
        <div class="news-list">
          <a class="news-link" v-for="b in briefList" :key="b.id">{{ b.title }}</a>
        </div>
      </div>

      <div class="news-right">
        <div class="news-header">
          <h3 class="news-title"><Bell :size="18" />扶贫政策 &amp; 通知公告</h3>
          <a href="#" class="more-link">更多 <ChevronRight :size="14" /></a>
        </div>
        <div class="notice-list">
          <div class="notice-item" v-for="n in noticeList" :key="n.id">
            <span class="notice-tag" :class="n.type">{{ n.type === 'policy' ? '政策' : '通知' }}</span>
            <a href="#" class="notice-title-sm">{{ n.title }}</a>
            <span class="notice-date">{{ n.date }}</span>
          </div>
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { get } from '../api'
import { CATEGORIES } from '../utils/category'
import {
  Sparkles, ArrowRight, BookOpen, User, Award, Heart, ShieldCheck,
  Truck, RotateCcw, ChevronRight, MapPin, Star, TrendingUp, TrendingDown,
  Newspaper, Bell, Gift, Sprout,
  Sun, CloudSun, Cloud, CloudFog, CloudDrizzle, CloudRain, CloudSnow, CloudLightning
} from 'lucide-vue-next'

/* ===== 顶部左栏：商品分类 ===== */
const categories = CATEGORIES

function goCat(name) {
  router.push({ path: '/shop', query: { cat: name } })
}

/* ===== 顶部中栏：真实商品轮播 ===== */
const carouselProducts = ref([])

/* ===== 顶部右栏：地区天气 ===== */
const cityOptions = [
  { name: '北京', lat: 39.90, lon: 116.41 }, { name: '上海', lat: 31.23, lon: 121.47 },
  { name: '天津', lat: 39.13, lon: 117.20 }, { name: '重庆', lat: 29.56, lon: 106.55 },
  { name: '广州', lat: 23.13, lon: 113.26 }, { name: '深圳', lat: 22.54, lon: 114.06 },
  { name: '成都', lat: 30.57, lon: 104.07 }, { name: '宜宾', lat: 28.75, lon: 104.64 },
  { name: '杭州', lat: 30.27, lon: 120.16 }, { name: '南京', lat: 32.06, lon: 118.80 },
  { name: '武汉', lat: 30.59, lon: 114.31 }, { name: '西安', lat: 34.34, lon: 108.94 },
  { name: '郑州', lat: 34.75, lon: 113.63 }, { name: '长沙', lat: 28.23, lon: 112.94 },
  { name: '哈尔滨', lat: 45.80, lon: 126.53 }, { name: '长春', lat: 43.90, lon: 125.32 },
  { name: '沈阳', lat: 41.80, lon: 123.43 }, { name: '石家庄', lat: 38.04, lon: 114.51 },
  { name: '太原', lat: 37.87, lon: 112.55 }, { name: '济南', lat: 36.65, lon: 117.12 },
  { name: '青岛', lat: 36.07, lon: 120.38 }, { name: '合肥', lat: 31.82, lon: 117.23 },
  { name: '南昌', lat: 28.68, lon: 115.86 }, { name: '福州', lat: 26.07, lon: 119.30 },
  { name: '昆明', lat: 25.04, lon: 102.71 }, { name: '贵阳', lat: 26.65, lon: 106.63 },
  { name: '南宁', lat: 22.82, lon: 108.37 }, { name: '海口', lat: 20.04, lon: 110.32 },
  { name: '兰州', lat: 36.06, lon: 103.83 }, { name: '西宁', lat: 36.62, lon: 101.78 },
  { name: '银川', lat: 38.49, lon: 106.23 }, { name: '乌鲁木齐', lat: 43.83, lon: 87.62 },
  { name: '拉萨', lat: 29.65, lon: 91.14 }, { name: '呼和浩特', lat: 40.84, lon: 111.75 },
]
const city = ref(localStorage.getItem('rx_city') || '北京')
const weather = ref(null)
// 自动定位到的城市（不在候选列表时动态加入下拉）
const geoCity = ref(null)
const selectOptions = computed(() =>
  geoCity.value && !cityOptions.some((c) => c.name === geoCity.value.name)
    ? [geoCity.value, ...cityOptions]
    : cityOptions
)

/* 自动定位：浏览器定位 → IP定位兜底，均失败则用已保存/默认城市 */
function locate() {
  return new Promise((resolve) => {
    const fallbackIp = async () => {
      try {
        const r = await fetch('https://ipapi.co/json/')
        const j = await r.json()
        if (j && j.latitude && j.longitude) resolve({ lat: j.latitude, lon: j.longitude, name: j.city })
        else resolve(null)
      } catch { resolve(null) }
    }
    if (!navigator.geolocation) return fallbackIp()
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lat: pos.coords.latitude, lon: pos.coords.longitude, name: '' }),
      () => fallbackIp(),
      { timeout: 6000, maximumAge: 1800000 }
    )
  })
}

/* 逆地理：经纬度 → 中文城市名（bigdatacloud 免费接口，无需 Key） */
async function reverseCity(lat, lon) {
  try {
    const r = await fetch(`https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=${lat}&longitude=${lon}&localityLanguage=zh`)
    const j = await r.json()
    return j.city || j.locality || j.principalSubdivision || ''
  } catch { return '' }
}

async function initWeather() {
  // 用户手动选过城市则尊重其选择
  if (localStorage.getItem('rx_city_manual') === '1') {
    loadWeather()
    return
  }
  const pos = await locate()
  if (pos) {
    let name = pos.name || ''
    // IP 定位可能返回英文城市名或省级名称，统一用逆地理接口换中文市名
    if (!name || !/[一-龥]/.test(name) || /省|自治区|Region/.test(name)) {
      name = await reverseCity(pos.lat, pos.lon)
    }
    name = (name || '').replace(/(市|地区|盟|自治州)$/, '')
    if (name) {
      geoCity.value = { name, lat: pos.lat, lon: pos.lon }
      suppressManual = true
      city.value = name
      localStorage.setItem('rx_city', name)
    }
    loadWeather(pos.lat, pos.lon)
    return
  }
  loadWeather()
}

// WMO 天气代码 → 中文描述 + 图标
const WMO = {
  0: { t: '晴', i: Sun }, 1: { t: '晴间多云', i: CloudSun }, 2: { t: '多云', i: CloudSun }, 3: { t: '阴', i: Cloud },
  45: { t: '雾', i: CloudFog }, 48: { t: '雾凇', i: CloudFog },
  51: { t: '毛毛雨', i: CloudDrizzle }, 53: { t: '毛毛雨', i: CloudDrizzle }, 55: { t: '毛毛雨', i: CloudDrizzle },
  61: { t: '小雨', i: CloudRain }, 63: { t: '中雨', i: CloudRain }, 65: { t: '大雨', i: CloudRain },
  66: { t: '冻雨', i: CloudRain }, 67: { t: '冻雨', i: CloudRain },
  71: { t: '小雪', i: CloudSnow }, 73: { t: '中雪', i: CloudSnow }, 75: { t: '大雪', i: CloudSnow }, 77: { t: '阵雪', i: CloudSnow },
  80: { t: '阵雨', i: CloudRain }, 81: { t: '阵雨', i: CloudRain }, 82: { t: '暴雨', i: CloudRain },
  85: { t: '阵雪', i: CloudSnow }, 86: { t: '阵雪', i: CloudSnow },
  95: { t: '雷阵雨', i: CloudLightning }, 96: { t: '雷雨伴冰雹', i: CloudLightning }, 99: { t: '雷雨伴冰雹', i: CloudLightning },
}
const weatherMeta = computed(() => WMO[weather.value?.code] || { t: '未知', i: Cloud })
const WIND_DIRS = ['北', '东北', '东', '东南', '南', '西南', '西', '西北']

async function loadWeather(lat, lon) {
  let la = lat, lo = lon
  if (la == null || lo == null) {
    const c = selectOptions.value.find((x) => x.name === city.value) || cityOptions[0]
    la = c.lat
    lo = c.lon
  }
  try {
    const r = await fetch(
      `https://api.open-meteo.com/v1/forecast?latitude=${la}&longitude=${lo}` +
      `&current=temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m,wind_direction_10m&timezone=auto`
    )
    const j = await r.json()
    const cur = j.current || {}
    weather.value = {
      temp: Math.round(cur.temperature_2m ?? 0),
      code: cur.weather_code,
      humidity: Math.round(cur.relative_humidity_2m ?? 0),
      wind: Math.round(cur.wind_speed_10m ?? 0),
      windDir: WIND_DIRS[Math.round((cur.wind_direction_10m ?? 0) / 45) % 8],
    }
  } catch {
    weather.value = null
  }
}

let suppressManual = false
watch(city, (v) => {
  localStorage.setItem('rx_city', v)
  if (suppressManual) {
    suppressManual = false // 自动定位触发的切换不视为手动选择
  } else {
    localStorage.setItem('rx_city_manual', '1')
  }
  loadWeather()
})

/* ===== 顶部右栏：农时节气（寿星通用公式） ===== */
const TERMS = [
  ['小寒', 5.4055], ['大寒', 20.12], ['立春', 3.87], ['雨水', 18.73],
  ['惊蛰', 5.63], ['春分', 20.646], ['清明', 4.81], ['谷雨', 20.1],
  ['立夏', 5.52], ['小满', 21.04], ['芒种', 5.678], ['夏至', 21.37],
  ['小暑', 7.108], ['大暑', 22.83], ['立秋', 7.5], ['处暑', 23.13],
  ['白露', 7.646], ['秋分', 23.042], ['寒露', 8.318], ['霜降', 23.438],
  ['立冬', 7.438], ['小雪', 22.36], ['大雪', 7.18], ['冬至', 21.94],
]

function termDate(year, n) {
  let y = year % 100
  if (n < 2) y = (year - 1) % 100 // 1 月节气用上一年份后两位
  const day = Math.floor(y * 0.2422 + TERMS[n][1]) - Math.floor(y / 4)
  return new Date(year, Math.floor(n / 2), day)
}

const termInfo = ref({ current: '—', next: '—', days: 0, sinceText: '' })

function computeTerm() {
  const now = new Date()
  const y = now.getFullYear()
  const dates = TERMS.map((t, n) => ({ name: t[0], date: termDate(y, n) }))
  let cur = null
  for (const d of dates) if (d.date <= now) cur = d
  let next
  if (cur) {
    const idx = dates.findIndex((d) => d.name === cur.name)
    next = idx === 23 ? { name: '小寒', date: termDate(y + 1, 0) } : dates[idx + 1]
  } else {
    cur = { name: '冬至', date: termDate(y - 1, 23) }
    next = dates[0]
  }
  const days = Math.max(0, Math.ceil((next.date - now) / 86400000))
  const fmt = (d) => `${d.getMonth() + 1}月${d.getDate()}日`
  termInfo.value = { current: cur.name, next: next.name, days, sinceText: `${fmt(cur.date)}起` }
}

const router = useRouter()
const store = useStore()
const user = computed(() => store.state.user)
const loading = ref(true)
const calendarList = ref([])
const products = ref([])

// 预售小图数据（从数据库 /api/season/calendar 加载，失败时为空）
const presaleList = ref([])

// 精选商品数据（从数据库 /api/product/list 加载）
const productList = ref([])

// 3F 扶贫金融：利率最低的 4 个产品（从数据库 /api/finance/products 加载）
const financeProducts = ref([])

// 行情数据（从数据库 /api/market/overview 加载，失败时为空）
const marketList = ref([])

// 政策通知列表（从数据库 /api/news/list 加载，内容为真实政策文件与官方通知）
const noticeList = ref([])

// 4F 资讯头条轮播（从数据库 /api/news/list 加载，配图与真实政策对应）
const newsSlides = ref([])
// 资讯快讯（从数据库 /api/news/list 加载）
const briefList = ref([])
const newsIdx = ref(0)
let newsTimer = null

function switchNews(i) {
  newsIdx.value = i
  restartNewsTimer()
}

function restartNewsTimer() {
  clearInterval(newsTimer)
  if (!newsSlides.value.length) return
  newsTimer = setInterval(() => {
    newsIdx.value = (newsIdx.value + 1) % newsSlides.value.length
  }, 5000)
}

function goProduct(orderId) {
  if (orderId) {
    router.push('/product/' + orderId)
  }
}

const FALLBACK_IMG = '/images/products/9552bd6894ad48909996f59b9f21852a.jpg'

function pickImg(picture, fallback) {
  if (!picture) return fallback || FALLBACK_IMG
  return picture
}

// 没有商品图时，按品类挑一张合适的演示图
function imgByCategory(name, fallback) {
  const n = name || ''
  if (/笋|竹/.test(n)) return '/upload/product/sprout.png'
  if (/茶/.test(n)) return '/upload/product/tea.png'
  if (/桃|杏|李|苹果/.test(n)) return '/upload/product/peach.jpg'
  if (/橙|柑|橘|柚/.test(n)) return '/upload/product/orange.png'
  if (/菜|尖|苗|葱|芹|菠/.test(n)) return '/upload/trace/sprout-04.png'
  return fallback || FALLBACK_IMG
}

onMounted(async () => {
  // 右栏：天气（自动定位）+ 节气
  initWeather()
  computeTerm()

  // 4F 资讯轮播
  restartNewsTimer()

  try {
    const [cal, prods, mk, fin, news] = await Promise.all([
      get('/api/season/calendar').catch(() => null),
      get('/api/product/list', { pageNum: 1, pageSize: 100 }).catch(() => null),
      get('/api/market/overview').catch(() => null),
      get('/api/finance/products').catch(() => null),
      get('/api/news/list').catch(() => null)
    ])

    // 3F 扶贫金融：取利率最低的 4 个产品展示
    const bankLogoBgs = [
      'linear-gradient(135deg,#dc2626,#b91c1c)',
      'linear-gradient(135deg,#f5a623,#eab308)',
      'linear-gradient(135deg,#16a34a,#15803d)',
      'linear-gradient(135deg,#2563eb,#1d4ed8)'
    ]
    financeProducts.value = (fin?.data || [])
      .slice()
      .sort((a, b) => (a.rate || 99) - (b.rate || 99))
      .slice(0, 4)
      .map((b, i) => ({
        bankId: b.bankId,
        bankName: b.bankName,
        productName: b.productName,
        minLevel: b.minLevel || 'C',
        rate: String(b.rate).replace(/\.0$/, ''),
        moneyText: `${Math.round(b.money / 10000)}万`,
        termText: `${b.repayment}个月`,
        logoChar: (b.bankName || '银').replace('中国', '').charAt(0),
        logoBg: bankLogoBgs[i % bankLogoBgs.length]
      }))

    const productPicMap = {}
    const realProducts = prods?.data?.list || []
    realProducts.forEach((it) => {
      productPicMap[it.orderId] = it.picture
    })

    // 1) 时令预售卡：用真实档期
    if (cal?.data?.length) {
      const fallbacks = [
        '/images/products/4f9d706af7be455cb246c6615a56b631.jpg',
        '/images/products/87fabaebe89f4a66a3e29f1ada41c92b.jpg',
        '/images/products/ef6dae3bb936415e849c208336537e0b.jpg',
        '/images/products/53fd61682e224f3abb96bff64afbd04f.jpg'
      ]
      presaleList.value = cal.data.slice(0, 4).map((x, idx) => {
        const slot = x.slot
        const phaseTag =
          x.phase === 'onSale' ? '预售中' : x.phase === 'notOpen' ? '即将开订' : '已截止'
        return {
          id: slot.slotId,
          shortName: slot.productName,
          name: `${slot.productName} · ${slot.origin || ''}`,
          origin: slot.origin,
          price: String(slot.priceRef),
          unit: slot.unit,
          percent: Math.min(100, Math.round((slot.sold / Math.max(slot.quota, 1)) * 100)),
          tag: phaseTag,
          img: productPicMap[slot.orderId]
            ? productPicMap[slot.orderId]
            : imgByCategory(slot.productName, fallbacks[idx % fallbacks.length]),
          orderId: slot.orderId,
          slotId: slot.slotId
        }
      })
    }

    // 2) 精选商品：用真实在售商品
    if (realProducts.length) {
      // 顶部农产品轮播：取前 6 个在售商品
      carouselProducts.value = realProducts.slice(0, 6).map((it) => ({
        id: it.orderId,
        name: it.title,
        origin: it.address || '产地直供',
        price: String(it.price),
        img: pickImg(it.picture)
      }))
      const fb = [
        '/images/products/a4418dc8694a4c51875e18c045169697.jpg',
        '/images/products/8781c37f24d24376bfd037fcbcb44dc5.jpg',
        '/images/products/4f9d706af7be455cb246c6615a56b631.jpg',
        '/images/products/tea.png',
        '/images/products/zheergen_20250513155020.png',
        '/images/products/a5ffef69b838400695cf8f4203e6626a.jpg'
      ]
      productList.value = realProducts.slice(0, 10).map((it, idx) => ({
        id: it.orderId,
        shortName: (it.title || '农产品').slice(0, 4),
        name: it.title,
        origin: it.address || '产地直供',
        price: String(it.price),
        sales: '在售',
        tag: idx % 2 === 0 ? '产地直供' : '溯源可查',
        tagColor: idx % 2 === 0 ? '#f5a623' : '#c8161d',
        img: pickImg(it.picture, fb[idx % fb.length]),
        orderId: it.orderId
      }))
    }

    // 3) 行情：用行情库前 6 个品种
    if (mk?.data?.cards?.length) {
      marketList.value = mk.data.cards.map((c) => ({
        name: c.crop,
        price: String(c.price ?? '—'),
        unit: '元',
        change: Number(c.changePercent ?? 0)
      }))
    }

    // 4) 资讯/公告/快讯：从数据库 tb_news 加载
    const allNews = news?.data || []
    const slides = allNews.filter((n) => n.type === 'slide')
    if (slides.length) {
      newsSlides.value = slides.map((n) => ({ id: n.id, title: n.title, desc: n.summary, img: n.img }))
      newsIdx.value = 0
      restartNewsTimer()
    }
    const notices = allNews.filter((n) => n.type === 'policy' || n.type === 'notice')
    if (notices.length) {
      noticeList.value = notices.map((n) => ({ id: n.id, type: n.type, title: n.title, date: n.publishDate }))
    }
    const briefs = allNews.filter((n) => n.type === 'brief')
    if (briefs.length) {
      briefList.value = briefs.map((n) => ({ id: n.id, title: n.title }))
    }
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  clearInterval(newsTimer)
})
</script>

<style scoped>
.home-page {
  width: 100%;
  margin: 0 auto;
}


/* ========== 楼层通用 ========== */
.floor-section { margin-bottom: 28px; }
.floor-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.floor-title h3 {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
}
.floor-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #c8161d, #e63946);
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 4px;
  letter-spacing: 0.5px;
}
.floor-badge.finance-badge { background: linear-gradient(135deg, #c8161d, #f5a623); }
.floor-sub {
  font-size: 13px;
  font-weight: 400;
  color: var(--muted);
  margin-left: 4px;
}
.more-link {
  color: var(--muted);
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  transition: color 0.2s;
}
.more-link:hover { color: var(--brand); }
.muted { color: var(--muted); }

/* ========== 1F 预售 ========== */
.presale-wrapper {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}
.presale-big-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}
.presale-big-card:hover {
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  transform: translateY(-2px);
  border-color: var(--brand);
}
.presale-big-img {
  height: 200px;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 20px;
}
.presale-big-img::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.55) 0%, rgba(0,0,0,0.15) 50%, transparent 75%);
  z-index: 0;
}
.presale-badge-hot {
  position: absolute;
  top: 16px;
  left: 16px;
  background: linear-gradient(135deg, #c8161d, #e63946);
  color: #fff;
  padding: 5px 14px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 700;
  z-index: 2;
  letter-spacing: 0.5px;
  box-shadow: 0 3px 10px rgba(200,22,29,0.35);
}
.poverty-product-badge {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 2;
  background: linear-gradient(135deg, #f5a623, #f7c948);
  color: #5d3b00;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: 0 2px 8px rgba(245,166,35,0.3);
}
.presale-big-content { color: #fff; position: relative; z-index: 1; }
.presale-season {
  font-size: 13px;
  opacity: 0.95;
  margin-bottom: 6px;
  display: inline-block;
  background: rgba(255,255,255,0.2);
  padding: 3px 10px;
  border-radius: 12px;
}
.presale-big-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 6px;
  text-shadow: 0 2px 8px rgba(0,0,0,0.2);
}
.presale-origin {
  font-size: 13px;
  opacity: 0.95;
  display: flex;
  align-items: center;
  gap: 4px;
}
.presale-big-info { padding: 16px 20px 20px; }
.presale-countdown {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 14px;
}
.cd-label { font-size: 12px; color: var(--muted); margin-right: 6px; }
.cd-num {
  background: var(--ink);
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 600;
  min-width: 26px;
  text-align: center;
}
.cd-sep { color: var(--ink); font-weight: 700; font-size: 13px; }
.presale-price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.presale-price { display: flex; align-items: baseline; gap: 2px; }
.price-symbol { color: var(--brand); font-size: 16px; font-weight: 600; }
.price-num { color: var(--brand); font-size: 32px; font-weight: 800; line-height: 1; }
.price-unit { color: var(--muted); font-size: 12px; margin-left: 2px; }
.price-origin { color: #9ca3af; font-size: 13px; text-decoration: line-through; margin-left: 8px; }
.presale-btn {
  background: linear-gradient(135deg, #f5a623, #f59e0b);
  color: #fff;
  border: none;
  padding: 10px 22px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
}
.presale-btn:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(245,166,35,0.4); }
.presale-progress { margin-top: 4px; }
.progress-bar {
  height: 8px;
  background: #f1f3f5;
  border-radius: 999px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #c8161d, #f5a623);
  border-radius: 999px;
  transition: width 0.5s;
}
.progress-text {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--muted);
  margin-top: 6px;
}
.progress-text strong { color: var(--brand); font-weight: 700; }

.presale-small-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}
.presale-small-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
}
.presale-small-card:hover {
  box-shadow: 0 6px 16px rgba(0,0,0,0.08);
  transform: translateY(-2px);
  border-color: var(--brand);
}
.presale-small-img {
  height: 110px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background-size: cover;
  background-position: center;
}
.presale-small-img::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.5) 0%, transparent 60%);
}
.ps-img-text {
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  text-shadow: 0 2px 8px rgba(0,0,0,0.3);
  position: relative;
  z-index: 1;
}
.ps-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  background: var(--brand-accent);
  color: #fff;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 500;
  z-index: 2;
}
.presale-small-info { padding: 10px 12px 12px; }
.ps-name {
  margin: 0 0 4px;
  font-size: 13px;
  font-weight: 600;
  color: var(--ink);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.ps-origin {
  font-size: 11px;
  color: var(--muted);
  display: flex;
  align-items: center;
  gap: 3px;
  margin-bottom: 8px;
}
.ps-bottom { display: flex; align-items: center; justify-content: space-between; }
.ps-price { display: flex; align-items: baseline; }
.ps-price-symbol { color: var(--brand); font-size: 12px; font-weight: 600; }
.ps-price-num { color: var(--brand); font-size: 18px; font-weight: 800; line-height: 1; }
.ps-price-unit { color: var(--muted); font-size: 11px; margin-left: 2px; }
.ps-progress { display: flex; align-items: center; gap: 6px; font-size: 11px; color: var(--muted); }
.ps-progress-bar {
  width: 50px;
  height: 4px;
  background: #f1f3f5;
  border-radius: 999px;
  overflow: hidden;
}
.ps-progress-bar div {
  height: 100%;
  background: var(--brand);
  border-radius: 999px;
}

/* ========== 2F 精选商品 ========== */
.floor-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 16px;
}
.floor-header-left h3 {
  margin: 0 0 10px;
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
}
.floor-tabs {
  display: flex;
  gap: 4px;
}
.floor-tabs .tab {
  padding: 6px 16px;
  border-radius: 6px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s;
}
.floor-tabs .tab:hover { color: var(--brand); background: var(--brand-light); }
.floor-tabs .tab.active {
  color: var(--brand);
  background: var(--brand-light);
  font-weight: 600;
}

.floor-2-content {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 18px;
}
.shop-col { display: flex; flex-direction: column; }
.shop-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 20px 16px;
  height: 100%;
  display: flex;
  flex-direction: column;
}
.shop-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.shop-avatar {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  background: linear-gradient(135deg, #c8161d, #f5a623);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.shop-info { flex: 1; min-width: 0; }
.shop-name {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink);
}
.shop-desc { font-size: 11px; color: var(--muted); margin-top: 2px; }
.shop-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}
.shop-stat { text-align: center; flex: 1; }
.ss-num { font-size: 18px; font-weight: 800; color: var(--brand); display: block; }
.ss-label { font-size: 11px; color: var(--muted); }
.shop-footer { margin-top: auto; }
.shop-enter-btn {
  width: 100%;
  padding: 10px;
  background: var(--brand);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}
.shop-enter-btn:hover { background: #d9282f; }

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(235px, 1fr));
  gap: 14px;
}
.product-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
}
.product-card:hover {
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  transform: translateY(-3px);
  border-color: var(--brand);
}
.product-img {
  height: 230px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background-size: cover;
  background-position: center;
}
.product-img::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.4) 0%, transparent 60%);
}
.product-img-text {
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  text-shadow: 0 2px 10px rgba(0,0,0,0.3);
  position: relative;
  z-index: 1;
}
.product-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: var(--brand-accent);
  color: #fff;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  z-index: 2;
}
.product-info { padding: 12px 14px 16px; }
.product-name {
  margin: 0 0 6px;
  font-size: 14px;
  font-weight: 500;
  color: var(--ink);
  line-height: 1.5;
  height: 42px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.product-origin {
  font-size: 12px;
  color: var(--muted);
  display: flex;
  align-items: center;
  gap: 3px;
  margin-bottom: 10px;
}
.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.product-price { display: flex; align-items: baseline; }
.pp-symbol { color: var(--brand); font-size: 13px; font-weight: 600; }
.pp-num { color: var(--brand); font-size: 22px; font-weight: 800; line-height: 1; }
.product-sales { font-size: 12px; color: var(--muted); }

/* ========== 3F 金融 & 行情 ========== */
.floor-3-section { margin-bottom: 28px; }
.floor-3-wrapper {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 18px;
}
.finance-section {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 20px;
}
.finance-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-top: 12px;
}
.finance-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 14px;
  transition: box-shadow 0.25s;
}
.finance-card:hover {
  box-shadow: 0 6px 16px rgba(200, 22, 29, 0.14);
}
.finance-bank { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.bank-logo {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: linear-gradient(135deg, #dc2626, #b91c1c);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 16px;
}
.bank-info { flex: 1; min-width: 0; }
.bank-name { margin: 0; font-size: 13px; font-weight: 600; color: var(--ink); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.bank-tag {
  display: inline-block;
  font-size: 10px;
  background: var(--brand-light);
  color: var(--brand);
  padding: 1px 6px;
  border-radius: 4px;
  margin-top: 2px;
  max-width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.finance-rate {
  display: flex;
  align-items: baseline;
  gap: 2px;
  margin-bottom: 8px;
}
.rate-num {
  font-size: 24px;
  font-weight: 800;
  color: var(--brand);
  line-height: 1;
}
.rate-unit { color: var(--brand); font-size: 12px; font-weight: 600; }
.rate-label { color: var(--muted); font-size: 11px; margin-left: 6px; }
.finance-desc { font-size: 11px; color: var(--muted); margin-bottom: 10px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.finance-btn {
  width: 100%;
  padding: 8px;
  background: var(--brand);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}
.finance-btn:hover { background: #d9282f; }

.market-section {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 20px;
}
.market-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}
.market-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: var(--ink);
  display: flex;
  align-items: center;
  gap: 6px;
}
.market-source { font-size: 11px; color: var(--muted); }
.market-list { display: flex; flex-direction: column; gap: 10px; }
.market-item {
  display: flex;
  align-items: center;
  padding: 8px 10px;
  border-radius: 6px;
  transition: background 0.2s;
}
.market-item:hover { background: #fffaf0; }
.mk-name { flex: 1; font-size: 13px; color: var(--ink); }
.mk-price {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink);
  margin-right: 12px;
}
.mk-unit { font-size: 11px; font-weight: 400; color: var(--muted); }
.mk-change {
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 2px;
  min-width: 56px;
  justify-content: flex-end;
}
.mk-change.up { color: #ef4444; }
.mk-change.down { color: #10b981; }

/* ========== 资讯 & 通知 ========== */
.news-section {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 18px;
  margin-bottom: 20px;
}
.news-left, .news-right {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 20px;
}
.news-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}
.news-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: var(--ink);
  display: flex;
  align-items: center;
  gap: 6px;
}
.news-carousel {
  position: relative;
  height: 160px;
  margin-bottom: 12px;
}
.news-slide {
  position: absolute;
  inset: 0;
  border-radius: 8px;
  background-size: cover;
  background-position: center;
  opacity: 0;
  transition: opacity 0.6s;
}
.news-slide.active { opacity: 1; }
.news-dots {
  position: absolute;
  right: 10px;
  bottom: 10px;
  display: flex;
  gap: 6px;
  padding: 5px 7px;
  background: rgba(0, 0, 0, 0.3);
}
.news-dot {
  width: 14px;
  height: 4px;
  background: rgba(255, 255, 255, 0.55);
  cursor: pointer;
  transition: background 0.2s;
}
.news-dot.on { background: #fff; }
.news-title-text {
  margin: 0 0 8px;
  font-size: 16px;
  font-weight: 700;
  color: var(--ink);
  line-height: 1.5;
}
.news-desc {
  margin: 0 0 14px;
  font-size: 13px;
  color: var(--muted);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.news-list { display: flex; flex-direction: column; gap: 10px; border-top: 1px solid var(--line); padding-top: 14px; }
.news-link {
  font-size: 13px;
  color: #4b5563;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}
.news-link:hover { color: var(--brand); }

.notice-list { display: flex; flex-direction: column; gap: 2px; }
.notice-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 6px;
  border-bottom: 1px dashed var(--line);
}
.notice-item:last-child { border-bottom: none; }
.notice-tag {
  flex-shrink: 0;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 600;
}
.notice-tag.policy { background: #fde8e9; color: #c8161d; }
.notice-tag.notice { background: #fff4de; color: #d48b12; }
.notice-title-sm {
  flex: 1;
  font-size: 13px;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}
.notice-title-sm:hover { color: var(--brand); }
.notice-date {
  font-size: 12px;
  color: var(--muted);
  flex-shrink: 0;
  min-width: 48px;
  text-align: right;
}

/* ========== 顶部三栏：分类 / 轮播 / 天气节气 ========== */
.hero-banner {
  margin-bottom: 28px;
}
.hero-grid {
  display: grid;
  grid-template-columns: 240px 1fr 290px;
  gap: 14px;
  height: 460px;
}

/* 左：分类菜单 */
.hero-cats {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.cats-head {
  padding: 16px 18px 10px;
  font-size: 15px;
  font-weight: 700;
  color: var(--ink);
}
.cat-link {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  color: #495057;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.15s;
  border-top: 1px solid #f8f5f0;
}
.cat-ico { color: var(--brand-accent, #f5a623); flex-shrink: 0; }
.cat-name { flex: 1; }
.cat-arrow { opacity: 0; transition: opacity 0.15s; color: var(--brand); }
.cat-link:hover {
  background: #fffaf0;
  color: var(--brand);
  font-weight: 600;
}
.cat-link:hover .cat-arrow { opacity: 1; }

/* 中：商品轮播 */
.hero-carousel {
  height: 100%;
  border-radius: 12px;
  overflow: hidden;
  background: #f1ede4;
}
.hero-slide {
  position: relative;
  height: 100%;
  cursor: pointer;
}
.hero-slide-img {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transition: transform 0.5s;
}
.hero-slide:hover .hero-slide-img { transform: scale(1.03); }
.hero-slide-cap {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding: 44px 22px 18px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.62), transparent);
  color: #fff;
}
.cap-name {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
  max-width: 480px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cap-origin {
  font-size: 12px;
  opacity: 0.85;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 5px;
}
.cap-price { color: #ffd59e; font-size: 15px; }
.cap-price b { font-size: 26px; font-weight: 800; margin-left: 2px; }

/* 右：天气 + 节气 */
.hero-side {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 0;
}
.side-block {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;
}
.side-block:first-child { flex: 1.35; }
.side-block:last-child { flex: 1; }
.side-head {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: var(--ink);
  margin-bottom: 6px;
}
.side-ico { color: var(--brand); }
.city-select { margin-left: auto; width: 104px; }
.weather-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  text-align: center;
}
.w-ico { color: var(--brand-accent, #f5a623); }
.w-temp { font-size: 34px; font-weight: 800; color: var(--ink); line-height: 1.1; }
.w-temp span { font-size: 15px; font-weight: 500; color: var(--muted); margin-left: 2px; }
.w-desc { font-size: 14px; color: #495057; }
.w-meta { font-size: 11px; color: var(--muted); margin-top: 4px; }
.weather-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--muted);
}
.term-cur {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 2px;
}
.term-name {
  font-size: 26px;
  font-weight: 800;
  color: var(--brand);
  font-family: 'STZhongsong', '华文中宋', 'SimSun', serif;
}
.term-since { font-size: 12px; color: var(--muted); }
.term-next {
  font-size: 12px;
  color: #495057;
  background: #fffaf0;
  border: 1px dashed #ecd9b0;
  padding: 8px 10px;
}

.recommend-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 800;
  color: var(--brand);
  margin-bottom: 14px;
}
</style>
