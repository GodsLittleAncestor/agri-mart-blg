<template>
  <div class="smart-img">
    <img v-if="ok && realSrc" :src="realSrc" alt="" @error="ok = false" />
    <span v-else class="ph">{{ text }}</span>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  src: { type: String, default: '' },
  placeholder: { type: String, default: '农' }
})

/* 商品图支持逗号分隔多图，列表场景取第一张作为主图 */
const realSrc = computed(() => {
  const s = (props.src || '').trim()
  if (!s) return ''
  return s.split(',')[0].trim()
})
const ok = ref(!!realSrc.value)
const text = computed(() => (props.placeholder || '农').slice(0, 2))

watch(
  () => props.src,
  () => {
    ok.value = !!realSrc.value
  }
)
</script>

<style scoped>
.smart-img {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--brand-light);
  color: var(--brand);
  font-weight: 800;
  overflow: hidden;
}

.smart-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ph {
  font-size: 26px;
  letter-spacing: 2px;
}
</style>
