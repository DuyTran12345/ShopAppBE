package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.payment.QRCodeCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.QRCodeStatusRequest;
import com.duytranth28_38.ShopApp.dto.request.payment.SepayWebhookRequest;
import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.payment.QRCodeStatusResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.UnsupportedEncodingException;

public interface IPaymentService {
    QRCodeCreationResponse generateQRCode(QRCodeCreationRequest request, HttpServletRequest httpServletRequest)
            throws UnsupportedEncodingException;

    QRCodeStatusResponse getStatusQR(QRCodeStatusRequest request);

    String sepayWebhooks(SepayWebhookRequest request);
}
