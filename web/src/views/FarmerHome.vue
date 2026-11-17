<template>
  <div v-loading="loading" class="page">
    <div class="cover">
      <SmartImage :src="profile?.coverImg" :placeholder="profile?.origin || name" />
    </div>

    <div class="profile card">
      <el-avatar :size="72" class="avatar" :src="avatarUrl">
        {{ (profile?.realName || name).slice(0, 1) }}
      </el-avatar>
      <div class="info">
        <div class="name">
          {{ profile?.realName || name }}
          <el-tag v-if="profile?.level" type="success" effect="dark">{{ profile.level }} 级认证</el-tag>
        </div>
        <div class="muted">{{ profile?.bio }}</div>
        <div class="stats">
          <span><b>{{ posts.length }}</b> 作品</span>
          <span><b>{{ products.length }}</b> 商品</span>
          <span><b>{{ profile?.landArea || 0 }}</b> 亩地</span>
          <span>{{ profile?.origin }}</span>
        </div>
      </div>
      <el-button v-if="isSelf" plain @click="$router.push('/workbench')">进入工作台</el-button>
    </div>

    <el-tabs v-model="tab" class="tabs">
      <el-tab-pane label="作品" name="posts">
        <div class="grid">
          <div v-for="p in posts" :key="p.postId" class="post" @click="$router.push('/feed/' + p.postId)">
            <div class="cover-sm">
              <SmartImage :src="p.cover" :placeholder="p.title" />
            </div>
            <div class="post-title">{{ p.title }}</div>
            <div class="muted">{{ p.viewCount }} 次浏览</div>
          </div>
          <div v-if="!posts.length" class="empty">还没有发布作品</div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="商品" name="products">
        <div class="grid">
          <div v-for="p in products" :key="p.orderId" class="post" @click="$router.push('/product/' + p.orderId)">
            <div class="cover-sm">
              <SmartImage :src="p.picture" :placeholder="p.title" />
            </div>
            <div class="post-title">{{ p.title }}</div>
            <div class="price">¥{{ p.price }}</div>
          </div>
          <div v-if="!products.length" class="empty">还没有上架商品</div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { get } from '../api'
import SmartImage from '../components/SmartImage.vue'

const route = useRoute()
const store = useStore()
const name = route.params.name
const profile = ref(null)
const homeUser = ref(null)
const products = ref([])
const posts = ref([])
const tab = ref('posts')
const loading = ref(true)
const avatarUrl = computed(() => homeUser.value?.avatar || '')

const isSelf = computed(() => store.state.user?.userName === name)

onMounted(async () => {
  try {
    const [home, feed] = await Promise.all([
      get('/api/farmer/home/' + name),
      get('/api/feed/list', { pageNum: 1, pageSize: 12, farmerName: name })
    ])
    profile.value = home.data?.profile
    homeUser.value = home.data?.user || null
    products.value = home.data?.products || []
    posts.value = feed.data?.list || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.cover {
  height: 220px;
  border-radius: 14px;
  overflow: hidden;
  margin-bottom: -36px;
  background: linear-gradient(120deg, #2b8a3e, #8ce99a);
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-fallback {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 32px;
  letter-spacing: 4px;
}

.profile {
  display: flex;
  align-items: center;
  gap: 20px;
  margin: 0 24px;
  position: relative;
  z-index: 2;
}

.avatar {
  border: 4px solid #fff;
}

.info {
  flex: 1;
}

.name {
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.stats {
  display: flex;
  gap: 22px;
  margin-top: 12px;
  font-size: 13px;
  color: #495057;
}

.stats b {
  font-size: 17px;
  color: var(--ink);
}

.tabs {
  margin-top: 24px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.post {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.cover-sm {
  height: 150px;
  background: var(--brand-light);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand);
  font-size: 26px;
  font-weight: 800;
}

.cover-sm img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-title {
  padding: 12px 14px 4px;
  font-weight: 600;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.post .muted,
.post .price {
  padding: 0 14px 14px;
  display: block;
}
</style>
