package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.banner.BannerCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.banner.BannerUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.BannerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BannerMapper {

    @Mapping(target = "imgUrl", ignore = true)
    BannerEntity toBannerEntityCreation(BannerCreationRequest request);

    @Mapping(target = "imgUrl", ignore = true)
    BannerEntity toBannerEntityUpdated(BannerUpdatedRequest request);

    BannerCreationResponse toBannerCreationResponse(BannerEntity banner);

    BannerResponse toBannerResponse(BannerEntity banner);

    BannerUpdatedResponse toBannerUpdatedResponse(BannerEntity banner);
}
