<script setup lang="ts">
import type { FileResponse } from '@/types'
import { useStore } from '@/stores/store'

const props = defineProps<{
  file: FileResponse
}>()

const store = useStore()

async function handleDelete() {
  if (confirm(`Delete file "${props.file.name}"?`)) {
    await store.deleteFile(props.file.id)
  }
}
</script>

<template>
  <div class="file-item">
    <span>📄 {{ file.name }}</span>
    <button @click="handleDelete">Delete</button>
  </div>
</template>
