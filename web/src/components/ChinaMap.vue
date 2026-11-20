<template>
  <div ref="mapRef" class="china-map"></div>
</template>

<script setup>
/* 全国产地地图（可复用组件）：首页/管理员数据看板均可直接 <ChinaMap /> 嵌入
   - 自取商品数据，按省聚合在售数，颜色深浅表示货量
   - 运行时自校准尺寸：任何容器比例都精确铺满且完整显示
   - 点击省份 → /shop?province=XX */
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { get } from '../api'
import chinaJson from '../assets/map/china.json'

/* clickable=false 时仅展示数据（管理员看板），点击不跳转商城 */
const props = defineProps({
  clickable: { type: Boolean, default: true }
})

const router = useRouter()
const mapRef = ref(null)
let chart = null
const provCount = ref({}) // { 四川: 2, 云南: 1, ... }

// "四川省"→"四川"，"新疆维吾尔自治区"→"新疆"，用于和商品 address 前缀匹配
function provinceShort(name) {
  return String(name || '')
    .replace(/维吾尔|壮族|回族/g, '')
    .replace(/(省|市|自治区|特别行政区)$/g, '')
}

// 全国省份全名列表（来自地图数据）
const allProvinces = (chinaJson.features || []).map((f) => f.properties.name)

// 商品 address（如"四川省成都市…"）归属省份全名
function matchProvince(address) {
  const a = String(address || '')
  return allProvinces.find((full) => a.startsWith(provinceShort(full))) || null
}

// 从商品列表聚合各省在售数
function buildProvCount(list) {
  const counts = {}
  list.forEach((it) => {
    const full = matchProvince(it.address || it.origin)
    if (full) counts[full] = (counts[full] || 0) + 1
  })
  return counts
}

/* 运行时自校准：先按基准渲染，实测地图绘制尺寸，反推精确 layoutSize 使其铺满容器 */
async function fitMap() {
  if (!chart) return
  const el = mapRef.value
  if (!el) return
  const W = el.clientWidth
  const H = el.clientHeight
  if (!W || !H) return
  const base = 1000
  chart.setOption({ series: [{ layoutSize: base }] })
  const p1 = chart.convertToPixel({ seriesIndex: 0 }, [73.5, 53.6]) // 西北角（新疆顶）
  const p2 = chart.convertToPixel({ seriesIndex: 0 }, [135.1, 3.8]) // 东南角（南海底）
  if (!p1 || !p2) return
  const drawnW = Math.abs(p2[0] - p1[0])
  const drawnH = Math.abs(p2[1] - p1[1])
  if (!drawnW || !drawnH) return
  const size = Math.min((W * 0.98 / drawnW) * base, (H * 0.96 / drawnH) * base)
  chart.setOption({ series: [{ layoutSize: Math.floor(size) }] })
}

function renderMap() {
  if (!mapRef.value) return
  if (!chart) {
    echarts.registerMap('china', chinaJson)
    chart = echarts.init(mapRef.value)
    chart.on('click', (params) => {
      if (!props.clickable) return
      const full = params.name
      const short = provinceShort(full)
      const n = provCount.value[short] || 0
      if (n > 0) {
        router.push({ path: '/shop', query: { province: short } })
      } else {
        ElMessage.info(full + ' 暂无在售商品')
      }
    })
    window.addEventListener('resize', onResize)
  }
  const data = allProvinces.map((full) => ({ name: full, value: provCount.value[provinceShort(full)] || 0 }))
  chart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: '#fff',
      borderColor: '#f0e6d6',
      textStyle: { color: '#333', fontSize: 12 },
      formatter: (p) =>
        `${p.name}<br/>在售 <b style="color:#c8161d">${provCount.value[provinceShort(p.name)] || 0}</b> 件` +
        (props.clickable && (provCount.value[provinceShort(p.name)] || 0) > 0
          ? '<br/><span style="color:#999;font-size:11px">点击查看该省好货</span>'
          : '')
    },
    series: [
      {
        type: 'map',
        map: 'china',
        roam: false,
        layoutCenter: ['50%', '50%'],
        layoutSize: 1000,
        label: { show: true, fontSize: 11, color: '#7a6a56', fontFamily: 'sans-serif' },
        regions: [
          { name: '南海诸岛', label: { show: false }, itemStyle: { areaColor: '#f7efe2' }, emphasis: { disabled: true } }
        ],
        itemStyle: { borderColor: '#fff', borderWidth: 1, areaColor: '#f7efe2' },
        emphasis: {
          label: { show: true, color: '#fff', fontWeight: 700 },
          itemStyle: { areaColor: '#f5a623' }
        },
        select: { disabled: true },
        data: data.map((d) => ({
          ...d,
          itemStyle: { areaColor: d.value >= 3 ? '#c8161d' : d.value >= 2 ? '#e05a4e' : '#f5b56a' }
        }))
      }
    ]
  })
}

function onResize() {
  if (chart) {
    chart.resize()
    fitMap()
  }
}

onMounted(async () => {
  const prods = await get('/api/product/list', { pageNum: 1, pageSize: 100 }).catch(() => null)
  provCount.value = buildProvCount(prods?.data?.list || [])
  renderMap()
  fitMap()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.china-map {
  width: 100%;
  height: 100%;
  min-height: 300px;
}
</style>
