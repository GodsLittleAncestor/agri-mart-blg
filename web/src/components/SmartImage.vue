<template>
  <div class="smart-img">
    <img v-if="ok && src" :src="src" alt="" @error="ok = false" />
    <span v-else class="ph">{{ text }}</span>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  src: { type: String, default: '' },
  placeholder: { type: String, default: '农' }
})

const ok = ref(!!props.src)
const text = computed(() => (props.placeholder || '农').slice(0, 2))

watch(
  () => props.src,
  (v) => {
    ok.value = !!v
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
