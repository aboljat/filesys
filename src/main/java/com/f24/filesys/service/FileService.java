package com.f24.filesys.service;

import com.f24.filesys.dto.request.CreateFileRequest;
import com.f24.filesys.dto.response.FileResponse;
import com.f24.filesys.dto.response.SearchResultResponse;
import com.f24.filesys.entity.FileEntity;
import com.f24.filesys.entity.FolderEntity;
import com.f24.filesys.exception.DuplicateResourceException;
import com.f24.filesys.exception.ResourceNotFoundException;
import com.f24.filesys.mapper.FileMapper;
import com.f24.filesys.repository.FileRepository;
import com.f24.filesys.repository.FolderRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FileService {

  private final FileRepository fileRepository;
  private final FolderRepository folderRepository;
  private final FileMapper fileMapper;

  public FileResponse createFile(CreateFileRequest request) {
    String name = request.name().trim();

    FolderEntity folder = folderRepository.findById(request.folderId())
        .orElseThrow(() -> new ResourceNotFoundException("Folder not found!"));

    if (fileRepository.existsByFolderIdAndNameIgnoreCase(request.folderId(), name)) {
      throw new DuplicateResourceException("File already exists in this folder!");
    }

    FileEntity file = new FileEntity();
    file.setName(name);
    file.setFolder(folder);

    return fileMapper.toResponse(fileRepository.save(file));
  }

  public void deleteFile(Long fileId) {
    if (!fileRepository.existsById(fileId)) {
      throw new ResourceNotFoundException("File not found!");
    }

    fileRepository.deleteById(fileId);
  }

  @Transactional(readOnly = true)
  public List<SearchResultResponse> searchByName(String name, Long folderId) {
    String normalizedName = name.trim();

    var files = folderId == null
        ? fileRepository.findByNameIgnoreCaseOrderByNameAsc(normalizedName)
        : fileRepository.findByFolderIdAndNameIgnoreCaseOrderByNameAsc(folderId, normalizedName);

    return files.stream()
        .map(fileMapper::toSearchResultResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<SearchResultResponse> searchByPrefix(String prefix, Long folderId) {
    String normalizedPrefix = prefix.trim();

    if (normalizedPrefix.isEmpty()) {
      return List.of();
    }

    var files = folderId == null
        ? fileRepository.findTop10ByNameStartingWithIgnoreCaseOrderByNameAsc(normalizedPrefix)
        : fileRepository.findTop10ByFolderIdAndNameStartingWithIgnoreCaseOrderByNameAsc(folderId, normalizedPrefix);

    return files.stream()
        .map(fileMapper::toSearchResultResponse)
        .toList();
  }
}
