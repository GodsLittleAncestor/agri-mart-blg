<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">AI 膳食建议</h2>
      <span class="muted">食材营养库 · 膳食指南 · 我的营养报告</span>
    </div>

    <el-alert type="info" :closable="false" style="margin-bottom: 20px"
              title="营养数值参考《中国食物成分表（第 6 版）》与 USDA 数据整理，建议由规则生成，不构成医疗或营养诊断建议。" />

    <!-- 膳食指南 -->
    <h2 class="section-title" style="margin-bottom: 16px">膳食指南要点 <span class="muted" style="font-size: 13px; font-weight: 400">《中国居民膳食指南（2022）》</span></h2>
    <div class="guide-grid">
      <div v-for="g in guides" :key="g.t" class="card guide">
        <div class="g-icon" :style="{ background: g.bg }"><component :is="g.icon" :size="18" /></div>
        <div>
          <div class="g-title">{{ g.t }}</div>
          <div class="muted">{{ g.d }}</div>
        </div>
      </div>
    </div>

    <!-- 食材营养库 -->
    <div class="lib-head">
      <h2 class="section-title" style="margin: 0">食材营养库</h2>
      <span class="muted">每 100 克可食部 · 共 {{ filtered.length }} 种</span>
      <div style="margin-left: auto; display: flex; gap: 12px; align-items: center">
        <el-input v-model="keyword" placeholder="搜索食材，如 菠菜" style="width: 220px" clearable>
          <template #prefix><Search :size="14" /></template>
        </el-input>
        <el-radio-group v-model="cat">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button v-for="c in cats" :key="c" :label="c">{{ c }}</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    <div class="food-grid">
      <div v-for="f in filtered" :key="f.name" class="card food">
        <div class="food-top">
          <span class="food-name">{{ f.name }}</span>
          <el-tag size="small" effect="plain">{{ f.cat }}</el-tag>
        </div>
        <div class="food-energy">
          <Flame :size="16" style="color: var(--brand)" />
          <b>{{ f.energy }}</b><span class="muted">千卡</span>
        </div>
        <div class="food-chips">
          <span class="chip">蛋白质 {{ f.protein }}g</span>
          <span class="chip">膳食纤维 {{ f.fiber }}g</span>
          <span class="chip" v-if="f.fat != null">脂肪 {{ f.fat }}g</span>
        </div>
        <div class="muted food-tip">{{ f.tip }}</div>
      </div>
    </div>
    <div v-if="!filtered.length" class="empty">没有找到匹配的食材</div>

    <!-- 我的营养报告 -->
    <h2 class="section-title" style="margin: 28px 0 16px">我的营养报告</h2>
    <div class="card">
      <template v-if="loggedIn">
        <el-table :data="advices" size="large">
          <el-table-column prop="purchaseId" label="关联订单" width="110">
            <template #default="{ row }">
              <el-link type="success" @click="$router.push('/order/' + row.purchaseId)">#{{ row.purchaseId }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="热量" width="100">
            <template #default="{ row }">{{ row.energy }} 千卡</template>
          </el-table-column>
          <el-table-column label="蛋白质" width="110">
            <template #default="{ row }">{{ row.protein }} g</template>
          </el-table-column>
          <el-table-column label="膳食纤维" width="110">
            <template #default="{ row }">{{ row.fiber }} g</template>
          </el-table-column>
          <el-table-column label="食材种类" width="100">
            <template #default="{ row }">{{ row.varietyCount }} 种</template>
          </el-table-column>
          <el-table-column prop="adviceText" label="膳食建议" min-width="240" />
        </el-table>
        <div v-if="!advices.length" class="empty">订单完成后会自动按食材营养库生成营养报告</div>
      </template>
      <div v-else class="empty" style="padding: 32px 0">
        登录后可查看每笔订单的营养计算结果
        <div style="margin-top: 14px">
          <el-button type="success" @click="$router.push('/login')">去登录</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { get } from '../api'
import { Search, Flame, Salad, Scale, Carrot, Drumstick, Fish, Droplets } from 'lucide-vue-next'

const keyword = ref('')
const cat = ref('')
const advices = ref([])
const loggedIn = computed(() => !!localStorage.getItem('token'))

const guides = [
  { t: '食物多样，合理搭配', d: '每天 12 种以上食物，每周 25 种以上，谷薯是能量基础', icon: Salad, bg: 'var(--brand-light)' },
  { t: '吃动平衡，健康体重', d: '每周至少 150 分钟中等强度运动，食不过量', icon: Scale, bg: '#fdf1dc' },
  { t: '多吃蔬果、全谷、大豆', d: '餐餐有蔬菜，天天有水果，深色蔬菜应占一半', icon: Carrot, bg: '#dcf5ec' },
  { t: '适量鱼、禽、蛋、瘦肉', d: '优先鱼禽，吃鸡蛋不弃蛋黄，少吃加工肉制品', icon: Drumstick, bg: '#fde8e9' },
  { t: '少盐少油，控糖限酒', d: '每日盐不超过 5 克，油 25–30 克，添加糖少于 25 克', icon: Fish, bg: '#e8eefc' },
  { t: '规律进餐，足量饮水', d: '一日三餐定时定量，每天饮水 1500–1700 毫升', icon: Droplets, bg: '#e6f7fb' }
]

// 食材营养库（每 100 克可食部，参考《中国食物成分表（第 6 版）》整理）
const foods = [
  { name: '菠菜', cat: '蔬菜', energy: 24, protein: 2.6, fat: 0.3, fiber: 1.7, tip: '叶酸与铁的常见来源，草酸较多，建议焯水后烹调' },
  { name: '番茄', cat: '蔬菜', energy: 15, protein: 0.9, fat: 0.2, fiber: 0.5, tip: '番茄红素经加热更易吸收，适合做熟吃' },
  { name: '西兰花', cat: '蔬菜', energy: 27, protein: 3.5, fat: 0.4, fiber: 2.6, tip: '维生素C含量突出，快炒或蒸制保留更多' },
  { name: '胡萝卜', cat: '蔬菜', energy: 32, protein: 1.0, fat: 0.2, fiber: 1.1, tip: 'β-胡萝卜素为脂溶性，与油脂同食更好' },
  { name: '山药', cat: '蔬菜', energy: 57, protein: 1.9, fat: 0.2, fiber: 0.8, tip: '替代部分主食，蒸煮为宜' },
  { name: '香菇', cat: '蔬菜', energy: 26, protein: 2.2, fat: 0.3, fiber: 3.3, tip: '膳食纤维与呈味氨基酸丰富，提鲜少放盐' },
  { name: '红薯', cat: '蔬菜', energy: 61, protein: 0.7, fat: 0.2, fiber: 1.6, tip: '替代部分精米白面，蒸烤均可' },
  { name: '苹果', cat: '水果', energy: 52, protein: 0.2, fat: 0.2, fiber: 1.2, tip: '果胶丰富，连皮吃纤维更高，注意洗净' },
  { name: '柚子', cat: '水果', energy: 42, protein: 0.4, fat: 0.2, fiber: 0.4, tip: '冬令时令水果，维生素C较好' },
  { name: '猕猴桃', cat: '水果', energy: 61, protein: 0.8, fat: 0.6, fiber: 2.6, tip: '维生素C含量高，一天一个即可' },
  { name: '脐橙', cat: '水果', energy: 48, protein: 0.9, fat: 0.2, fiber: 0.6, tip: '榨汁损失膳食纤维，建议直接吃' },
  { name: '香蕉', cat: '水果', energy: 93, protein: 1.4, fat: 0.2, fiber: 1.2, tip: '钾含量较高，运动后补充合适' },
  { name: '糙米', cat: '粮油', energy: 348, protein: 7.7, fat: 2.7, fiber: 3.4, tip: '保留米糠层，B族维生素是精米的4倍' },
  { name: '燕麦', cat: '粮油', energy: 367, protein: 15.0, fat: 6.7, fiber: 5.3, tip: 'β-葡聚糖有助于控制血脂，选原片燕麦' },
  { name: '玉米', cat: '粮油', energy: 112, protein: 4.0, fat: 1.2, fiber: 2.9, tip: '粗粮细作皆宜，当主食部分替代' },
  { name: '花生', cat: '粮油', energy: 574, protein: 24.8, fat: 44.3, fiber: 5.5, tip: '坚果油脂高，每天一小把即可' },
  { name: '黄豆', cat: '豆类', energy: 390, protein: 35.0, fat: 16.0, fiber: 15.5, tip: '植物蛋白优等生，豆浆豆腐都好用' },
  { name: '豆腐', cat: '豆类', energy: 84, protein: 8.1, fat: 3.7, fiber: 0.4, tip: '钙含量因凝固剂而异，石膏豆腐更高' },
  { name: '绿豆', cat: '豆类', energy: 329, protein: 21.6, fat: 0.8, fiber: 6.4, tip: '夏季煮汤解暑，不去皮纤维更高' },
  { name: '鸡胸肉', cat: '肉禽', energy: 118, protein: 24.6, fat: 1.9, fiber: 0, tip: '高蛋白低脂肪，水煮或少油煎' },
  { name: '猪瘦肉', cat: '肉禽', energy: 143, protein: 20.3, fat: 6.2, fiber: 0, tip: '血红素铁易吸收，适量摄入' },
  { name: '鸡蛋', cat: '蛋类', energy: 139, protein: 13.3, fat: 8.8, fiber: 0, tip: '氨基酸组成接近人体需要，水煮最好' },
  { name: '带鱼', cat: '水产', energy: 127, protein: 17.7, fat: 4.9, fiber: 0, tip: '海产DHA来源，清炖少炸' },
  { name: '鲫鱼', cat: '水产', energy: 108, protein: 17.1, fat: 2.7, fiber: 0, tip: '炖汤豆腐同煮，蛋白互补' },
  { name: '虾', cat: '水产', energy: 93, protein: 18.6, fat: 0.8, fiber: 0, tip: '低脂高蛋白，白灼保留鲜味' },
  { name: '牛奶', cat: '乳品', energy: 54, protein: 3.0, fat: 3.2, fiber: 0, tip: '每日300毫升液态奶，乳糖不耐可换酸奶' }
]

const cats = [...new Set(foods.map((f) => f.cat))]

const filtered = computed(() => {
  const k = (keyword.value || '').trim()
  return foods.filter((f) => (!cat.value || f.cat === cat.value) && (!k || f.name.includes(k)))
})

onMounted(() => {
  if (loggedIn.value) {
    get('/api/nutrition/history')
      .then((res) => { advices.value = res.data || [] })
      .catch(() => {})
  }
})
</script>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 14px;
}

/* 指南 */
.guide-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 28px;
}
.guide {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 16px;
}
.g-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand);
  flex-shrink: 0;
}
.g-title {
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 4px;
}
.guide .muted { font-size: 12px; line-height: 1.7; }

/* 营养库 */
.lib-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.food-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}
.food { padding: 16px; }
.food-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.food-name {
  font-size: 16px;
  font-weight: 700;
}
.food-energy {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-bottom: 10px;
}
.food-energy b {
  font-size: 24px;
  color: var(--brand);
}
.food-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}
.chip {
  background: var(--bg);
  border: 1px solid var(--line);
  border-radius: 999px;
  font-size: 12px;
  color: var(--muted);
  padding: 2px 10px;
}
.food-tip {
  font-size: 12px;
  line-height: 1.7;
}
</style>
