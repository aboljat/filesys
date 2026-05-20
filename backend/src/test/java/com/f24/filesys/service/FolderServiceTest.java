package com.f24.filesys.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.f24.filesys.dto.request.CreateFolderRequest;
import com.f24.filesys.dto.response.FolderResponse;
import com.f24.filesys.entity.FolderEntity;
import com.f24.filesys.exception.DuplicateResourceException;
import com.f24.filesys.exception.ResourceNotFoundException;
import com.f24.filesys.mapper.FolderMapper;
import com.f24.filesys.repository.FolderRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FolderServiceTest {

  @Mock
  private FolderRepository folderRepository;

  @Mock
  private FolderMapper folderMapper;

  @InjectMocks
  private FolderService folderService;

  private FolderEntity rootFolder;

  @BeforeEach
  void setUp() {
    rootFolder = new FolderEntity();
    rootFolder.setId(1L);
    rootFolder.setName("root");
  }

  @Test
  void shouldCreateFolder() {
    CreateFolderRequest request = new CreateFolderRequest("documents", 1L);

    FolderEntity savedFolder = new FolderEntity();
    savedFolder.setId(2L);
    savedFolder.setName("documents");
    savedFolder.setParent(rootFolder);

    FolderResponse folderResponse =
        new FolderResponse(2L, "documents", 1L, null, null);

    when(folderRepository.findById(1L)).thenReturn(Optional.of(rootFolder));
    when(folderRepository.existsByParentIdAndNameIgnoreCase(1L, "documents"))
        .thenReturn(false);
    when(folderRepository.save(any(FolderEntity.class))).thenReturn(savedFolder);
    when(folderMapper.toResponse(savedFolder)).thenReturn(folderResponse);

    FolderResponse response = folderService.createFolder(request);

    assertThat(response.id()).isEqualTo(2L);
    assertThat(response.name()).isEqualTo("documents");
    assertThat(response.parentId()).isEqualTo(1L);
  }

  @Test
  void shouldThrowExceptionWhenParentFolderDoesNotExist() {
    CreateFolderRequest request = new CreateFolderRequest("documents", 999L);

    when(folderRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> folderService.createFolder(request))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Parent folder not found!");
  }

  @Test
  void shouldThrowExceptionWhenFolderAlreadyExists() {
    CreateFolderRequest request = new CreateFolderRequest("documents", 1L);

    when(folderRepository.findById(1L)).thenReturn(Optional.of(rootFolder));
    when(folderRepository.existsByParentIdAndNameIgnoreCase(1L, "documents"))
        .thenReturn(true);

    assertThatThrownBy(() -> folderService.createFolder(request))
        .isInstanceOf(DuplicateResourceException.class)
        .hasMessage("Folder already exists!");
  }
}