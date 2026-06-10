package com.duytranth28_38.ShopApp.controller.admin;

import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.PaymentMethodUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.PaymentMethodUpdatedResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IPaymentMethodService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/payment_method")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentMethodController {

    IPaymentMethodService paymentMethodService;

    @PostMapping
    ApiResponse<PaymentMethodCreationResponse> createPaymentMethod(@RequestBody PaymentMethodCreationRequest request) {
        return ApiResponse.<PaymentMethodCreationResponse>builder()
                .data(paymentMethodService.createPaymentMethod(request))
                .build();
    }

    @GetMapping("/{code}")
    ApiResponse<PaymentMethodResponse> getPaymentMethodByCode(@PathVariable("code") String code) {
        return ApiResponse.<PaymentMethodResponse>builder()
                .data(paymentMethodService.getPaymentMethodByCode(code))
                .build();
    }

    @GetMapping()
    ApiResponse<List<PaymentMethodResponse>> getPaymentMethods() {
        return ApiResponse.<List<PaymentMethodResponse>>builder()
                .data(paymentMethodService.getPaymentMethods())
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<PaymentMethodUpdatedResponse> updatePaymentMethod(@PathVariable("id") Long id,
                                                                  @RequestBody PaymentMethodUpdatedRequest request) {
        return ApiResponse.<PaymentMethodUpdatedResponse>builder()
                .data(paymentMethodService.updatePaymentMethod(id,request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deletePaymentMethodById(@PathVariable("id") Long id) {
        paymentMethodService.deletePaymentMethodById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/all")
    ApiResponse<List<PaymentMethodResponse>> loadAllPaymentMethodToUser() {

        return ApiResponse.<List<PaymentMethodResponse>>builder()
                .data(paymentMethodService.loadAllPaymentMethodToUser())
                .build();
    }
}
