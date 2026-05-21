<script setup lang="ts">
import type { FolderNode } from '@/types'
import { useStore } from '@/stores/store'

const props = defineProps<{
  folder: FolderNode
}>()

const store = useStore()

async function handleDelete() {
  if (confirm(`Delete folder "${props.folder.name}"?`)) {
    await store.deleteFolder(props.folder.id)
  }
}
</script>

<template>
  <div class="folder-item">
    <span @click="store.openFolder(folder.id)">
      📁 {{ folder.name }}
    </span>
    <button @click="handleDelete">Delete</button>
  </div>
</template>
