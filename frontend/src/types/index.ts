export interface FolderResponse {
  id: number
  name: string
  parentId: number | null
  createdAt: string
  updatedAt: string
}

export interface FolderNode {
  id: number
  name: string
  hasChildren: boolean
}

export interface FileResponse {
  id: number
  name: string
  folderId: number
  createdAt: string
  updatedAt: string
}

export interface FolderContents {
  folderId: number
  folderName: string
  folders: FolderNode[]
  files: FileResponse[]
}

export interface SearchResult {
  id: number
  name: string
  folderId: number
  folderName: string
}

export interface CreateFolderRequest {
  name: string
  parentId: number
}

export interface CreateFileRequest {
  name: string
  folderId: number
}
