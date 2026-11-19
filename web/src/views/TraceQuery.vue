<template>
  <div class="page trace-query">
    <div class="hero card">
      <div class="hero-icon"><ShieldCheck :size="34" /></div>
      <h2 class="section-title" style="justify-content: center">产地溯源认证查询</h2>
      <p class="muted">
        输入商品包装上的溯源批次号，查看从种植、采收、检测到物流的全链路档案，
        以及产地气候、农户认证等权威信息。
      </p>
      <div class="query-box">
        <el-input v-model="batchNo" size="large" placeholder="请输入溯源批次号，如 TRACE-20241118001"
                  clearable @keyup.enter="go" />
        <el-button type="success" size="large" @click="go">
          <Search :size="16" style="margin-right: 6px" />立即查询
        </el-button>
      </div>
      <div class="tips">
        <div class="tip-item"><Award :size="15" />平台审核通过后批次方可公开查询</div>
        <div class="tip-item"><Leaf :size="15" />产地气候与农事节点全程留痕</div>
        <div class="tip-item"><MapPin :size="15" />批次号可在商品详情「产地溯源」中找到</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Award, Leaf, MapPin, Search, ShieldCheck } from 'lucide-vue-next'

const router = useRouter()
const batchNo = ref('')

function go() {
  const no = (batchNo.value || '').trim()
  if (!no) {
    ElMessage.warning('请输入溯源批次号')
    return
  }
  router.push('/trace/' + encodeURIComponent(no))
}
</script>

<style scoped>
.trace-query {
  padding-top: 20px;
}

.hero {
  max-width: 720px;
  margin: 40px auto;
  text-align: center;
  padding: 48px 40px;
}

.hero-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 18px;
  border-radius: 20px;
  background: linear-gradient(135deg, var(--brand), var(--brand-accent));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(200, 22, 29, 0.25);
}

.hero .muted {
  line-height: 1.9;
  margin: 0 auto 26px;
  max-width: 480px;
}

.query-box {
  display: flex;
  gap: 12px;
  max-width: 560px;
  margin: 0 auto;
}

.tips {
  display: flex;
  justify-content: center;
  gap: 28px;
  margin-top: 30px;
  flex-wrap: wrap;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
  background: var(--brand-light);
  border-radius: 999px;
  padding: 6px 14px;
}
</style>
