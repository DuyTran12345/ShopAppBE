package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.request.payment.QRCodeCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.QRCodeStatusRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.SepayWebhookRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeStatusResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.SepayWebhookResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;

@Slf4j
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentController {

    IPaymentService paymentService;

    @PostMapping("/qr-code")
    ApiResponse<QRCodeCreationResponse> generateQRCode(@RequestBody QRCodeCreationRequest request,
                                                       HttpServletRequest httpServletRequest)
            throws UnsupportedEncodingException {

        return ApiResponse.<QRCodeCreationResponse>builder()
                .data(paymentService.generateQRCode(request, httpServletRequest))
                .build();
    }

    @PostMapping("/qr-code/check")
    ApiResponse<QRCodeStatusResponse> getStatusQR(@RequestBody QRCodeStatusRequest request) {

        return ApiResponse.<QRCodeStatusResponse>builder()
                .data(paymentService.getStatusQR(request))
                .build();
    }

    @PostMapping("/sepay/webhooks")
    ResponseEntity<SepayWebhookResponse> sepayWebhooks(@RequestBody SepayWebhookRequest request) {
        log.warn("sepay hooks");
        String message = paymentService.sepayWebhooks(request);
        return ResponseEntity.ok(SepayWebhookResponse.builder()
                        .success(message.equals("Payment successful"))
                        .message(message)
                .build());
    }

}
