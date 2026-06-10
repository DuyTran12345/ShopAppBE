package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.request.authentication.*;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.PasswordResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.IntrospectResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.LoginResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.RegisterResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IAuthenticationService;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    IAuthenticationService authenticationService;

    @PostMapping("/login")
    ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest request, HttpServletRequest httpServletRequest) {
        return ApiResponse.<LoginResponse>builder()
                .data(authenticationService.login(request,httpServletRequest))
                .build();
    }

    @PostMapping("/register")
    ApiResponse<RegisterResponse> register(@RequestBody @Valid RegisterRequest request
            , HttpServletRequest httpServletRequest) {
        return ApiResponse.<RegisterResponse>builder()
                .data(authenticationService.register(request, httpServletRequest))
                .build();
    }

    @PostMapping("/forgot-password")
    ApiResponse<PasswordResponse> forgotPassword(@RequestBody @Valid ForgotPasswordRequest request) {
        return ApiResponse.<PasswordResponse>builder()
                .data(authenticationService.forgotPassword(request))
                .build();
    }

    @GetMapping("/reset-password")
    ApiResponse<PasswordResponse> resetPassword(@RequestParam("username") String username,
                                                @RequestParam("email") String email,
                                                @RequestParam("passNew") String passNew) {
        return ApiResponse.<PasswordResponse>builder()
                .data(authenticationService.resetPassword(username, email, passNew))
                .build();
    }

    @PutMapping("/change-password")
    ApiResponse<PasswordResponse> changePassword(@RequestBody @Valid ChangePasswordRequest request,
                                                 @RequestHeader("Authorization") String authHeader)
            throws ParseException, JOSEException {
        return ApiResponse.<PasswordResponse>builder()
                .data(authenticationService.changePassword(request,authHeader))
                .build();
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader)
            throws ParseException, JOSEException {
        authenticationService.logout(authHeader);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspectToken(@RequestBody IntrospectRequest request)
            throws ParseException, JOSEException {
        return ApiResponse.<IntrospectResponse>builder()
                .data(authenticationService.introspect(request))
                .build();
    }

    @PostMapping("refresh-token")
    ApiResponse<LoginResponse> refreshToken(@RequestBody RefreshRequest request)
            throws ParseException, JOSEException {
        return ApiResponse.<LoginResponse>builder()
                .data(authenticationService.refreshToken(request))
                .build();
    }

    @PostMapping("verify-account")
    ResponseEntity<Void> verifyAccount(@RequestBody VerifyAccountRequest request) {
        authenticationService.verifyAccount(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("resend-otp")
    ResponseEntity<Void> sendOtp(@RequestParam("username") String username) {
        authenticationService.sendOtp(username);
        return ResponseEntity.noContent().build();
    }

    //login with gg
    @PostMapping("/outbound/authentication")
    ApiResponse<LoginResponse> outboundAuthenticate(@RequestParam("code") String code) {
        return ApiResponse.<LoginResponse>builder()
                .data(authenticationService.outboundAuthenticate(code))
                .build();
    }

}
