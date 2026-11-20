<template>
  <div>
    <h2 class="section-title">用户管理</h2>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索账号或昵称" style="width: 240px" clearable @keyup.enter="load" />
      <el-select v-model="role" placeholder="全部角色" clearable style="width: 160px" @change="load">
        <el-option label="买家" value="user" />
        <el-option label="农户" value="farmer" />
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
      <el-table-column label="角色" width="100">
        <template #default="{ row }">{{ roleNames[row.role] || row.role }}</template>
      </el-table-column>
      <el-table-column prop="farmerLevel" label="资质" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'danger' : 'success'">{{ row.status === 1 ? '已封禁' : '正常' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="170" />
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.userName !== 'admin'" size="small" :type="row.status === 1 ? 'success' : 'danger'" plain @click="ban(row, row.status === 1 ? 0 : 1)">
            {{ row.status === 1 ? '解封' : '封禁' }}
          </el-button>
          <el-button v-if="row.userName !== 'admin'" size="small" type="warning" plain @click="resetPwd(row)">重置密码</el-button>
          <el-button v-if="row.userName !== 'admin'" size="small" type="primary" plain @click="changeRole(row)">调整角色</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="Number(total)" :page-size="pageSize"
                     v-model:current-page="pageNum" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { get, put } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const roleNames = { user: '买家', farmer: '农户', expert: '专家', admin: '管理员' }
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

async function ban(row, banFlag) {
  if (banFlag === 1) {
    await ElMessageBox.confirm(`确定封禁「${row.userName}」？封禁后该账号无法登录`, '封禁确认', { type: 'warning' })
  }
  await put(`/api/admin/manage/user/${row.userName}/ban?ban=${banFlag}`)
  ElMessage.success(banFlag === 1 ? '已封禁' : '已解封')
  load()
}

async function resetPwd(row) {
  await ElMessageBox.confirm(`确定将「${row.userName}」的密码重置为 123456？`, '重置密码', { type: 'warning' })
  await put(`/api/admin/manage/user/${row.userName}/resetpwd`)
  ElMessage.success('密码已重置为 123456')
}

async function changeRole(row) {
  const { value } = await ElMessageBox.prompt(
    `调整「${row.userName}」的角色，可输入：user（买家）/ farmer（农户）/ expert（专家）`,
    '调整角色',
    { inputValue: row.role, inputPattern: /^(user|farmer|expert)$/, inputErrorMessage: '仅支持 user / farmer / expert' }
  )
  await put(`/api/admin/manage/user/${row.userName}/role?role=${value}`)
  ElMessage.success('角色已更新为：' + roleNames[value])
  load()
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
