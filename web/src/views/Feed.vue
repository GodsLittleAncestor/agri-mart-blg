<template>
  <div class="page">
    <h2 class="section-title">农户说</h2>
    <div v-loading="loading" class="grid">
      <div v-for="p in list" :key="p.postId" class="post" @click="$router.push('/feed/' + p.postId)">
        <div class="cover">
          <SmartImage :src="p.cover" :placeholder="p.title" />
          <span v-if="p.mediaType === 2" class="badge">视频</span>
        </div>
        <div class="body">
          <div class="title">{{ p.title }}</div>
          <div class="muted">{{ p.content }}</div>
          <div class="meta">
            <span>{{ p.farmerName }}</span>
            <span>{{ p.viewCount }} 次浏览</span>
          </div>
        </div>
      </div>
      <div v-if="!loading && !list.length" class="empty">还没有作品</div>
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
    const res = await get('/api/feed/list', { pageNum: 1, pageSize: 12 })
    list.value = res.data?.list || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.post {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.post:hover {
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.08);
}

.cover {
  height: 200px;
  background: var(--brand-light);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand);
  font-size: 30px;
  font-weight: 800;
  position: relative;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.badge {
  position: absolute;
  right: 10px;
  top: 10px;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
}

.body {
  padding: 14px 16px 18px;
}

.title {
  font-weight: 700;
  margin-bottom: 8px;
}

.body .muted {
  height: 40px;
  overflow: hidden;
  line-height: 1.6;
}

.meta {
  display: flex;
  justify-content: space-between;
  color: var(--muted);
  font-size: 12px;
  margin-top: 12px;
}
</style>
