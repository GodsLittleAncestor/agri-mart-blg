<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">农户说</h2>
      <el-input v-model="keyword" placeholder="搜索助农故事、农产品" clearable style="width: 260px"
                @keyup.enter="search" @clear="search">
        <template #append>
          <el-button @click="search">搜索</el-button>
        </template>
      </el-input>
    </div>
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
      <div v-if="!loading && !list.length" class="empty">没有找到相关作品</div>
    </div>
    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                     v-model:current-page="pageNum" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { get } from '../api'
import SmartImage from '../components/SmartImage.vue'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 12
const keyword = ref('')
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await get('/api/feed/list', {
      pageNum: pageNum.value,
      pageSize,
      keyword: keyword.value
    })
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  pageNum.value = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  min-height: 200px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 28px;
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
