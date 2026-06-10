package com.duytranth28_38.ShopApp.repository.httpClient;

import com.duytranth28_38.ShopApp.dto.request.authentication.ExchangeTokenRequest;
import com.duytranth28_38.ShopApp.dto.response.authentication.ExchangeTokenResponse;
import feign.QueryMap;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "outbound-identity", url = "https://oauth2.googleapis.com/")
public interface OutboundIdentityClient {

    @PostMapping(value = "/token", produces = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    ExchangeTokenResponse exchangeToken(@QueryMap ExchangeTokenRequest request);
}
