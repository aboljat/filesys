<script setup lang="ts">
import { ref } from 'vue'
import { useStore } from '@/stores/store'

const props = defineProps<{
  type: 'folder' | 'file'
}>()

const emit = defineEmits<{
  close: []
}>()

const store = useStore()
const name = ref('')
const error = ref('')

async function handleSubmit() {
  if (name.value.trim().length === 0) {
    error.value = 'Name is required'
    return
  }

  try {
    if (props.type === 'folder') {
      await store.createFolder(name.value.trim())
    } else {
      await store.createFile(name.value.trim())
    }
    emit('close')
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : 'Something went wrong'
  }
}
</script>

<template>
  <div class="modal-overlay" @click.self="emit('close')">
    <div class="modal">
      <h2>Create {{ type }}</h2>

      <input
        v-model="name"
        type="text"
        :placeholder="`Enter ${type} name`"
        @keyup.enter="handleSubmit"
        autofocus
      />

      <p v-if="error" class="error">{{ error }}</p>

      <div class="modal-actions">
        <button @click="handleSubmit">Create</button>
        <button @click="emit('close')">Cancel</button>
      </div>
    </div>
  </div>
</template>
