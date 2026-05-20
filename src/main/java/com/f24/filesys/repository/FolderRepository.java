package com.f24.filesys.repository;

import com.f24.filesys.entity.FolderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FolderRepository extends JpaRepository<FolderEntity, Long> {

  List<FolderEntity> findByParentIdOrderByNameAsc(Long parentId);

  boolean existsByParentId(Long parentId);

  boolean existsByParentIdAndNameIgnoreCase(Long parentId, String name);
}
