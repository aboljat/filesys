package com.f24.filesys.dto.response;

import java.time.Instant;

public record FolderResponse(Long id, String name, Long parentId, Instant createdAt, Instant updatedAt) { }
