<template>
  <div class="page">
    <h2 class="section-title">农户工作台</h2>
    <el-tabs v-model="tab" class="tabs" @tab-change="onTab">
      <el-tab-pane label="发布商品" name="product">
        <el-form :model="product" label-width="100px" style="max-width: 620px">
          <el-alert v-if="editingProductId" type="success" :closable="false" show-icon
                    :title="'正在编辑商品 #' + editingProductId" style="margin-bottom: 14px" />
          <el-form-item label="商品标题"><el-input v-model="product.title" /></el-form-item>
          <el-form-item label="价格"><el-input-number v-model="product.price" :min="0" :precision="2" /></el-form-item>
          <el-form-item label="产地"><el-input v-model="product.address" /></el-form-item>
          <el-form-item label="描述"><el-input v-model="product.content" type="textarea" :rows="3" /></el-form-item>
          <el-form-item label="商品图片">
            <div class="materials-list">
              <div v-for="(p, i) in productPictures" :key="p" class="material-item">
                <el-image :src="imgUrl(p)" fit="cover" :preview-src-list="productPictures.map(imgUrl)"
                          :initial-index="i" style="width: 100%; height: 100%" />
                <span class="material-del" @click="removeProductPic(i)">×</span>
              </div>
              <el-upload v-if="productPictures.length < 5" :action="uploadUrl" :headers="uploadHeaders"
                         :show-file-list="false" accept="image/*"
                         :on-success="onProductPicUploaded" class="material-upload">
                <div class="upload-cta">
                  <Upload :size="20" color="#999" />
                  <span>{{ productPictures.length ? '继续添加' : '上传图片' }}</span>
                </div>
              </el-upload>
            </div>
            <div class="muted" style="font-size: 12px; margin-top: 6px">
              最多 5 张，支持 jpg/png/webp，第一张为商品主图，4:3 最佳，不上传则使用品类占位图
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="publishProduct">{{ editingProductId ? '保存修改' : '发布' }}</el-button>
            <el-button v-if="editingProductId" @click="cancelProductEdit">取消编辑</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="myProducts" size="small" style="margin-top: 20px">
          <el-table-column prop="orderId" label="ID" width="80" />
          <el-table-column prop="title" label="商品" />
          <el-table-column prop="price" label="价格" width="120" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button size="small" text type="success" @click="editProduct(row)">编辑</el-button>
              <el-button size="small" text type="danger" @click="offProduct(row)">下架</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="设置档期" name="slot">
        <el-form :model="slot" label-width="110px" style="max-width: 680px">
          <el-alert v-if="editingSlotId" type="success" :closable="false" show-icon
                    :title="'正在修改档期 #' + editingSlotId" style="margin-bottom: 14px" />
          <el-form-item label="商品名称"><el-input v-model="slot.productName" /></el-form-item>
          <el-form-item label="品类"><el-input v-model="slot.category" placeholder="蔬菜 / 水果 / 茶叶" /></el-form-item>
          <el-form-item label="关联商品">
            <el-select v-model="slot.orderId" placeholder="可不选">
              <el-option v-for="p in myProducts" :key="p.orderId" :label="p.title" :value="p.orderId" />
            </el-select>
          </el-form-item>
          <el-form-item label="开订日">
            <el-date-picker v-model="slot.slotOpen" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
          </el-form-item>
          <el-form-item label="截止日">
            <el-date-picker v-model="slot.slotClose" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
          </el-form-item>
          <el-form-item label="上市日">
            <el-date-picker v-model="slot.shipStart" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
          </el-form-item>
          <el-form-item label="放量上限"><el-input-number v-model="slot.quota" :min="1" /></el-form-item>
          <el-form-item label="定金比例">
            <el-input-number v-model="slot.depositRate" :min="0.1" :max="0.3" :step="0.05" :precision="2" />
          </el-form-item>
          <el-form-item label="参考单价"><el-input-number v-model="slot.priceRef" :min="0" :precision="2" /></el-form-item>
          <el-form-item label="档期说明"><el-input v-model="slot.remark" type="textarea" :rows="2" /></el-form-item>
          <el-form-item>
            <el-button type="success" @click="saveSlot">{{ editingSlotId ? '保存修改' : '提交审核' }}</el-button>
            <el-button v-if="editingSlotId" @click="cancelSlotEdit">取消修改</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="mySlots" size="small" style="margin-top: 16px">
          <el-table-column prop="slotNo" label="档期号" width="200" />
          <el-table-column prop="productName" label="商品" width="120" />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="slotStatusType(row.status)" effect="plain">{{ slotStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="份额" width="120">
            <template #default="{ row }">{{ row.sold }} / {{ row.quota }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button v-if="row.status === 0 || row.status === 1 || row.status === 3"
                         size="small" text type="success" @click="editSlot(row)">修改</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="发布作品" name="feed">
        <el-form :model="feed" label-width="100px" style="max-width: 620px">
          <el-form-item label="标题"><el-input v-model="feed.title" /></el-form-item>
          <el-form-item label="内容"><el-input v-model="feed.content" type="textarea" :rows="3" /></el-form-item>
          <el-form-item label="封面图片">
            <div class="upload-row">
              <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false"
                         :on-success="onCoverUploaded" accept="image/*">
                <el-button type="success" plain>
                  <Upload :size="14" style="margin-right: 6px" />上传封面
                </el-button>
              </el-upload>
              <el-input v-model="feed.cover" placeholder="上传后自动填充，或直接填写 /upload/xxx.jpg" />
            </div>
          </el-form-item>
          <el-form-item label="视频地址"><el-input v-model="feed.videoUrl" placeholder="选填，填了就是视频作品" /></el-form-item>
          <el-form-item label="挂商品">
            <el-select v-model="feed.productIds" multiple placeholder="最多选 2 个">
              <el-option v-for="p in myProducts" :key="p.orderId" :label="p.title" :value="p.orderId" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="publishFeed">发布</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="myPosts" size="small" style="margin-top: 16px">
          <el-table-column prop="title" label="作品" />
          <el-table-column prop="viewCount" label="浏览" width="100" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button size="small" text type="danger" @click="offPost(row)">下架</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="溯源批次" name="trace">
        <el-form :model="batch" label-width="110px" style="max-width: 680px">
          <el-alert v-if="editingBatchId" type="success" :closable="false" show-icon
                    :title="'正在修改批次 #' + editingBatchId" style="margin-bottom: 14px" />
          <el-form-item label="关联商品">
            <el-select v-model="batch.orderId">
              <el-option v-for="p in myProducts" :key="p.orderId" :label="p.title" :value="p.orderId" />
            </el-select>
          </el-form-item>
          <el-form-item label="商品名称"><el-input v-model="batch.productName" /></el-form-item>
          <el-form-item label="品类"><el-input v-model="batch.category" /></el-form-item>
          <el-form-item label="产地"><el-input v-model="batch.origin" /></el-form-item>
          <el-form-item label="经纬度">
            <el-input v-model="batch.lng" placeholder="经度，如 105.2368" style="width: 180px; margin-right: 8px" />
            <el-input v-model="batch.lat" placeholder="纬度，如 28.2075" style="width: 180px" />
          </el-form-item>
          <el-form-item label="气候参数">
            <el-input-number v-model="batch.altitude" placeholder="海拔" :min="0" />
            <el-input-number v-model="batch.avgTemp" placeholder="年均温" :precision="1" style="margin-left: 8px" />
            <el-input-number v-model="batch.rainfall" placeholder="年降水" :min="0" style="margin-left: 8px" />
          </el-form-item>
          <el-form-item label="气候结论"><el-input v-model="batch.climateNote" type="textarea" :rows="2" /></el-form-item>
          <el-form-item label="产地故事"><el-input v-model="batch.story" type="textarea" :rows="2" /></el-form-item>
          <el-form-item>
            <el-button type="success" @click="createBatch">{{ editingBatchId ? '保存修改' : '创建批次' }}</el-button>
            <el-button v-if="editingBatchId" @click="cancelBatchEdit">取消修改</el-button>
          </el-form-item>
        </el-form>

        <div v-if="currentBatch" class="node-box">
          <div class="node-head">
            <b>批次 {{ currentBatch.batch.batchNo }}</b>
            <el-button size="small" type="success" @click="submitBatch">提交审核</el-button>
          </div>
          <el-form :inline="true" :model="node" class="node-form">
            <el-form-item>
              <el-select v-model="node.nodeType" placeholder="节点类型" style="width: 150px">
                <el-option v-for="(v, k) in nodeTypes" :key="k" :label="v" :value="k" />
              </el-select>
            </el-form-item>
            <el-form-item><el-input v-model="node.title" placeholder="节点标题" style="width: 180px" /></el-form-item>
            <el-form-item>
              <el-date-picker v-model="node.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
            </el-form-item>
            <el-form-item><el-input v-model="node.content" placeholder="说明" style="width: 240px" /></el-form-item>
            <el-form-item>
              <el-button type="success" plain @click="addNode">添加节点</el-button>
            </el-form-item>
          </el-form>
          <el-table :data="currentBatch.nodes" size="small">
            <el-table-column label="类型" width="120">
              <template #default="{ row }">{{ row.typeName }}</template>
            </el-table-column>
            <el-table-column label="日期" width="140">
              <template #default="{ row }">{{ row.node.startDate }}</template>
            </el-table-column>
            <el-table-column label="标题">
              <template #default="{ row }">{{ row.node.title }}</template>
            </el-table-column>
          </el-table>
        </div>

        <el-table :data="myBatches" size="small" style="margin-top: 16px">
          <el-table-column prop="batchNo" label="批次号" width="200" />
          <el-table-column prop="productName" label="商品" width="120" />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="batchStatusType(row.status)" effect="plain">{{ batchStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button size="small" text type="success" @click="openBatch(row)">录入节点</el-button>
              <el-button v-if="row.status === 0 || row.status === 3"
                         size="small" text type="success" @click="editBatch(row)">修改</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from 'lucide-vue-next'
import { get, post, put } from '../api'

const tab = ref('product')
const myProducts = ref([])
const mySlots = ref([])
const myPosts = ref([])
const myBatches = ref([])
const currentBatch = ref(null)
const nodeTypes = ref({})
const editingProductId = ref(null)
const editingSlotId = ref(null)
const editingBatchId = ref(null)

const uploadUrl = (import.meta.env.VITE_APP_Address || 'http://localhost:9090') + '/api/upload'
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: 'Bearer ' + token } : {}
})

const product = reactive({ title: '', price: 0, address: '', content: '', picture: '' })

/* 商品图片：多图上传，最多 5 张，提交时合并为逗号分隔存 picture */
const MAX_PICS = 5
const productPictures = ref([])

/* 图片：上传接口返回 /upload/... 相对路径，展示与提交统一处理 */
function imgUrl(url) {
  if (!url) return ''
  return url.startsWith('http') ? url : (import.meta.env.VITE_APP_Address || 'http://localhost:9090') + url
}

function onProductPicUploaded(res) {
  if (res.code === 200) {
    if (productPictures.value.length >= MAX_PICS) {
      ElMessage.warning(`最多上传 ${MAX_PICS} 张图片`)
      return
    }
    productPictures.value.push(res.data)
    ElMessage.success('图片已上传')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

function removeProductPic(i) {
  productPictures.value.splice(i, 1)
}
const slot = reactive({
  productName: '', category: '', orderId: null, slotOpen: '', slotClose: '', shipStart: '',
  quota: 100, depositRate: 0.2, priceRef: 0, remark: ''
})
const feed = reactive({ title: '', content: '', cover: '', videoUrl: '', productIds: [] })
const batch = reactive({
  orderId: null, productName: '', category: '', origin: '', lng: '', lat: '',
  altitude: 0, avgTemp: 0, rainfall: 0, climateNote: '', story: ''
})
const node = reactive({ nodeType: 'plant', title: '', startDate: '', content: '' })

function slotStatusText(s) {
  return ['草稿', '待审核', '在售', '售罄', '已上市', '已关闭'][s] || '未知'
}

function slotStatusType(s) {
  return ['info', 'warning', 'success', 'info', 'info', 'info'][s] || 'info'
}

function batchStatusText(s) {
  return ['草稿', '待审核', '已通过', '已驳回'][s] || '未知'
}

function batchStatusType(s) {
  return ['info', 'warning', 'success', 'danger'][s] || 'info'
}

async function load() {
  const [p, s, f, b] = await Promise.all([
    get('/api/product/my'),
    get('/api/season/my-slots'),
    get('/api/feed/my'),
    get('/api/trace/my')
  ])
  myProducts.value = p.data || []
  mySlots.value = s.data || []
  myPosts.value = f.data || []
  myBatches.value = b.data || []
}

function onTab() {}

async function publishProduct() {
  product.picture = productPictures.value.join(',')
  if (editingProductId.value) {
    await put('/api/product/update', { orderId: editingProductId.value, ...product })
    ElMessage.success('商品已更新')
    editingProductId.value = null
    Object.assign(product, { title: '', price: 0, address: '', content: '', picture: '' })
    productPictures.value = []
  } else {
    await post('/api/product/publish', product)
    ElMessage.success('商品已发布')
    Object.assign(product, { title: '', price: 0, address: '', content: '', picture: '' })
    productPictures.value = []
  }
  load()
}

function editProduct(row) {
  editingProductId.value = row.orderId
  Object.assign(product, {
    title: row.title, price: Number(row.price), address: row.address, content: row.content || '',
    picture: row.picture || ''
  })
  productPictures.value = (row.picture || '').split(',').map((s) => s.trim()).filter(Boolean).slice(0, MAX_PICS)
}

function cancelProductEdit() {
  editingProductId.value = null
  Object.assign(product, { title: '', price: 0, address: '', content: '', picture: '' })
  productPictures.value = []
}

async function offProduct(row) {
  await put('/api/product/off/' + row.orderId)
  ElMessage.success('已下架')
  load()
}

async function saveSlot() {
  if (editingSlotId.value) {
    await put('/api/season/slot', { slotId: editingSlotId.value, ...slot })
    ElMessage.success('档期已更新')
    editingSlotId.value = null
  } else {
    await post('/api/season/slot', slot)
    ElMessage.success('档期已提交审核')
  }
  load()
}

function editSlot(row) {
  editingSlotId.value = row.slotId
  Object.assign(slot, {
    productName: row.productName, category: row.category, orderId: row.orderId,
    slotOpen: row.slotOpen, slotClose: row.slotClose, shipStart: row.shipStart,
    quota: Number(row.quota), depositRate: Number(row.depositRate),
    priceRef: Number(row.priceRef), remark: row.remark || ''
  })
}

function cancelSlotEdit() {
  editingSlotId.value = null
  Object.assign(slot, {
    productName: '', category: '', orderId: null, slotOpen: '', slotClose: '', shipStart: '',
    quota: 100, depositRate: 0.2, priceRef: 0, remark: ''
  })
}

function onCoverUploaded(res) {
  if (res && res.code === 200 && res.data) {
    feed.cover = res.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(res?.message || '上传失败')
  }
}

async function offPost(row) {
  await put('/api/feed/off/' + row.postId)
  ElMessage.success('作品已下架')
  load()
}

async function publishFeed() {
  await post('/api/feed/publish', feed)
  ElMessage.success('作品已发布')
  load()
}

async function createBatch() {
  if (editingBatchId.value) {
    await put('/api/trace/batch', { batchId: editingBatchId.value, ...batch })
    ElMessage.success('批次已更新')
    editingBatchId.value = null
    Object.assign(batch, {
      orderId: null, productName: '', category: '', origin: '', lng: '', lat: '',
      altitude: 0, avgTemp: 0, rainfall: 0, climateNote: '', story: ''
    })
    load()
  } else {
    const res = await post('/api/trace/batch', batch)
    ElMessage.success('批次已创建，请录入节点')
    load()
    openBatch({ batchId: res.data })
  }
}

function editBatch(row) {
  editingBatchId.value = row.batchId
  Object.assign(batch, {
    orderId: row.orderId, productName: row.productName, category: row.category,
    origin: row.origin, lng: String(row.lng ?? ''), lat: String(row.lat ?? ''),
    altitude: Number(row.altitude || 0), avgTemp: Number(row.avgTemp || 0),
    rainfall: Number(row.rainfall || 0), climateNote: row.climateNote || '', story: row.story || ''
  })
}

function cancelBatchEdit() {
  editingBatchId.value = null
  Object.assign(batch, {
    orderId: null, productName: '', category: '', origin: '', lng: '', lat: '',
    altitude: 0, avgTemp: 0, rainfall: 0, climateNote: '', story: ''
  })
}

async function openBatch(row) {
  const res = await get('/api/trace/batch/' + row.batchId)
  currentBatch.value = res.data
  nodeTypes.value = res.data.types || {}
  node.batchId = row.batchId
}

async function addNode() {
  await post('/api/trace/node', { ...node, batchId: currentBatch.value.batch.batchId })
  ElMessage.success('节点已添加')
  openBatch({ batchId: currentBatch.value.batch.batchId })
}

async function submitBatch() {
  await post(`/api/trace/batch/${currentBatch.value.batch.batchId}/submit`)
  ElMessage.success('已提交审核')
  load()
  currentBatch.value = null
}

onMounted(load)
</script>

<style scoped>
.tabs {
  background: #fff;
  border-radius: 12px;
  padding: 8px 20px 20px;
  border: 1px solid var(--line);
}

.node-box {
  margin-top: 24px;
  border: 1px dashed var(--line);
  border-radius: 10px;
  padding: 16px;
}

.node-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.node-form {
  margin-bottom: 8px;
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

/* 商品多图上传 */
.materials-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.material-item {
  position: relative;
  width: 100px;
  height: 75px;
  border: 1px solid var(--line);
  overflow: hidden;
}
.material-del {
  position: absolute;
  top: 0;
  right: 0;
  width: 20px;
  height: 20px;
  line-height: 18px;
  text-align: center;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}
.material-del:hover { background: var(--brand); }
.material-upload {
  width: 100px;
  height: 75px;
  border: 1px dashed var(--line);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.material-upload:hover { border-color: var(--brand); }
.upload-cta {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  color: var(--muted);
}
</style>
