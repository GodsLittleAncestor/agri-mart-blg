<template>
  <div v-loading="loading" class="page">
    <template v-if="data">
      <div class="head">
        <div>
          <h1>{{ data.batch.productName }} · 产地溯源</h1>
          <div class="muted">批次 {{ data.batch.batchNo }} · 采收 {{ data.batch.produceDate }} · 保质期 {{ data.batch.shelfLife }} 天</div>
        </div>
        <el-tag type="success" effect="plain">平台审核通过</el-tag>
      </div>

      <div class="layout">
        <aside class="side">
          <div class="card map-card">
            <div class="map" :style="mapStyle">
              <div class="pin">◎</div>
              <div class="map-name">{{ data.batch.origin }}</div>
              <div class="muted">坐标 {{ data.batch.lng }}, {{ data.batch.lat }}</div>
            </div>
            <div class="climate">
              <div class="climate-item"><b>{{ data.batch.altitude }}</b><span>海拔(m)</span></div>
              <div class="climate-item"><b>{{ data.batch.avgTemp }}</b><span>年均温(℃)</span></div>
              <div class="climate-item"><b>{{ data.batch.rainfall }}</b><span>年降水(mm)</span></div>
              <div class="climate-item"><b>{{ data.batch.frostDays }}</b><span>无霜期(天)</span></div>
            </div>
            <p class="note">{{ data.batch.climateNote }}</p>
          </div>

          <div class="card">
            <div class="side-title">种植者</div>
            <div v-if="data.farmer" class="farmer">
              <el-avatar :size="44" :src="data.farmerUser?.avatar">
                {{ (data.farmer.realName || '').slice(0, 1) }}
              </el-avatar>
              <div>
                <div class="name">
                  {{ data.farmer.realName }}
                  <el-tag size="small" type="success" effect="plain">{{ data.farmer.level }} 级</el-tag>
                </div>
                <div class="muted">{{ data.farmer.landArea }} 亩 · {{ data.farmer.cropCategory }}</div>
              </div>
            </div>
            <p class="story">{{ data.batch.story }}</p>
          </div>
        </aside>

        <section class="card timeline-card">
          <div class="side-title">生产时间轴</div>
          <el-timeline>
            <el-timeline-item v-for="item in data.timeline" :key="item.type"
                              :timestamp="item.done ? item.startDate : '待更新'"
                              :type="item.done ? 'success' : 'info'"
                              :hollow="!item.done">
              <div class="node">
                <div class="node-head">
                  <span class="node-type">{{ item.typeName }}</span>
                  <span class="node-title">{{ item.title || '尚未录入' }}</span>
                </div>
                <p v-if="item.content" class="node-content">{{ item.content }}</p>
                <div v-if="item.imageList && item.imageList.length" class="node-imgs">
                  <el-image
                    v-for="(img, idx) in item.imageList"
                    :key="idx"
                    :src="img"
                    :preview-src-list="item.imageList"
                    fit="cover"
                    class="node-img"
                  />
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </section>
      </div>
    </template>
    <el-empty v-else-if="!loading" description="未找到该批次的溯源信息" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { get } from '../api'

const route = useRoute()
const data = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await get('/api/trace/view/' + route.params.batchNo)
    data.value = res.data
  } catch (e) {
    data.value = null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 20px;
}

.head h1 {
  margin: 0 0 6px;
  font-size: 26px;
}

.layout {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 20px;
  align-items: start;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.map-card {
  padding: 0;
  overflow: hidden;
}

.map {
  height: 190px;
  background: linear-gradient(135deg, #d3f9d8, #b2f2bb);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #2b8a3e;
}

.pin {
  font-size: 34px;
}

.map-name {
  font-weight: 700;
}

.climate {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  padding: 16px 12px;
  gap: 8px;
  text-align: center;
}

.climate-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.climate-item b {
  font-size: 17px;
}

.climate-item span {
  font-size: 11px;
  color: var(--muted);
}

.note {
  margin: 0;
  padding: 0 16px 16px;
  font-size: 13px;
  color: var(--brand);
  line-height: 1.6;
}

.side-title {
  font-weight: 700;
  margin-bottom: 14px;
}

.farmer {
  display: flex;
  align-items: center;
  gap: 12px;
}

.name {
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
}

.story {
  color: #495057;
  font-size: 13px;
  line-height: 1.8;
  margin: 14px 0 0;
}

.node-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.node-type {
  background: var(--brand-light);
  color: var(--brand);
  border-radius: 6px;
  padding: 2px 8px;
  font-size: 12px;
}

.node-title {
  font-weight: 600;
}

.node-imgs {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.node-img {
  width: 110px;
  height: 78px;
  border-radius: 8px;
  overflow: hidden;
  cursor: zoom-in;
}

.node-content {
  margin: 8px 0 0;
  color: #495057;
  font-size: 13px;
  line-height: 1.8;
}
</style>
