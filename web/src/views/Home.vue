<template>
  <div class="home-page">

    <!-- ========== Hero Banner ========== -->
    <section class="hero-section">
      <div class="hero-left">
        <div class="hero-content">
          <span class="hero-tag">
            <i><Sparkles :size="14" /></i>
            国家级贫困县农副产品直供平台
          </span>
          <h1 class="hero-title">
            消费扶贫 <span class="highlight">助农增收</span><br />共享丰收
          </h1>
          <p class="hero-desc">
            来自832个贫困县的优质农产品 · 产地直采 · 溯源保障<br />
            您的每一次购买都是在为扶贫事业贡献力量
          </p>
          <div class="hero-actions">
            <button class="btn-primary" @click="$router.push('/shop')">
              立即选购
              <ArrowRight :size="16" />
            </button>
            <button class="btn-secondary" @click="$router.push('/knowledge')">
              <BookOpen :size="16" />
              了解扶贫
            </button>
          </div>
        </div>
      </div>

      <!-- 右侧：用户卡 + 扶贫数据 -->
      <div class="hero-right">
        <div class="user-card">
          <div class="poverty-ribbon">扶贫专享</div>
          <div class="avatar-ring">
            <img v-if="user" :src="user.avatar || '/images/default-avatar.png'" class="user-avatar" alt="" />
            <div v-else class="user-avatar placeholder"><User :size="28" /></div>
          </div>
          <div class="greeting">
            <template v-if="user">{{ user.nickName || '亲爱的用户' }}</template>
            <template v-else>欢迎来到融销通</template>
          </div>
          <div class="tip">
            <template v-if="user">您的扶贫积分：{{ user.integral || 0 }} 分</template>
            <template v-else>登录后享受更多扶贫专享权益</template>
          </div>
          <div class="user-btns">
            <button v-if="!user" class="login-btn" @click="$router.push('/login')">登录</button>
            <button v-if="!user" class="register-btn" @click="$router.push('/register')">注册</button>
            <button v-else class="center-btn" @click="$router.push('/mine')">个人中心</button>
          </div>
        </div>

        <div class="poverty-data">
          <div class="pd-title">
            <Award :size="16" />
            扶贫数据
          </div>
          <div class="pd-grid">
            <div class="pd-item">
              <div class="pd-num">832</div>
              <div class="pd-label">贫困县覆盖</div>
            </div>
            <div class="pd-item">
              <div class="pd-num">12860<sup>+</sup></div>
              <div class="pd-label">入驻农户</div>
            </div>
            <div class="pd-item">
              <div class="pd-num">86.5<sup>亿</sup></div>
              <div class="pd-label">扶贫成交额</div>
            </div>
            <div class="pd-item">
              <div class="pd-num">5.8<sup>万</sup></div>
              <div class="pd-label">帮扶脱贫户</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== 服务承诺栏 ========== -->
    <section class="promise-bar">
      <div class="promise-item">
        <div class="promise-icon" style="background:linear-gradient(135deg,#c8161d,#e63946);"><Heart :size="20" /></div>
        <div class="promise-text">
          <div class="promise-title">消费扶贫·助力832个贫困县乡村振兴</div>
          <div class="promise-desc">每一笔订单都是一份爱心</div>
        </div>
      </div>
      <div class="promise-item">
        <div class="promise-icon" style="background:linear-gradient(135deg,#f5a623,#f7c948);"><ShieldCheck :size="20" /></div>
        <div class="promise-text">
          <div class="promise-title">国家扶贫认证·品质保障</div>
          <div class="promise-desc">所有扶贫产品均通过官方认证</div>
        </div>
      </div>
      <div class="promise-item">
        <div class="promise-icon" style="background:linear-gradient(135deg,#10b981,#34d399);"><Truck :size="20" /></div>
        <div class="promise-text">
          <div class="promise-title">产地直采·新鲜直达</div>
          <div class="promise-desc">从田间到餐桌，最快48小时</div>
        </div>
      </div>
      <div class="promise-item">
        <div class="promise-icon" style="background:linear-gradient(135deg,#6366f1,#818cf8);"><RotateCcw :size="20" /></div>
        <div class="promise-text">
          <div class="promise-title">七天无理由退换</div>
          <div class="promise-desc">不满意就退，购物无忧</div>
        </div>
      </div>
    </section>

    <!-- ========== 1F 时令预售专区 ========== -->
    <section class="floor-section">
      <div class="floor-title">
        <h3>
          <span class="floor-badge">1F</span>扶贫产品 · 时令预售
          <span class="floor-sub">来自贫困县的应季好货 消费即扶贫</span>
        </h3>
        <a class="more-link" @click="$router.push('/calendar')" style="cursor: pointer">时令日历 <ChevronRight :size="14" /></a>
        <a href="#" class="more-link">查看更多 <ChevronRight :size="14" /></a>
      </div>

      <div class="presale-wrapper">
        <!-- 左侧大卡片 -->
        <div class="presale-big-card" @click="goProduct(featuredProduct?.orderId)">
          <div class="presale-big-img" :style="{ backgroundImage: `url(${featuredProduct?.img || '/images/products/3b39708a162f4e6881e3e4e502a2e3a6.jpg'})` }">
            <div class="presale-badge-hot">扶贫爆款</div>
            <div class="poverty-product-badge"><Award :size="12" />国家扶贫认证</div>
            <div class="presale-big-content">
              <div class="presale-season">小雪节气 · 应季上市</div>
              <h3 class="presale-big-title">{{ featuredProduct?.name || '平和红心蜜柚 · 核心产区直供' }}</h3>
              <div class="presale-origin"><MapPin :size="14" />{{ featuredProduct?.origin || '福建省漳州市平和县' }}</div>
            </div>
          </div>
          <div class="presale-big-info">
            <div class="presale-countdown">
              <span class="cd-label">距结束</span>
              <span class="cd-num">02</span><span class="cd-sep">:</span>
              <span class="cd-num">18</span><span class="cd-sep">:</span>
              <span class="cd-num">36</span><span class="cd-sep">:</span>
              <span class="cd-num">42</span>
            </div>
            <div class="presale-price-row">
              <div class="presale-price">
                <span class="price-symbol">¥</span>
                <span class="price-num">{{ featuredProduct?.price || '23.8' }}</span>
                <span class="price-unit">/2个装</span>
                <span class="price-origin">¥68</span>
              </div>
              <button class="presale-btn">立即预订<ArrowRight :size="14" /></button>
            </div>
            <div class="presale-progress">
              <div class="progress-bar"><div class="progress-fill" :style="{ width: featuredPercent + '%' }"></div></div>
              <div class="progress-text"><span>已售 <strong>{{ featuredSold }}</strong> 份</span><span>目标 {{ featuredGoal }} 份</span></div>
            </div>
          </div>
        </div>

        <!-- 右侧4个小卡片 -->
        <div class="presale-small-grid">
          <div v-for="item in presaleList" :key="item.id" class="presale-small-card" @click="goProduct(item.orderId)">
            <div class="presale-small-img" :style="{ backgroundImage: `url(${item.img})` }">
              <span class="ps-tag">{{ item.tag }}</span>
              <span class="ps-img-text">{{ item.shortName }}</span>
            </div>
            <div class="presale-small-info">
              <h4 class="ps-name">{{ item.name }}</h4>
              <div class="ps-origin"><MapPin :size="11" />{{ item.origin }}</div>
              <div class="ps-bottom">
                <div class="ps-price">
                  <span class="ps-price-symbol">¥</span>
                  <span class="ps-price-num">{{ item.price }}</span>
                  <span class="ps-price-unit">/{{ item.unit }}</span>
                </div>
                <div class="ps-progress">
                  <div class="ps-progress-bar"><div :style="{ width: item.percent + '%' }"></div></div>
                  <span>{{ item.percent }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== 2F 精选扶贫好货 ========== -->
    <section class="floor-section">
      <div class="floor-header">
        <div class="floor-header-left">
          <h3>
            <span class="floor-badge">2F</span>精选扶贫好货
          </h3>
          <div class="floor-tabs">
            <a href="#" class="tab active">全部</a>
            <a href="#" class="tab">水果</a>
            <a href="#" class="tab">蔬菜</a>
            <a href="#" class="tab">粮油</a>
            <a href="#" class="tab">特产</a>
            <a href="#" class="tab">干货</a>
          </div>
        </div>
        <a href="#" class="more-link muted">查看更多 <ChevronRight :size="14" /></a>
      </div>

      <div class="floor-2-content">
        <!-- 左侧推荐店铺 -->
        <div class="shop-col">
          <div class="shop-card">
            <div class="shop-header">
              <div class="shop-avatar">
                <Star :size="24" />
              </div>
              <div class="shop-info">
                <h4 class="shop-name">赣南扶贫旗舰店</h4>
                <div class="shop-desc">国家扶贫认证店铺 · 产地直供</div>
              </div>
            </div>
            <div class="shop-stats">
              <div class="shop-stat"><span class="ss-num">4.9</span><span class="ss-label">店铺评分</span></div>
              <div class="shop-stat"><span class="ss-num">128</span><span class="ss-label">在售商品</span></div>
              <div class="shop-stat"><span class="ss-num">3.8万</span><span class="ss-label">累计销量</span></div>
            </div>
            <div class="shop-footer"><button class="shop-enter-btn">进入店铺</button></div>
          </div>
        </div>

        <!-- 右侧商品网格 -->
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
            <a href="#" class="more-link">更多金融产品 <ChevronRight :size="14" /></a>
          </div>
          <div class="finance-grid">
            <div class="finance-card">
              <div class="finance-bank">
                <div class="bank-logo">农</div>
                <div class="bank-info">
                  <h4 class="bank-name">中国农业银行</h4>
                  <span class="bank-tag">扶贫专项</span>
                </div>
              </div>
              <div class="finance-rate">
                <span class="rate-num">3.85</span><span class="rate-unit">%</span>
                <span class="rate-label">年利率</span>
              </div>
              <div class="finance-desc">最高额度 50万 · 期限最长3年</div>
              <button class="finance-btn">立即申请</button>
            </div>
            <div class="finance-card">
              <div class="finance-bank">
                <div class="bank-logo" style="background:linear-gradient(135deg,#f5a623,#eab308);">邮</div>
                <div class="bank-info">
                  <h4 class="bank-name">中国邮政储蓄</h4>
                  <span class="bank-tag">农户贷</span>
                </div>
              </div>
              <div class="finance-rate">
                <span class="rate-num">4.25</span><span class="rate-unit">%</span>
                <span class="rate-label">年利率</span>
              </div>
              <div class="finance-desc">最高额度 30万 · 纯信用无抵押</div>
              <button class="finance-btn">立即申请</button>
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
          <div class="news-main-img" style="background-image:url('/images/products/W020230811400645740814_ORIGIN.jpg');"></div>
          <h4 class="news-title-text">全国乡村振兴重点帮扶县农产品产销对接活动启动</h4>
          <p class="news-desc">为深入贯彻落实党中央、国务院关于巩固拓展脱贫攻坚成果同乡村振兴有效衔接的决策部署，进一步推动消费帮扶工作...</p>
        </div>
        <div class="news-list">
          <a href="#" class="news-link">农业农村部发布《关于加快推进农产品仓储保鲜冷链物流设施建设的通知》</a>
          <a href="#" class="news-link">"双十一"农产品网络零售额同比增长18.6%，生鲜品类增速领先</a>
          <a href="#" class="news-link">832个贫困县农副产品网络销售平台交易额突破80亿元</a>
          <a href="#" class="news-link">全国农技推广中心组织开展贫困县农技人员专项培训</a>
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
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { get } from '../api'
import {
  Sparkles, ArrowRight, BookOpen, User, Award, Heart, ShieldCheck,
  Truck, RotateCcw, ChevronRight, MapPin, Star, TrendingUp, TrendingDown,
  Newspaper, Bell
} from 'lucide-vue-next'

const router = useRouter()
const store = useStore()
const user = computed(() => store.state.user)
const loading = ref(true)
const calendarList = ref([])
const products = ref([])

// 预售小图数据
const presaleList = ref([
  { id: 1, shortName: '陕西苹果', name: '陕西洛川红富士苹果', origin: '陕西洛川', price: '49.9', unit: '10斤', percent: 65, tag: '预售中', img: '/images/products/4f9d706af7be455cb246c6615a56b631.jpg', orderId: null },
  { id: 2, shortName: '软籽石榴', name: '突尼斯软籽石榴 会理甜石榴', origin: '四川会理', price: '29.9', unit: '2个装', percent: 42, tag: '即将开抢', img: '/images/products/87fabaebe89f4a66a3e29f1ada41c92b.jpg', orderId: null },
  { id: 3, shortName: '新疆西梅', name: '新疆法兰西西梅 喀什鲜果', origin: '新疆喀什', price: '35.8', unit: '3斤', percent: 88, tag: '预售中', img: '/images/products/ef6dae3bb936415e849c208336537e0b.jpg', orderId: null },
  { id: 4, shortName: '山药粉条', name: '铁棍山药粉条 河南焦作正宗', origin: '河南焦作', price: '69.0', unit: '3斤装', percent: 55, tag: '定金膨胀', img: '/images/products/53fd61682e224f3abb96bff64afbd04f.jpg', orderId: null },
])

// 精选商品数据
const productList = ref([
  { id: 1, shortName: '云南香蕉', name: '云南特产大香蕉 新鲜当季 10斤装', origin: '云南西双版纳', price: '23.0', sales: '2.3万', tag: '热销', tagColor: '#f5a623', img: '/images/products/a4418dc8694a4c51875e18c045169697.jpg', orderId: null },
  { id: 2, shortName: '山东大葱', name: '山东章丘铁杆大葱 新鲜蘸酱 5斤', origin: '山东济南章丘', price: '34.0', sales: '1.8万', tag: '新品', tagColor: '#c8161d', img: '/images/products/8781c37f24d24376bfd037fcbcb44dc5.jpg', orderId: null },
  { id: 3, shortName: '陕西苹果', name: '陕西洛川红富士苹果 脆甜多汁 10斤', origin: '陕西洛川县', price: '49.9', sales: '3.1万', tag: '特惠', tagColor: '#b71c1c', img: '/images/products/4f9d706af7be455cb246c6615a56b631.jpg', orderId: null },
  { id: 4, shortName: '云南普洱茶', name: '云南普洱生茶饼 古树纯料 357g', origin: '云南西双版纳', price: '168', sales: '8,620', tag: '溯源', tagColor: '#f5a623', img: '/images/products/tea.png', orderId: null },
  { id: 5, shortName: '折耳根', name: '新鲜折耳根 鱼腥草 现挖现发 2斤装', origin: '湖北恩施', price: '26.0', sales: '1.2万', tag: '有机', tagColor: '#f5a623', img: '/images/products/zheergen_20250513155020.png', orderId: null },
  { id: 6, shortName: '小红杏', name: '新疆小红杏吊干杏 新鲜应季 4斤装', origin: '新疆阿克苏', price: '45.0', sales: '4.5万', tag: '爆款', tagColor: '#f5a623', img: '/images/products/a5ffef69b838400695cf8f4203e6626a.jpg', orderId: null },
])

// 行情数据
const marketList = ref([
  { name: '红富士苹果', price: '6.80', unit: '斤', change: 2.5 },
  { name: '赣南脐橙', price: '5.20', unit: '斤', change: -1.2 },
  { name: '五常大米', price: '8.50', unit: '斤', change: 0.8 },
  { name: '新疆大枣', price: '25.00', unit: '斤', change: 3.2 },
  { name: '山东大葱', price: '3.40', unit: '斤', change: -2.1 },
  { name: '普洱茶', price: '168.00', unit: '饼', change: 1.5 },
])

// 通知列表
const noticeList = ref([
  { id: 1, type: 'policy', title: '关于进一步完善消费扶贫政策的实施意见', date: '11-15' },
  { id: 2, type: 'notice', title: '关于完善农产品溯源信息的通知', date: '11-14' },
  { id: 3, type: 'policy', title: '2024年贫困县特色农产品扶持资金申报指南', date: '11-12' },
  { id: 4, type: 'notice', title: '关于开展扶贫产品质量抽检的公告', date: '11-10' },
  { id: 5, type: 'policy', title: '乡村振兴重点帮扶县产业扶持政策解读', date: '11-08' },
  { id: 6, type: 'notice', title: '双十一物流配送时效调整通知', date: '11-06' },
])

// 精选大卡
const featuredProduct = ref({
  name: '平和红心蜜柚 · 核心产区直供',
  origin: '福建省漳州市平和县',
  price: '23.8',
  img: '/images/products/3b39708a162f4e6881e3e4e502a2e3a6.jpg',
  orderId: null
})

const featuredPercent = ref(78)
const featuredSold = ref('3,128')
const featuredGoal = ref('4,000')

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
  try {
    const [cal, prods, mk, kn] = await Promise.all([
      get('/api/season/calendar').catch(() => null),
      get('/api/product/list', { pageNum: 1, pageSize: 8 }).catch(() => null),
      get('/api/market/overview').catch(() => null),
      get('/api/knowledge/list').catch(() => null)
    ])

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
      const fb = [
        '/images/products/a4418dc8694a4c51875e18c045169697.jpg',
        '/images/products/8781c37f24d24376bfd037fcbcb44dc5.jpg',
        '/images/products/4f9d706af7be455cb246c6615a56b631.jpg',
        '/images/products/tea.png',
        '/images/products/zheergen_20250513155020.png',
        '/images/products/a5ffef69b838400695cf8f4203e6626a.jpg'
      ]
      productList.value = realProducts.slice(0, 6).map((it, idx) => ({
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

    // 3) 首屏大卡：用第一个商品
    if (realProducts.length) {
      const first = realProducts[0]
      featuredProduct.value = {
        name: first.title,
        origin: first.address || '产地直供',
        price: String(first.price),
        img: pickImg(first.picture),
        orderId: first.orderId
      }
      const matched = (cal?.data || []).find((x) => x.slot.orderId === first.orderId)
      if (matched) {
        const soldCount = matched.slot.sold || 0
        const quota = matched.slot.quota || 0
        featuredSold.value = soldCount.toLocaleString()
        featuredPercent.value = quota > 0 ? Math.min(100, Math.round((soldCount / quota) * 100)) : 0
        featuredGoal.value = quota.toLocaleString()
      } else {
        featuredSold.value = '0'
        featuredGoal.value = '—'
        featuredPercent.value = 0
      }
    }

    // 4) 行情：用行情库前 6 个品种
    if (mk?.data?.cards?.length) {
      marketList.value = mk.data.cards.map((c) => ({
        name: c.crop,
        price: String(c.price ?? '—'),
        unit: '元',
        change: Number(c.changePercent ?? 0)
      }))
    }

    // 5) 公告：用农技百科文章
    if (kn?.data?.length) {
      noticeList.value = kn.data.slice(0, 6).map((k, idx) => ({
        id: k.knowledgeId,
        type: idx % 2 === 0 ? 'policy' : 'notice',
        title: k.title,
        date: (k.createTime || '').slice(5, 10)
      }))
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.home-page {
  width: 1200px;
  margin: 0 auto;
}

/* ========== Hero ========== */
.hero-section {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 20px;
  margin-bottom: 24px;
}
.hero-left {
  height: 340px;
  background:
    linear-gradient(135deg, rgba(200,22,29,0.92) 0%, rgba(245,166,35,0.7) 100%),
    url('/images/products/9552bd6894ad48909996f59b9f21852a.jpg') center/cover;
  border-radius: 12px;
  display: flex;
  align-items: center;
  padding: 0 56px;
  color: #fff;
  position: relative;
  overflow: hidden;
}
.hero-left::before {
  content: "★";
  position: absolute;
  font-size: 320px;
  color: rgba(255,255,255,0.05);
  right: 60px;
  top: 50%;
  transform: translateY(-50%);
  pointer-events: none;
}
.hero-content { position: relative; z-index: 1; max-width: 560px; }
.hero-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(8px);
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  margin-bottom: 18px;
}
.hero-title {
  font-size: 42px;
  font-weight: 800;
  line-height: 1.25;
  margin: 0 0 16px;
  text-shadow: 0 2px 12px rgba(0,0,0,0.15);
}
.hero-title .highlight { color: #ffd700; }
.hero-desc {
  font-size: 15px;
  line-height: 1.8;
  opacity: 0.95;
  margin: 0 0 28px;
}
.hero-actions { display: flex; gap: 14px; }
.btn-primary {
  background: linear-gradient(135deg, #f5a623, #eab308);
  color: #5d3b00;
  border: none;
  padding: 12px 28px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 14px rgba(245,166,35,0.4);
  transition: all 0.2s;
}
.btn-primary:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(245,166,35,0.5); }
.btn-secondary {
  background: rgba(255,255,255,0.15);
  backdrop-filter: blur(8px);
  color: #fff;
  border: 1px solid rgba(255,255,255,0.3);
  padding: 12px 24px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
}
.btn-secondary:hover { background: rgba(255,255,255,0.25); }

.hero-right { display: flex; flex-direction: column; gap: 16px; }

.user-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 24px 20px 18px;
  text-align: center;
  position: relative;
  overflow: hidden;
}
.poverty-ribbon {
  position: absolute;
  top: 0;
  right: -30px;
  background: linear-gradient(135deg, #f5a623, #eab308);
  color: #5d3b00;
  font-size: 11px;
  font-weight: 700;
  padding: 4px 36px;
  transform: rotate(45deg) translateX(8px);
  transform-origin: top right;
}
.avatar-ring {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  padding: 3px;
  background: linear-gradient(135deg, #c8161d, #f5a623);
  margin: 0 auto 12px;
}
.user-avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.user-avatar.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand);
  background: #fff;
}
.greeting { font-size: 15px; font-weight: 600; color: var(--ink); margin-bottom: 4px; }
.tip { font-size: 12px; color: var(--muted); margin-bottom: 14px; }
.user-btns { display: flex; gap: 8px; justify-content: center; }
.login-btn, .register-btn, .center-btn {
  padding: 8px 18px;
  border-radius: 20px;
  font-size: 13px;
  cursor: pointer;
  border: none;
  font-weight: 500;
  transition: all 0.2s;
}
.login-btn { background: var(--brand); color: #fff; }
.login-btn:hover { background: #d9282f; }
.register-btn { background: var(--brand-light); color: var(--brand); }
.register-btn:hover { background: #f8d4d6; }
.center-btn { background: linear-gradient(135deg, #f5a623, #eab308); color: #5d3b00; padding: 8px 22px; }

.poverty-data {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 18px;
}
.pd-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
  color: var(--brand);
  margin-bottom: 14px;
}
.pd-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.pd-item {
  text-align: center;
  padding: 10px 6px;
  background: linear-gradient(135deg, #fff5f5, #fffaf0);
  border-radius: 8px;
}
.pd-num {
  font-size: 22px;
  font-weight: 800;
  color: var(--brand);
  line-height: 1.2;
}
.pd-num sup { font-size: 11px; font-weight: 600; margin-left: 2px; }
.pd-label { font-size: 11px; color: var(--muted); margin-top: 2px; }

/* ========== 服务承诺 ========== */
.promise-bar {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 20px 24px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 28px;
}
.promise-item { display: flex; align-items: center; gap: 12px; }
.promise-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.promise-title { font-size: 14px; font-weight: 600; color: var(--ink); }
.promise-desc { font-size: 12px; color: var(--muted); margin-top: 2px; }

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
  grid-template-columns: repeat(3, 1fr);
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
  height: 160px;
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
.product-info { padding: 10px 12px 14px; }
.product-name {
  margin: 0 0 6px;
  font-size: 13px;
  font-weight: 500;
  color: var(--ink);
  line-height: 1.5;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.product-origin {
  font-size: 11px;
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
.pp-symbol { color: var(--brand); font-size: 12px; font-weight: 600; }
.pp-num { color: var(--brand); font-size: 20px; font-weight: 800; line-height: 1; }
.product-sales { font-size: 11px; color: var(--muted); }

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
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-top: 12px;
}
.finance-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 16px;
  transition: all 0.25s;
}
.finance-card:hover {
  border-color: var(--brand);
  box-shadow: 0 4px 12px rgba(200,22,29,0.1);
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
.bank-info { flex: 1; }
.bank-name { margin: 0; font-size: 14px; font-weight: 600; color: var(--ink); }
.bank-tag {
  display: inline-block;
  font-size: 10px;
  background: var(--brand-light);
  color: var(--brand);
  padding: 1px 6px;
  border-radius: 4px;
  margin-top: 2px;
}
.finance-rate {
  display: flex;
  align-items: baseline;
  gap: 2px;
  margin-bottom: 8px;
}
.rate-num {
  font-size: 32px;
  font-weight: 800;
  color: var(--brand);
  line-height: 1;
}
.rate-unit { color: var(--brand); font-size: 14px; font-weight: 600; }
.rate-label { color: var(--muted); font-size: 12px; margin-left: 8px; }
.finance-desc { font-size: 12px; color: var(--muted); margin-bottom: 12px; }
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
.news-main-img {
  height: 160px;
  border-radius: 8px;
  background-size: cover;
  background-position: center;
  margin-bottom: 12px;
}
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
}
</style>
