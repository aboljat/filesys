package com.f24.filesys.dto.response;

import java.time.Instant;

public record FileResponse(Long id, String name, Long folderId, Instant createdAt, Instant updatedAt) { }
