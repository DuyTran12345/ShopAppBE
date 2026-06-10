package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.event.EmailRequest;
import com.duytranth28_38.ShopApp.dto.response.event.EmailResponse;

public interface IEmailService {
    EmailResponse sendEmail(EmailRequest request);
}
