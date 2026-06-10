package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.brand.BrandCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandUpdateResponse;
import com.duytranth28_38.ShopApp.entity.BrandEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BrandMapper {

    BrandCreationResponse toBrandCreationResponse(BrandEntity brand);

    BrandResponse toBrandResponse(BrandEntity brand);

    BrandUpdateResponse toBrandUpdateResponse(BrandEntity brand);
}
