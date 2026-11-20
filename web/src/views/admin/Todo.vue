<template>
  <div>
    <h2 class="section-title">待办中心</h2>
    <div class="cards">
      <div class="card metric" @click="tab = 'farmer'">
        <div class="label">农户认证</div><div class="value">{{ todo.farmerCert || 0 }}</div>
      </div>
      <div class="card metric" @click="tab = 'slot'">
        <div class="label">档期待审核</div><div class="value">{{ todo.seasonSlot || 0 }}</div>
      </div>
      <div class="card metric" @click="tab = 'trace'">
        <div class="label">溯源批次待审</div><div class="value">{{ todo.traceBatch || 0 }}</div>
      </div>
      <div class="card metric" @click="tab = 'expert'">
        <div class="label">专家认证</div><div class="value">{{ todo.expertCert || 0 }}</div>
      </div>
      <div class="card metric">
        <div class="label">贷款待审批</div><div class="value">{{ todo.loan || 0 }}</div>
      </div>
    </div>

    <el-tabs v-model="tab" style="margin-top: 20px" @tab-change="load">
      <el-tab-pane label="农户认证" name="farmer">
        <el-table :data="farmers" size="large">
          <el-table-column prop="farmerName" label="账号" width="140" />
          <el-table-column prop="realName" label="姓名" width="120" />
          <el-table-column prop="origin" label="产地" />
          <el-table-column prop="landArea" label="面积(亩)" width="110" />
          <el-table-column prop="level" label="等级" width="90" />
          <el-table-column label="认证材料" width="170">
            <template #default="{ row }">
              <div v-if="parseMaterials(row.materials).length" class="mat-thumbs">
                <el-image v-for="(m, i) in parseMaterials(row.materials)" :key="m" :src="imgUrl(m)"
                          fit="cover" class="mat-thumb"
                          :preview-src-list="parseMaterials(row.materials).map(imgUrl)" :initial-index="i" />
              </div>
              <span v-else class="muted">未上传</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="auditFarmer(row, true)">通过</el-button>
              <el-button size="small" type="danger" plain @click="auditFarmer(row, false)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="档期审核" name="slot">
        <el-table :data="slots" size="large">
          <el-table-column prop="slotNo" label="档期号" width="220" />
          <el-table-column prop="productName" label="商品" width="120" />
          <el-table-column prop="farmerName" label="农户" width="120" />
          <el-table-column prop="quota" label="放量" width="90" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="auditSlot(row, true)">通过</el-button>
              <el-button size="small" type="danger" plain @click="auditSlot(row, false)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="溯源审核" name="trace">
        <el-table :data="batches" size="large">
          <el-table-column prop="batchNo" label="批次号" width="220" />
          <el-table-column prop="productName" label="商品" width="120" />
          <el-table-column prop="origin" label="产地" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="auditBatch(row, true)">通过</el-button>
              <el-button size="small" type="danger" plain @click="auditBatch(row, false)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="专家认证" name="expert">
        <el-table :data="experts" size="large">
          <el-table-column prop="userName" label="账号" width="130" />
          <el-table-column prop="realName" label="姓名" width="110" />
          <el-table-column prop="title" label="职称" width="140" />
          <el-table-column prop="fields" label="擅长领域" />
          <el-table-column prop="org" label="所属机构" width="180" />
          <el-table-column label="证书" width="170">
            <template #default="{ row }">
              <div v-if="parseMaterials(row.certImgs).length" class="mat-thumbs">
                <el-image v-for="(m, i) in parseMaterials(row.certImgs)" :key="m" :src="imgUrl(m)"
                          fit="cover" class="mat-thumb"
                          :preview-src-list="parseMaterials(row.certImgs).map(imgUrl)" :initial-index="i" />
              </div>
              <span v-else class="muted">未上传</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="auditExpert(row, true)">通过</el-button>
              <el-button size="small" type="danger" plain @click="auditExpert(row, false)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../../api'

const tab = ref('farmer')
const todo = ref({})
const farmers = ref([])
const slots = ref([])
const batches = ref([])
const experts = ref([])

/* 认证材料图片处理 */
const baseUrl = import.meta.env.VITE_APP_Address || 'http://localhost:9090'

function imgUrl(url) {
  if (!url) return ''
  return url.startsWith('http') ? url : baseUrl + url
}

function parseMaterials(raw) {
  if (!raw) return []
  try {
    const arr = JSON.parse(raw)
    return Array.isArray(arr) ? arr.filter(Boolean) : []
  } catch (e) {
    return []
  }
}

async function loadTodo() {
  const res = await get('/api/admin/todo')
  todo.value = res.data || {}
}

async function load() {
  loadTodo()
  if (tab.value === 'farmer') {
    const res = await get('/api/farmer/pending')
    farmers.value = res.data || []
  } else if (tab.value === 'slot') {
    const res = await get('/api/season/pending')
    slots.value = res.data || []
  } else if (tab.value === 'expert') {
    const res = await get('/api/expert/cert/pending')
    experts.value = res.data || []
  } else {
    const res = await get('/api/trace/pending')
    batches.value = res.data || []
  }
}

async function askRemark(title) {
  const { value } = await ElMessageBox.prompt('请填写审核意见', title, { inputPlaceholder: '通过可留空，驳回必填' })
  return value
}

async function auditFarmer(row, pass) {
  const remark = await askRemark(pass ? '通过认证' : '驳回认证')
  await post('/api/farmer/audit', { farmerName: row.farmerName, pass, remark })
  ElMessage.success('已处理')
  load()
}

async function auditSlot(row, pass) {
  const remark = await askRemark(pass ? '通过档期' : '驳回档期')
  await post('/api/season/audit', { slotId: row.slotId, pass, remark })
  ElMessage.success('已处理')
  load()
}

async function auditBatch(row, pass) {
  const remark = await askRemark(pass ? '通过批次' : '驳回批次')
  await post('/api/trace/audit', { batchId: row.batchId, pass, remark })
  ElMessage.success('已处理')
  load()
}

async function auditExpert(row, pass) {
  const remark = await askRemark(pass ? '通过专家认证' : '驳回专家认证')
  await post('/api/expert/cert/audit', { userName: row.userName, pass, remark })
  ElMessage.success('已处理')
  load()
}

onMounted(load)
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 18px;
}

.metric {
  cursor: pointer;
}

.metric .label {
  color: var(--muted);
  font-size: 13px;
}

.metric .value {
  font-size: 30px;
  font-weight: 800;
  color: var(--brand);
  margin-top: 8px;
}

/* 认证材料缩略图 */
.mat-thumbs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.mat-thumb {
  width: 44px;
  height: 44px;
  border: 1px solid var(--line);
  cursor: pointer;
}
</style>
