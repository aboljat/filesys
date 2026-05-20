package com.f24.filesys.controller;

import com.f24.filesys.dto.request.CreateFileRequest;
import com.f24.filesys.dto.response.FileResponse;
import com.f24.filesys.dto.response.SearchResultResponse;
import com.f24.filesys.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Files")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {

  private final FileService fileService;

  @Operation(summary = "Create file")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public FileResponse createFile(@Valid @RequestBody CreateFileRequest request) {
    return fileService.createFile(request);
  }

  @Operation(summary = "Delete file")
  @DeleteMapping("/{fileId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteFile(@PathVariable Long fileId) {
    fileService.deleteFile(fileId);
  }

  @Operation(summary = "Search files by exact name")
  @GetMapping("/search")
  public List<SearchResultResponse> searchByExactName(
      @RequestParam @NotBlank String name,
      @RequestParam(required = false) Long folderId
  ) {
    return fileService.searchByName(name, folderId);
  }

  @Operation(summary = "Get top 10 files by prefix")
  @GetMapping("/prefix-search")
  public List<SearchResultResponse> suggestByPrefix(
      @RequestParam @NotBlank String prefix,
      @RequestParam(required = false) Long folderId
  ) {
    return fileService.searchByPrefix(prefix, folderId);
  }
}
