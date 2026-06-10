package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.category.CategoryCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryUpdateResponse;
import com.duytranth28_38.ShopApp.entity.CategoryEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryCreationResponse toCategoryCreationResponse(CategoryEntity category);

    CategoryResponse toCategoryResponse(CategoryEntity category);

    CategoryUpdateResponse toCategoryUpdateResponse(CategoryEntity category);
}
