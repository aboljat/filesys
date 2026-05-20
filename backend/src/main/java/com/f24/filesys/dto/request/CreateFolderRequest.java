package com.f24.filesys.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateFolderRequest(

    @NotBlank @Size(max = 255) String name,

    @NotNull Long parentId) {

}
