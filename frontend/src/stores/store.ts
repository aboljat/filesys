import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { FolderContents, SearchResult } from '@/types'
import * as api from '@/api/api'

export const useStore = defineStore('filesys', () => {

  const currentFolderId = ref<number>(1)
  const currentFolderContents = ref<FolderContents | null>(null)
  const breadcrumbs = ref<{ id: number; name: string }[]>([])
  const searchResults = ref<SearchResult[]>([])
  const autocomplete = ref<SearchResult[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function loadContents(folderId: number) {
    loading.value = true
    error.value = null
    try {
      currentFolderContents.value = await api.getFolderContents(folderId)
      currentFolderId.value = folderId
    } catch (e: unknown) {
      error.value = e instanceof Error ? e.message : 'Something went wrong'
    } finally {
      loading.value = false
    }
  }

  async function openFolder(id: number) {
    breadcrumbs.value.push({
      id: currentFolderId.value,
      name: currentFolderContents.value?.folderName ?? 'root'
    })
    await loadContents(id)
  }

  async function goBack() {
    const previous = breadcrumbs.value.pop()
    if (previous) {
      await loadContents(previous.id)
    }
  }

  async function navigateToBreadcrumb(index: number) {
    const crumb = breadcrumbs.value[index]
    if (!crumb) return
    breadcrumbs.value = breadcrumbs.value.slice(0, index)
    await loadContents(crumb.id)
  }

  async function createFolder(name: string) {
    await api.createFolder({ name, parentId: currentFolderId.value })
    await loadContents(currentFolderId.value)
  }

  async function deleteFolder(folderId: number) {
    await api.deleteFolder(folderId)
    await loadContents(currentFolderId.value)
  }

  async function createFile(name: string) {
    await api.createFile({ name, folderId: currentFolderId.value })
    await loadContents(currentFolderId.value)
  }

  async function deleteFile(fileId: number) {
    await api.deleteFile(fileId)
    await loadContents(currentFolderId.value)
  }

  async function search(name: string) {
    searchResults.value = await api.searchFiles(name)
  }

  async function fetchAutocomplete(prefix: string) {
    autocomplete.value = await api.prefixSearchFiles(prefix)
  }

  function clearSearch() {
    searchResults.value = []
    autocomplete.value = []
  }

  return {
    currentFolderId,
    currentFolderContents,
    breadcrumbs,
    searchResults,
    loading,
    error,
    loadContents,
    openFolder,
    goBack,
    navigateToBreadcrumb,
    createFolder,
    deleteFolder,
    createFile,
    deleteFile,
    search,
    autocomplete,
    fetchAutocomplete,
    clearSearch
  }
})
