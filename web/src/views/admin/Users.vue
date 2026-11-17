<template>
  <div>
    <h2 class="section-title">用户管理</h2>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索账号或昵称" style="width: 240px" clearable @keyup.enter="load" />
      <el-select v-model="role" placeholder="全部角色" clearable style="width: 160px" @change="load">
        <el-option label="买家" value="user" />
        <el-option label="专家" value="expert" />
        <el-option label="管理员" value="admin" />
      </el-select>
      <el-button type="success" plain @click="load">查询</el-button>
    </div>
    <el-table :data="list" size="large">
      <el-table-column prop="userName" label="账号" width="150" />
      <el-table-column prop="nickName" label="昵称" width="180" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="phone" label="手机" width="150" />
      <el-table-column prop="role" label="角色" width="110" />
      <el-table-column prop="farmerLevel" label="资质" width="90" />
      <el-table-column prop="createTime" label="注册时间" />
    </el-table>
    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                     v-model:current-page="pageNum" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { get } from '../../api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 10
const keyword = ref('')
const role = ref('')

async function load() {
  const res = await get('/api/admin/users', {
    pageNum: pageNum.value,
    pageSize,
    keyword: keyword.value,
    role: role.value
  })
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.pager {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
