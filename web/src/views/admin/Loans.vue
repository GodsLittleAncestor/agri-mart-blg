<template>
  <div>
    <h2 class="section-title">贷款审批</h2>
    <el-table :data="list" size="large">
      <el-table-column prop="financeId" label="编号" width="90" />
      <el-table-column prop="ownName" label="申请人" width="130" />
      <el-table-column prop="bankName" label="银行" width="200" />
      <el-table-column prop="money" label="金额" width="120" />
      <el-table-column label="资质等级" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.level" type="success" effect="plain">{{ row.level }} 级</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="['warning','success','success','success','danger','info'][row.status] || 'info'" effect="plain">
            {{ ['待审批','已通过','放款中','已放款','已驳回','已结清'][row.status] || '未知' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button size="small" type="success" @click="approve(row, true)">通过</el-button>
            <el-button size="small" type="danger" plain @click="approve(row, false)">驳回</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="!list.length" class="empty">暂无贷款申请</div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '../../api'

const list = ref([])

async function load() {
  const res = await get('/api/finance/list')
  list.value = res.data || []
}

async function approve(row, pass) {
  const { value } = await ElMessageBox.prompt('请填写审批意见', pass ? '通过' : '驳回', {
    inputPlaceholder: '驳回必填原因'
  })
  await post('/api/finance/approve', { financeId: row.financeId, pass, remark: value })
  ElMessage.success('已处理')
  load()
}

onMounted(load)
</script>
