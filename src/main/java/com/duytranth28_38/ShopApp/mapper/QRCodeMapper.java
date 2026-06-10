package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeCreationResponse;
import com.duytranth28_38.ShopApp.entity.QRCodeEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface QRCodeMapper {
    QRCodeCreationResponse toQrCodeCreationResponse(QRCodeEntity qrCode);
}
