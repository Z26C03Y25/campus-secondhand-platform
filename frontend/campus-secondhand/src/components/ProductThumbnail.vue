<template>
  <img v-if="src && src !== failedSource" class="thumbnail-image" :src="src" :alt="alt"
    :loading="loading" @error="failedSource = src" />
  <span v-else class="thumbnail-empty">暂无图片</span>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  src: String,
  alt: String,
  loading: String,
})
const failedSource = ref('')

watch(() => props.src, () => { failedSource.value = '' })
</script>

<style scoped>
.thumbnail-image {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnail-empty {
  display: grid;
  width: 100%;
  height: 100%;
  place-items: center;
  color: #c5c5ce;
  font-size: 12px;
}
</style>
