package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.authentication.*;
import com.duytranth28_38.ShopApp.dto.response.authentication.PasswordResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.IntrospectResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.LoginResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.RegisterResponse;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.text.ParseException;

public interface IAuthenticationService {
    LoginResponse login(@Valid LoginRequest request, HttpServletRequest httpServletRequest);

    RegisterResponse register(@Valid RegisterRequest request, HttpServletRequest httpServletRequest);

    PasswordResponse forgotPassword(@Valid ForgotPasswordRequest request);

    void logout(String authHeader) throws ParseException, JOSEException;

    IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException;

    LoginResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException;

    PasswordResponse changePassword(@Valid ChangePasswordRequest request, String authHeader) throws ParseException, JOSEException;

    PasswordResponse resetPassword(String username, String email, String passNew);

    void verifyAccount(VerifyAccountRequest request);

    void sendOtp(String username);

    LoginResponse outboundAuthenticate(String code);
}
