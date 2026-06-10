package com.duytranth28_38.ShopApp.mapper;

import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.PaymentMethodEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PaymentMethodMapper {

    PaymentMethodEntity toPaymentMethodCreation(PaymentMethodCreationRequest request);

    PaymentMethodCreationResponse toPaymentMethodCreationResponse(PaymentMethodEntity paymentMethod);

    PaymentMethodResponse toPaymentMethodResponse(PaymentMethodEntity paymentMethod);

    void updatePaymentMethodFormRequest(PaymentMethodUpdatedRequest request,
                                        @MappingTarget PaymentMethodEntity paymentMethod);

    PaymentMethodUpdatedResponse toPaymentMethodUpdatedResponse(PaymentMethodEntity paymentMethod);
}
