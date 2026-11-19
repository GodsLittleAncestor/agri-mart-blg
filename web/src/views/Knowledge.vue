<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin: 0">农技百科</h2>
      <div class="head-actions">
        <el-button plain @click="$router.push('/qa')">去问专家</el-button>
        <el-button v-if="isExpert" type="success" @click="pubVisible = true">
          <PenLine :size="14" style="margin-right: 6px" />发布百科
        </el-button>
      </div>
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

    <el-dialog v-model="pubVisible" title="发布农技百科" width="560px">
      <el-form label-width="80px">
        <el-form-item label="标题"><el-input v-model="pub.title" /></el-form-item>
        <el-form-item label="内容">
          <el-input v-model="pub.content" type="textarea" :rows="6" placeholder="正文支持换行，将展示在文章详情页" />
        </el-form-item>
        <el-form-item label="封面图片">
          <div class="upload-row">
            <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false"
                       :on-success="onPicUploaded" accept="image/*">
              <el-button type="success" plain>
                <Upload :size="14" style="margin-right: 6px" />上传封面
              </el-button>
            </el-upload>
            <el-input v-model="pub.picPath" placeholder="上传后自动填充" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pubVisible = false">取消</el-button>
        <el-button type="success" @click="publish">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, PenLine } from 'lucide-vue-next'
import { get, post } from '../api'
import { useStore } from 'vuex'
import SmartImage from '../components/SmartImage.vue'

const store = useStore()
const list = ref([])
const loading = ref(true)
const pubVisible = ref(false)
const pub = reactive({ title: '', content: '', picPath: '' })
const user = computed(() => store.state.user)
const isExpert = computed(() => ['expert', 'admin'].includes(user.value?.role))

const uploadUrl = (import.meta.env.VITE_APP_Address || 'http://localhost:9090') + '/api/upload'
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: 'Bearer ' + token } : {}
})

function onPicUploaded(res) {
  if (res && res.code === 200 && res.data) {
    pub.picPath = res.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(res?.message || '上传失败')
  }
}

async function publish() {
  if (!pub.title.trim() || !pub.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  await post('/api/knowledge/publish', { ...pub })
  ElMessage.success('百科已发布')
  pubVisible.value = false
  Object.assign(pub, { title: '', content: '', picPath: '' })
  load()
}

async function load() {
  try {
    const res = await get('/api/knowledge/list')
    list.value = res.data || []
  } finally {
    loading.value = false
  }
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

.head-actions {
  display: flex;
  gap: 0;
}

.upload-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.upload-row .el-upload {
  flex-shrink: 0;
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
