<template>
  <el-upload
    action="/api/upload"
    :headers="headers"
    list-type="picture-card"
    :on-success="onSuccess"
    :show-file-list="false"
  >
    <img v-if="modelValue" :src="modelValue" class="preview" />
    <el-icon v-else><Plus /></el-icon>
  </el-upload>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ modelValue: { type: String, default: '' } })
const emit = defineEmits(['update:modelValue'])

const headers = computed(() => ({ Authorization: `Bearer ${localStorage.getItem('token')}` }))
const onSuccess = (res) => {
  if (res && res.code === 0) {
    emit('update:modelValue', res.data.url)
  }
}
</script>

<style scoped>
.preview { width: 100px; height: 100px; object-fit: cover; border-radius: 4px; }
</style>
