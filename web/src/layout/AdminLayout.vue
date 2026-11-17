<template>
  <el-container class="admin">
    <el-aside width="220px" class="aside">
      <div class="brand">融销通 · 管理后台</div>
      <el-menu :default-active="$route.path" router>
        <el-menu-item index="/admin/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/admin/todo">待办中心</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/loans">贷款审批</el-menu-item>
      </el-menu>
      <div class="back">
        <el-button text @click="$router.push('/home')">返回前台</el-button>
      </div>
    </el-aside>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.admin {
  min-height: 100vh;
}

.aside {
  background: #fff;
  border-right: 1px solid var(--line);
  display: flex;
  flex-direction: column;
}

.brand {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-weight: 700;
  border-bottom: 1px solid var(--line);
}

.back {
  margin-top: auto;
  padding: 16px;
}
</style>
