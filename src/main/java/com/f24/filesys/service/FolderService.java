package com.f24.filesys.service;

import com.f24.filesys.dto.request.CreateFolderRequest;
import com.f24.filesys.dto.response.FolderContentsResponse;
import com.f24.filesys.dto.response.FolderNodeResponse;
import com.f24.filesys.dto.response.FolderResponse;
import com.f24.filesys.entity.FolderEntity;
import com.f24.filesys.exception.DuplicateResourceException;
import com.f24.filesys.exception.InvalidOperationException;
import com.f24.filesys.exception.ResourceNotFoundException;
import com.f24.filesys.mapper.FileMapper;
import com.f24.filesys.mapper.FolderMapper;
import com.f24.filesys.repository.FileRepository;
import com.f24.filesys.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FolderService {

  private static final Long ROOT_FOLDER_ID = 1L;

  private final FolderRepository folderRepository;
  private final FileRepository fileRepository;
  private final FolderMapper folderMapper;
  private final FileMapper fileMapper;

  @Transactional(readOnly = true)
  public FolderResponse getRootFolder() {
    return folderRepository.findById(ROOT_FOLDER_ID)
        .map(folderMapper::toResponse)
        .orElseThrow(() -> new ResourceNotFoundException("Root folder not found!"));
  }

  @Transactional(readOnly = true)
  public FolderContentsResponse getContents(Long folderId) {
    FolderEntity folder = folderRepository.findById(folderId)
        .orElseThrow(() -> new ResourceNotFoundException("Folder not found!"));

    var folders = folderRepository.findByParentIdOrderByNameAsc(folderId)
        .stream()
        .map(this::toFolderNodeResponse)
        .toList();

    var files = fileRepository.findByFolderIdOrderByNameAsc(folderId)
        .stream()
        .map(fileMapper::toResponse)
        .toList();

    return new FolderContentsResponse(folder.getId(), folder.getName(), folders, files);
  }

  public FolderResponse createFolder(CreateFolderRequest request) {
    String name = request.name().trim();

    FolderEntity parent = folderRepository.findById(request.parentId())
        .orElseThrow(() -> new ResourceNotFoundException("Parent folder not found!"));

    if (folderRepository.existsByParentIdAndNameIgnoreCase(request.parentId(), name)) {
      throw new DuplicateResourceException("Folder already exists!");
    }

    FolderEntity folder = new FolderEntity();
    folder.setName(name);
    folder.setParent(parent);

    return folderMapper.toResponse(folderRepository.save(folder));
  }

  public void deleteFolder(Long folderId) {
    if (ROOT_FOLDER_ID.equals(folderId)) {
      throw new InvalidOperationException("Unable to delete root folder!");
    }

    if (!folderRepository.existsById(folderId)) {
      throw new ResourceNotFoundException("Folder not found!");
    }

    folderRepository.deleteById(folderId);
  }

  private FolderNodeResponse toFolderNodeResponse(FolderEntity folder) {
    return new FolderNodeResponse(
        folder.getId(),
        folder.getName(),
        folderRepository.existsByParentId(folder.getId()));
  }
}
