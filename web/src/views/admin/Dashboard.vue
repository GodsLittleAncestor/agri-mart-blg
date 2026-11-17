<template>
  <div>
    <h2 class="section-title">数据看板</h2>
    <div class="cards">
      <div class="card metric"><div class="label">注册用户</div><div class="value">{{ data.users || 0 }}</div></div>
      <div class="card metric"><div class="label">在架商品</div><div class="value">{{ data.products || 0 }}</div></div>
      <div class="card metric"><div class="label">预定单</div><div class="value">{{ data.presales || 0 }}</div></div>
      <div class="card metric"><div class="label">已发布批次</div><div class="value">{{ data.publishedBatches || 0 }}</div></div>
    </div>

    <div class="card" style="margin-top: 20px">
      <h3 style="margin-top: 0">近 7 天预定趋势</h3>
      <div class="bars">
        <div v-for="t in data.trend || []" :key="t.day" class="bar-item">
          <div class="bar" :style="{ height: barHeight(t.value) + 'px' }"></div>
          <div class="muted">{{ t.day }}</div>
        </div>
        <div v-if="!(data.trend || []).length" class="empty">暂无数据</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { get } from '../../api'

const data = ref({})

function barHeight(v) {
  const max = Math.max(...(data.value.trend || []).map((x) => x.value), 1)
  return Math.max(8, Math.round((v / max) * 160))
}

onMounted(async () => {
  const res = await get('/api/admin/dashboard')
  data.value = res.data || {}
})
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.metric .label {
  color: var(--muted);
  font-size: 13px;
}

.metric .value {
  font-size: 32px;
  font-weight: 800;
  color: var(--brand);
  margin-top: 8px;
}

.bars {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  height: 200px;
  padding-top: 12px;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.bar {
  width: 40px;
  background: var(--brand);
  border-radius: 6px 6px 0 0;
}
</style>
