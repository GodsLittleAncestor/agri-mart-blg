<template>
  <div class="reg-page">
    <!-- 左：农户图贴左边缘 + 标语卡 + 品牌字标（与登录页同款） -->
    <section class="left-pane">
      <img class="left-img" :src="farmerImg" alt="田间劳作的农户" />
      <div class="slogan-card">
        <h2><span>您每一次下单</span><span class="c2">都是田垄上的一份收成</span></h2>
      </div>
      <div class="left-brand">
        <img :src="logoImg" alt="融销通" />
        <span>融销通</span>
      </div>
      <button class="back-btn" type="button" @click="$router.push('/login')">
        <arrow-left :size="15" /> 返回登录
      </button>
    </section>

    <!-- 右：欢迎语 + 注册表单（与登录页同款左对齐直角表单） -->
    <section class="right-pane">
      <div class="reg-panel">
        <div class="welcome-block">
          <h3 class="welcome">创建账号</h3>
          <p class="welcome-sub">基于数字经济的农产品融销一体平台</p>
        </div>

        <el-form :model="form" class="reg-form" @submit.prevent>
          <label class="field-label">账号</label>
          <el-input v-model="form.userName" placeholder="字母数字下划线，3-20 位" size="large" />
          <label class="field-label">昵称</label>
          <el-input v-model="form.nickName" placeholder="展示用昵称" size="large" />
          <label class="field-label">手机号</label>
          <el-input v-model="form.phone" placeholder="选填" size="large" />
          <label class="field-label">密码</label>
          <el-input v-model="form.password" type="password" placeholder="6-20 位" size="large"
                    show-password @keyup.enter="submit" />

          <el-button type="danger" size="large" class="submit-btn" :loading="loading" @click="submit">
            注 册
          </el-button>

          <div class="reg-line">
            已有账号？<a class="link" @click="$router.push('/login')">去登录</a>
            <span class="sep">·</span>
            <a class="link" @click="$router.push('/home')">先不注册，游客逛逛</a>
          </div>

          <div class="reg-tip">注册即为买家。想卖货？注册后在「我的」里提交农户认证。</div>
        </el-form>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from 'lucide-vue-next'
import { post } from '../api'
import farmerImg from '../assets/login/farmer-left.jpg'
import logoImg from '../assets/img/logo.png'

const router = useRouter()
const loading = ref(false)
const form = reactive({ userName: '', nickName: '', phone: '', password: '', role: 'user' })

async function submit() {
  if (!form.userName || !form.nickName || !form.password) {
    ElMessage.warning('账号、昵称、密码必填')
    return
  }
  loading.value = true
  try {
    await post('/api/auth/register', form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.reg-page {
  display: flex;
  height: 100vh;
  min-width: 1080px;
  overflow: hidden;
  background: #fffaf0;
}

/* ---------- 左半：农户图 + 竖排标语（与登录页一致） ---------- */
.left-pane {
  width: 50%;
  position: relative;
  overflow: hidden;
}

/* 图片右缘渐变过渡到右侧底色，消除割裂感 */
.left-pane::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 180px;
  background: linear-gradient(90deg, rgba(255, 250, 240, 0), #fffaf0);
  pointer-events: none;
}

.left-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: left center;
}

.slogan-card {
  position: absolute;
  top: 50%;
  right: 230px;
  transform: translateY(-50%);
  writing-mode: vertical-rl;
  color: #fff;
  text-shadow: 0 3px 14px rgba(0, 0, 0, 0.5);
}

.slogan-card h2 {
  font-family: 'STXingkai', 'STKaiti', 'KaiTi', '楷体', 'SimKai', cursive;
  font-size: min(68px, 7.8vh);
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: 0;
  text-align: start;
  margin: 0;
  white-space: nowrap;
}

.slogan-card h2 span {
  display: block;
}

.slogan-card h2 span.c2 {
  margin-top: 1.5em;
}

.left-brand {
  position: absolute;
  left: 20px;
  top: 64px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #8e0d13;
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 3px;
  text-shadow: 0 1px 6px rgba(255, 255, 255, 0.6);
  z-index: 3;
}

.left-brand img {
  height: 30px;
  width: auto;
}

.back-btn {
  position: absolute;
  left: 20px;
  top: 20px;
  display: flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: none;
  color: #222;
  font-size: 13px;
  padding: 0;
  text-decoration: underline;
  text-underline-offset: 3px;
  cursor: pointer;
  text-shadow: 0 1px 4px rgba(255, 255, 255, 0.7);
  transition: color 0.2s;
}

.back-btn:hover {
  color: #c8161d;
}

/* ---------- 右半：注册面板（与登录页一致） ---------- */
.right-pane {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.reg-panel {
  position: relative;
  width: 400px;
  margin-left: -71px;
}

/* 欢迎语：定高悬挂在面板顶部，与登录页同款 */
.welcome-block {
  position: absolute;
  bottom: 100%;
  left: 0;
  margin-bottom: 90px;
  transform: scale(2);
  transform-origin: left bottom;
  white-space: nowrap;
  letter-spacing: 0.3em;
}

.welcome {
  font-size: 28.8px;
  font-weight: 800;
  color: #2b2b2b;
  margin: 0 0 10px;
}

.welcome-sub {
  font-size: 12px;
  color: #9b8b76;
  letter-spacing: 0.3em;
  margin: 0;
}

/* 表单：左对齐，标签在上，直角输入框 */
.field-label {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #4a4a4a;
  margin: 0 0 8px;
}

.field-label + .el-input,
.field-label ~ .el-input {
  margin-bottom: 18px;
}

.reg-form :deep(.el-input__wrapper) {
  border-radius: 0;
  box-shadow: 0 0 0 1px #ddd2c2 inset;
  background: #fff;
}

.reg-form :deep(.el-input__inner) {
  font-size: 16px;
  height: 42px;
}

.reg-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c8a06a inset;
}

.reg-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1.5px #c8161d inset;
}

.submit-btn {
  width: 100%;
  border-radius: 0;
  background: #c8161d;
  border-color: #c8161d;
  font-size: 16px;
  letter-spacing: 4px;
  text-indent: 4px;
  margin-top: 4px;
}

.submit-btn:hover {
  background: #a01016;
  border-color: #a01016;
}

.reg-line {
  margin-top: 16px;
  font-size: 13.5px;
  color: #9b8b76;
}

.reg-line .sep {
  margin: 0 8px;
  color: #d5c8b4;
}

.link {
  color: #c8161d;
  font-size: 13.5px;
  cursor: pointer;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.reg-tip {
  margin-top: 14px;
  font-size: 12.5px;
  color: #b0a08a;
  line-height: 1.6;
}
</style>
