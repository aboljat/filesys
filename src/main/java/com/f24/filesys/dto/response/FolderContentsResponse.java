package com.f24.filesys.dto.response;

import java.util.List;

public record FolderContentsResponse(Long folderId, String folderName, List<FolderNodeResponse> folders, List<FileResponse> files) { }