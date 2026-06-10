package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.cart.CartCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.cart.CartResponse;
import com.duytranth28_38.ShopApp.dto.response.cart.CartUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.CartEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "user.id", target = "userId")
    CartCreationResponse toCartCreationResponse(CartEntity cart);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "user.id", target = "userId")
    CartResponse toCartResponse(CartEntity cart);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "user.id", target = "userId")
    CartUpdatedResponse toCartUpdatedResponse(CartEntity cart);
}
