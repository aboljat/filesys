import type { FolderContents, FolderResponse, FileResponse, SearchResult, CreateFolderRequest, CreateFileRequest } from '@/types'

const BASE_URL = '/api'

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${BASE_URL}${url}`, {
    headers: {
      'Content-Type': 'application/json'
    },
    ...options
  })

  if (!response.ok) {
    const error = await response.json()
    throw new Error(error.message || `Request failed with status ${response.status}`)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json()
}

export const getFolderContents = (folderId: number): Promise<FolderContents> =>
  request(`/folders/${folderId}/contents`)

export const getRootFolder = (): Promise<FolderResponse> =>
  request('/folders/root')

export const createFolder = (data: CreateFolderRequest): Promise<FolderResponse> =>
  request('/folders', {
    method: 'POST',
    body: JSON.stringify(data)
  })

export const deleteFolder = (folderId: number): Promise<void> =>
  request(`/folders/${folderId}`, { method: 'DELETE' })

export const createFile = (data: CreateFileRequest): Promise<FileResponse> =>
  request('/files', {
    method: 'POST',
    body: JSON.stringify(data)
  })

export const deleteFile = (fileId: number): Promise<void> =>
  request(`/files/${fileId}`, { method: 'DELETE' })

export const searchFiles = (name: string, folderId?: number): Promise<SearchResult[]> => {
  const params = new URLSearchParams({ name })
  if (folderId) params.append('folderId', String(folderId))
  return request(`/files/search?${params}`)
}

export const prefixSearchFiles = (prefix: string, folderId?: number): Promise<SearchResult[]> => {
  const params = new URLSearchParams({ prefix })
  if (folderId) params.append('folderId', String(folderId))
  return request(`/files/prefix-search?${params}`)
}
