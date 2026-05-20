package com.f24.filesys.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.f24.filesys.dto.request.CreateFileRequest;
import com.f24.filesys.dto.response.FileResponse;
import com.f24.filesys.entity.FileEntity;
import com.f24.filesys.entity.FolderEntity;
import com.f24.filesys.exception.DuplicateResourceException;
import com.f24.filesys.exception.ResourceNotFoundException;
import com.f24.filesys.mapper.FileMapper;
import com.f24.filesys.repository.FileRepository;
import com.f24.filesys.repository.FolderRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

  @Mock
  private FileRepository fileRepository;

  @Mock
  private FolderRepository folderRepository;

  @Mock
  private FileMapper fileMapper;

  @InjectMocks
  private FileService fileService;

  private FolderEntity folder;

  @BeforeEach
  void setUp() {
    folder = new FolderEntity();
    folder.setId(1L);
    folder.setName("Documents");
  }

  @Test
  void shouldCreateFile() {
    CreateFileRequest request = new CreateFileRequest("test.txt", 1L);
    when(fileMapper.toResponse(any(FileEntity.class)))
        .thenReturn(new FileResponse(10L, "test.txt", 1L, null, null));

    FileEntity savedFile = new FileEntity();
    savedFile.setId(10L);
    savedFile.setName("test.txt");
    savedFile.setFolder(folder);

    when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));
    when(fileRepository.existsByFolderIdAndNameIgnoreCase(1L, "test.txt"))
        .thenReturn(false);
    when(fileRepository.save(any(FileEntity.class))).thenReturn(savedFile);

    FileResponse response = fileService.createFile(request);

    assertThat(response.id()).isEqualTo(10L);
    assertThat(response.name()).isEqualTo("test.txt");
    assertThat(response.folderId()).isEqualTo(1L);
  }

  @Test
  void shouldThrowExceptionWhenFolderDoesNotExist() {
    CreateFileRequest request = new CreateFileRequest("test.txt", 999L);

    when(folderRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> fileService.createFile(request))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Folder not found!");
  }

  @Test
  void shouldThrowExceptionWhenFileAlreadyExists() {
    CreateFileRequest request = new CreateFileRequest("test.txt", 1L);

    when(folderRepository.findById(1L)).thenReturn(Optional.of(folder));
    when(fileRepository.existsByFolderIdAndNameIgnoreCase(1L, "test.txt"))
        .thenReturn(true);

    assertThatThrownBy(() -> fileService.createFile(request))
        .isInstanceOf(DuplicateResourceException.class)
        .hasMessage("File already exists in this folder!");
  }
}