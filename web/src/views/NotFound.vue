<template>
  <div class="page" style="padding: 80px 0; text-align: center">
    <h3>页面不存在</h3>
    <p class="muted">你访问的地址没有对应页面</p>
    <el-button type="success" @click="$router.push('/home')">回到首页</el-button>
  </div>
</template>
