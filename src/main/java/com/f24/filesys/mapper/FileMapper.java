package com.f24.filesys.mapper;


import com.f24.filesys.dto.response.FileResponse;
import com.f24.filesys.dto.response.SearchResultResponse;
import com.f24.filesys.entity.FileEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface FileMapper {

  @Mapping(target = "folderId", source = "folder.id")
  FileResponse toResponse(FileEntity file);

  @Mapping(target = "folderId", source = "folder.id")
  @Mapping(target = "folderName", source = "folder.name")
  SearchResultResponse toSearchResultResponse(FileEntity file);
}
