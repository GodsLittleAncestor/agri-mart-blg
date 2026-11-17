<template>
  <div v-loading="loading" class="page article">
    <template v-if="data">
      <h1>{{ data.title }}</h1>
      <div class="meta muted">{{ data.ownName }} · {{ data.createTime }}</div>
      <div v-if="data.picPath" class="pic">
        <SmartImage :src="data.picPath" :placeholder="data.title" />
      </div>
      <p class="content">{{ data.content }}</p>
      <el-button plain @click="$router.push('/qa')">相关问题问专家</el-button>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { get } from '../api'
import SmartImage from '../components/SmartImage.vue'

const route = useRoute()
const data = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await get('/api/knowledge/detail/' + route.params.id)
    data.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.article {
  width: 820px;
}

h1 {
  font-size: 26px;
  margin: 0 0 10px;
}

.meta {
  margin-bottom: 20px;
}

.pic {
  height: 260px;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 20px;
}

.content {
  font-size: 15px;
  line-height: 2;
  color: #343a40;
  margin-bottom: 24px;
}
</style>
