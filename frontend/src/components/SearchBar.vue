<script setup lang="ts">
import { ref } from 'vue'
import { useStore } from '@/stores/store'

const store = useStore()
const query = ref('')
const showAutocomplete = ref(false)

async function handleInput() {
  if (query.value.trim().length === 0) {
    store.clearSearch()
    showAutocomplete.value = false
    return
  }
  showAutocomplete.value = true
  await store.fetchAutocomplete(query.value.trim())
}

async function handleSearch() {
  if (query.value.trim().length === 0) return
  showAutocomplete.value = false
  await store.search(query.value.trim())
}

async function selectSuggestion(name: string) {
  query.value = name
  showAutocomplete.value = false
  await store.search(name)
}

function clearSearch() {
  query.value = ''
  showAutocomplete.value = false
  store.clearSearch()
}
</script>

<template>
  <div class="search-bar">
    <input
      v-model="query"
      type="text"
      placeholder="Search files..."
      @input="handleInput"
      @keyup.enter="handleSearch"
    />
    <button @click="handleSearch">Search</button>
    <button v-if="query" @click="clearSearch">Clear</button>

    <ul v-if="showAutocomplete && store.autocomplete.length > 0" class="autocomplete">
      <li
        v-for="suggestion in store.autocomplete"
        :key="suggestion.id"
        @click="selectSuggestion(suggestion.name)"
      >
        📄 {{ suggestion.name }}
        <span class="folder-hint">in {{ suggestion.folderName }}</span>
      </li>
    </ul>
  </div>
</template>
