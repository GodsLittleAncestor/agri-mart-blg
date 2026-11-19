<template>
  <div v-loading="loading" class="page detail-page">
    <template v-if="data">
      <div class="main card">
        <h1>{{ data.post.title }}</h1>
        <div class="author" @click="$router.push('/farmer/' + data.post.farmerName)">
          <el-avatar :size="36">{{ data.post.farmerName.slice(0, 1) }}</el-avatar>
          <span>{{ data.farmer?.realName || data.post.farmerName }}</span>
          <el-tag v-if="data.farmer?.level" size="small" type="success" effect="plain">{{ data.farmer.level }} 级</el-tag>
        </div>

        <video v-if="data.post.mediaType === 2 && data.post.videoUrl"
               :src="data.post.videoUrl" controls class="media"></video>
        <div v-else class="media media-img">
          <SmartImage :src="data.post.cover" :placeholder="data.post.title" />
        </div>

        <p class="content">{{ data.post.content }}</p>

        <div class="post-actions">
          <el-button :type="liked ? 'success' : 'default'" plain round @click="like">
            <Heart :size="15" style="margin-right: 6px" :fill="liked ? 'currentColor' : 'none'" />
            点赞 {{ likeCount }}
          </el-button>
        </div>

        <div v-if="data.products.length" class="goods">
          <div class="goods-title">作品里的货</div>
          <div v-for="p in data.products" :key="p.orderId" class="goods-item"
               @click="$router.push('/product/' + p.orderId)">
            <div class="goods-thumb">{{ p.title.slice(0, 2) }}</div>
            <div class="goods-info">
              <div class="goods-name">{{ p.title }}</div>
              <div class="price">¥{{ p.price }}</div>
            </div>
            <el-button type="success" plain size="small">去看看</el-button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { get, post } from '../api'
import { Heart } from 'lucide-vue-next'
import SmartImage from '../components/SmartImage.vue'

const route = useRoute()
const data = ref(null)
const loading = ref(true)
const liked = ref(false)
const likeCount = ref(0)

async function like() {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    return
  }
  if (liked.value) return
  await post('/api/feed/like/' + route.params.id)
  liked.value = true
  likeCount.value++
  ElMessage.success('已为这份助农心意点赞')
}

onMounted(async () => {
  try {
    const res = await get('/api/feed/detail/' + route.params.id)
    data.value = res.data
    likeCount.value = res.data.post.likeCount || 0
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.detail-page {
  width: 860px;
}

.main h1 {
  font-size: 26px;
  margin: 0 0 16px;
}

.author {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  cursor: pointer;
}

.media {
  width: 100%;
  border-radius: 10px;
  margin-bottom: 18px;
  background: #000;
}

.content {
  font-size: 15px;
  line-height: 1.9;
  color: #343a40;
}

.post-actions {
  display: flex;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed var(--line);
}

.goods {
  margin-top: 28px;
  border-top: 1px dashed var(--line);
  padding-top: 20px;
}

.goods-title {
  font-weight: 700;
  margin-bottom: 14px;
}

.goods-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
}

.goods-thumb {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  background: var(--brand-light);
  color: var(--brand);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}

.goods-info {
  flex: 1;
}

.goods-name {
  font-weight: 600;
  margin-bottom: 4px;
}
</style>
