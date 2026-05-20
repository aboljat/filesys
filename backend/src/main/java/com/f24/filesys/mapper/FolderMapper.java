package com.f24.filesys.mapper;

import com.f24.filesys.dto.response.FolderResponse;
import com.f24.filesys.entity.FolderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FolderMapper {

  @Mapping(target = "parentId", source = "parent.id")
  FolderResponse toResponse(FolderEntity folder);
}
