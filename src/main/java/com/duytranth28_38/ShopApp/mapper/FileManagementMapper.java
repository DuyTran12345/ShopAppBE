package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.FileInfoDTO;
import com.duytranth28_38.ShopApp.dto.response.file.FileResponse;
import com.duytranth28_38.ShopApp.entity.FileManagementEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FileManagementMapper {

    @Mapping(target = "id", source = "name")
    FileManagementEntity toFileManagementEntity(FileInfoDTO fileInfoDTO);

    FileResponse toFileResponse(FileManagementEntity fileManagement);

}
