<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useStore } from '@/stores/store'
import FolderItem from '@/components/FolderItem.vue'
import FileItem from '@/components/FileItem.vue'
import SearchBar from '@/components/SearchBar.vue'
import CreateModal from '@/components/CreateModal.vue'

const store = useStore()
const showModal = ref<'folder' | 'file' | null>(null)

onMounted(async () => {
await store.loadContents(1)
})
</script>

<template>
  <div class="app">

    <div class="toolbar">
      <SearchBar />
      <button @click="showModal = 'folder'">New Folder</button>
      <button @click="showModal = 'file'">New File</button>
    </div>

    <div class="breadcrumbs">
      <span
        v-for="(crumb, index) in store.breadcrumbs"
        :key="crumb.id"
        @click="store.navigateToBreadcrumb(index)"
        class="crumb"
      >
        {{ crumb.name }} >
      </span>
      <span class="crumb current">
        {{ store.currentFolderContents?.folderName ?? 'root' }}
      </span>
    </div>

    <div v-if="store.loading">Loading...</div>
    <div v-else-if="store.error" class="error">{{ store.error }}</div>

    <div v-else-if="store.searchResults.length > 0">
      <h3>Search Results</h3>
      <ul>
        <li v-for="result in store.searchResults" :key="result.id">
          📄 {{ result.name }}
          <span class="folder-hint">in {{ result.folderName }}</span>
        </li>
      </ul>
    </div>

    <div v-else class="contents">
      <div v-if="store.currentFolderContents?.folders.length === 0 && store.currentFolderContents?.files.length === 0">
        This folder is empty
      </div>

      <FolderItem
        v-for="folder in store.currentFolderContents?.folders"
        :key="folder.id"
        :folder="folder"
      />

      <FileItem
        v-for="file in store.currentFolderContents?.files"
        :key="file.id"
        :file="file"
      />
    </div>

    <CreateModal
      v-if="showModal"
      :type="showModal"
      @close="showModal = null"
    />

  </div>
</template>
