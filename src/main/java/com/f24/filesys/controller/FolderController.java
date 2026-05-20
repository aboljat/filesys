package com.f24.filesys.controller;

import com.f24.filesys.dto.request.CreateFolderRequest;
import com.f24.filesys.dto.response.FolderContentsResponse;
import com.f24.filesys.dto.response.FolderResponse;
import com.f24.filesys.service.FolderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Folders")
@RestController
@RequiredArgsConstructor
@RequestMapping("/folders")
public class FolderController {

  private final FolderService folderService;

  @Operation(summary = "Get root folder")
  @GetMapping("/root")
  public FolderResponse getRootFolder() {
    return folderService.getRootFolder();
  }

  @Operation(summary = "Get folder contents")
  @GetMapping("/{folderId}/contents")
  public FolderContentsResponse getContents(@PathVariable Long folderId) {
    return folderService.getContents(folderId);
  }

  @Operation(summary = "Create folder")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public FolderResponse createFolder(@Valid @RequestBody CreateFolderRequest request) {
    return folderService.createFolder(request);
  }

  @Operation(summary = "Delete folder")
  @DeleteMapping("/{folderId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteFolder(@PathVariable Long folderId) {
    folderService.deleteFolder(folderId);
  }
}
