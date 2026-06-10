package com.duytranth28_38.ShopApp.repository.httpClient.event;

import com.duytranth28_38.ShopApp.dto.request.event.EmailRequest;
import com.duytranth28_38.ShopApp.dto.response.event.EmailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@FeignClient(name = "email-client", url = "${event.notification.url}")
public interface EmailClient {
    @PostMapping(value = "/emails", produces = MediaType.APPLICATION_JSON_VALUE)
    EmailResponse sendEmail(@RequestHeader("Authorization") String apiKey,
                            @RequestBody EmailRequest request);
}
