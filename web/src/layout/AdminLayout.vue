<template>
  <el-container class="admin">
    <el-aside width="220px" class="aside">
      <div class="brand">融销通 · 管理后台</div>
      <el-menu :default-active="$route.path" router>
        <el-menu-item index="/admin/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/admin/todo">待办中心</el-menu-item>
        <el-menu-item-group title="用户与认证">
          <el-menu-item index="/admin/users">用户管理</el-menu-item>
        </el-menu-item-group>
        <el-menu-item-group title="商品与内容">
          <el-menu-item index="/admin/products">商品管理</el-menu-item>
          <el-menu-item index="/admin/feeds">内容审核</el-menu-item>
        </el-menu-item-group>
        <el-menu-item-group title="交易与金融">
          <el-menu-item index="/admin/orders">订单管理</el-menu-item>
          <el-menu-item index="/admin/slots">档期管理</el-menu-item>
          <el-menu-item index="/admin/loans">金融统计</el-menu-item>
        </el-menu-item-group>
        <el-menu-item-group title="溯源与问答">
          <el-menu-item index="/admin/traces">溯源管理</el-menu-item>
          <el-menu-item index="/admin/questions">问答管理</el-menu-item>
        </el-menu-item-group>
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

/* 加深菜单分组标题 */
:deep(.el-menu-item-group__title) {
  color: #2b2b2b;
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 1px;
  padding-top: 14px;
  padding-bottom: 4px;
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
