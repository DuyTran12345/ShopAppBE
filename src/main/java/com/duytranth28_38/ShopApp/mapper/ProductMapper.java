package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.product.ProductCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.product.ProductUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.product.ProductCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "images", ignore = true)
    ProductEntity toProductEntityCreation(ProductCreationRequest request);

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "brand.id", target = "brandId")
    @Mapping(target = "images", ignore = true)
    ProductCreationResponse toProductCreationResponse(ProductEntity product);

    @Mapping(target = "images", ignore = true)
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "brand.id", target = "brandId")
    ProductResponse toProductResponse(ProductEntity product);

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "brand.id", target = "brandId")
    @Mapping(target = "images", ignore = true)
    ProductUpdatedResponse toProductUpdatedResponse(ProductEntity product);

    @Mapping(target = "images", ignore = true)
    void updateProductFromRequest(ProductUpdatedRequest request, @MappingTarget ProductEntity product);
}
