<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">农技百科</h2>
      <el-button plain @click="$router.push('/qa')">去问专家</el-button>
    </div>
    <div v-loading="loading" class="list">
      <div v-for="k in list" :key="k.knowledgeId" class="item card" @click="$router.push('/knowledge/' + k.knowledgeId)">
        <div class="cover">
          <SmartImage :src="k.picPath" :placeholder="k.title" />
        </div>
        <div class="body">
          <div class="title">{{ k.title }}</div>
          <div class="muted summary">{{ k.content }}</div>
          <div class="meta">
            <span>{{ k.ownName }}</span>
            <span>{{ k.createTime }}</span>
          </div>
        </div>
      </div>
      <div v-if="!loading && !list.length" class="empty">还没有文章</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { get } from '../api'
import SmartImage from '../components/SmartImage.vue'

const list = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await get('/api/knowledge/list')
    list.value = res.data || []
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
  margin-bottom: 18px;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.item {
  display: flex;
  gap: 18px;
  cursor: pointer;
}

.item:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.06);
}

.cover {
  width: 160px;
  height: 110px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.body {
  flex: 1;
}

.title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
}

.summary {
  height: 44px;
  overflow: hidden;
  line-height: 1.6;
}

.meta {
  display: flex;
  gap: 16px;
  color: var(--muted);
  font-size: 12px;
  margin-top: 10px;
}
</style>
