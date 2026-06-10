package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodUpdatedResponse;

import java.util.List;

public interface IPaymentMethodService {
    PaymentMethodCreationResponse createPaymentMethod(PaymentMethodCreationRequest request);

    PaymentMethodResponse getPaymentMethodByCode(String code);

    List<PaymentMethodResponse> getPaymentMethods();

    PaymentMethodUpdatedResponse updatePaymentMethod(Long id, PaymentMethodUpdatedRequest request);

    void deletePaymentMethodById(Long id);

    List<PaymentMethodResponse> loadAllPaymentMethodToUser();
}
