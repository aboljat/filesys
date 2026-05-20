package com.f24.filesys.repository;


import com.f24.filesys.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

  List<FileEntity> findByFolderIdOrderByNameAsc(Long folderId);

  boolean existsByFolderIdAndNameIgnoreCase(Long folderId, String name);

  List<FileEntity> findByNameIgnoreCaseOrderByNameAsc(String name);

  List<FileEntity> findByFolderIdAndNameIgnoreCaseOrderByNameAsc(Long folderId, String name);

  List<FileEntity> findTop10ByNameStartingWithIgnoreCaseOrderByNameAsc(String prefix);

  List<FileEntity> findTop10ByFolderIdAndNameStartingWithIgnoreCaseOrderByNameAsc(Long folderId, String prefix);
}
