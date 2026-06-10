package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.event.EmailRequest;
import com.duytranth28_38.ShopApp.dto.response.event.EmailResponse;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.repository.httpClient.event.EmailClient;
import com.duytranth28_38.ShopApp.service.interfaces.IEmailService;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmailServiceImpl implements IEmailService {
    EmailClient emailClient;

    @NonFinal
    @Value("${event.notification.key}")
    String apiKey;


    @Override
    public EmailResponse sendEmail(EmailRequest request) {
        try {
            return emailClient.sendEmail(apiKey,request);
        } catch (FeignException e) {
            throw new AppException(ErrorCode.CANNOT_SEND_EMAIL);
        }
    }
}
