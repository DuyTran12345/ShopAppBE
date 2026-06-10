package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.authentication.*;
import com.duytranth28_38.ShopApp.dto.request.user.OutboundUserResponse;
import com.duytranth28_38.ShopApp.dto.response.authentication.*;
import com.duytranth28_38.ShopApp.entity.InvalidatedTokenEntity;
import com.duytranth28_38.ShopApp.entity.OtpEntity;
import com.duytranth28_38.ShopApp.entity.RoleEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.enums.Role;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.AuthenticationMapper;
import com.duytranth28_38.ShopApp.repository.InvalidatedTokenRepository;
import com.duytranth28_38.ShopApp.repository.OtpRepository;
import com.duytranth28_38.ShopApp.repository.RoleRepository;
import com.duytranth28_38.ShopApp.repository.UserRepository;
import com.duytranth28_38.ShopApp.repository.httpClient.OutboundIdentityClient;
import com.duytranth28_38.ShopApp.repository.httpClient.OutboundUserClient;
import com.duytranth28_38.ShopApp.service.interfaces.IAuthenticationService;
import com.duytranth28_38.ShopApp.service.interfaces.ITokenBlacklistService;
import com.duytranth28_38.ShopApp.utils.JwtUtil;
import com.duytranth28_38.ShopApp.utils.RandomOtpNumberUtil;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import com.duytranth28_38.ShopApp.utils.email.EmailForgotPasswordUtil;
import com.duytranth28_38.ShopApp.utils.email.EmailRegisterUtil;
import com.duytranth28_38.ShopApp.utils.email.SendEmailUtil;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationServiceImpl implements IAuthenticationService {

    UserRepository userRepository;
    RoleRepository roleRepository;
    InvalidatedTokenRepository invalidatedTokenRepository;
//    OtpRepository otpRepository;

    ITokenBlacklistService tokenBlacklistService;

    JwtUtil jwtUtil;
    SendEmailUtil sendEmailUtil;

    PasswordEncoder passwordEncoder;

    AuthenticationMapper authenticationMapper;

    SecurityUtils securityUtils;

    OutboundIdentityClient outboundIdentityClient;
    OutboundUserClient outboundUserClient;

    @NonFinal
    @Value("${jwt.link-reset-password}")
    String LINK_FORGOT_PASSWORD;

    @NonFinal
    @Value("${spring.outbound.google.client-id}")
    String CLIENT_ID;

    @NonFinal
    @Value("${spring.outbound.google.client-secret}")
    String CLIENT_SECRET;

    @NonFinal
    @Value("${spring.outbound.google.redirect-uri}")
    String REDIRECT_URI;

    @NonFinal
    String GRANT_TYPE = "authorization_code";


    @Override
    public LoginResponse login(LoginRequest request, HttpServletRequest httpServletRequest) {

        var user = userRepository
                .findByUsernameAndDeletedAtIsNull(request.getUsername().trim())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        boolean authenticated = passwordEncoder.matches(request.getPassword().trim(), user.getPassword());
        assertThat(authenticated, ErrorCode.WRONG_PASSWORD);
        assertThat(user.isActive(), ErrorCode.USER_NOT_ACTIVE);
        assertThat(!user.isBan(), ErrorCode.USER_IS_BAN);
        user.setIpAddress(securityUtils.getClientIp(httpServletRequest));
        user.setUserAgent(securityUtils.getUserAgent(httpServletRequest));
        user.setLastTimeLogin(LocalDateTime.now());
        userRepository.save(user);
        String token = jwtUtil.generateToken(user);
        return LoginResponse.builder()
                .authenticated(true)
                .token(token)
                .build();
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request, HttpServletRequest httpServletRequest) {
        String username = request.getUsername().trim();
        String password = request.getPassword().trim();
        String rePassword = request.getRePassword().trim();

        assertThat(rePassword.equals(password), ErrorCode.REPASS_NOT_MATCHES_PASSWORD);
        assertThat(!userRepository.existsByEmail(request.getEmail()), ErrorCode.EMAIL_EXISTED);
        int otp = RandomOtpNumberUtil.getInstance().getOtp();
        OtpEntity otpEntity = OtpEntity.builder()
                .code(otp)
                .expireTime(LocalDateTime.now().plusMinutes(10))
                .build();
        HashSet<RoleEntity> roles = new HashSet<>();
        roleRepository.findById(Role.USER.name()).ifPresent(roles::add);

        UserEntity user = UserEntity.builder()
                .username(username)
                .password(passwordEncoder.encode(rePassword))
                .email(request.getEmail())
                .roles(roles)
                .otpEntity(otpEntity)
                .active(false)
                .ban(false)
                .ipAddress(securityUtils.getClientIp(httpServletRequest))
                .userAgent(securityUtils.getUserAgent(httpServletRequest))
                .build();
        try {
            userRepository.save(user);
            sendEmailUtil.send(request.getEmail(), EmailRegisterUtil.getInstance().SUBJECT
                    , EmailRegisterUtil.getInstance().body(username,otp));
        } catch (DataIntegrityViolationException e) {
            log.warn("User đã tồn tại, {}", user);
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        return authenticationMapper.toRegisterResponse(user);
    }

    @Override
    @Transactional
    public PasswordResponse forgotPassword(ForgotPasswordRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();

        //check user trong DB
        var user = userRepository.findByUsernameAndEmailAndDeletedAtIsNull(username,email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        //random mk
        int passRandom = RandomOtpNumberUtil.getInstance().getOtp();
        String passHash = passwordEncoder.encode(String.valueOf(passRandom));


        //gắn link
        String linkResetPassword = LINK_FORGOT_PASSWORD + "username=" + user.getUsername() + "&"
                + "email=" + request.getEmail() + "&" + "passNew=" + passHash;

        //gửi mail
        sendEmailUtil.send(request.getEmail(),
                EmailForgotPasswordUtil.getInstance().SUBJECT,
                EmailForgotPasswordUtil.getInstance().body(linkResetPassword,
                        String.valueOf(passRandom)
                        ,user));
        user.setPassNewRS(passHash);
        user.setPasswordResetLinkExpirationTime(LocalDateTime.now().plusMinutes(10));
        user.setResetPassword(false);
        userRepository.save(user);

        return PasswordResponse.builder()
                .content("Chúng tôi vừa gửi email cho bạn: " + request.getEmail() +
                        "\nVui lòng kiểm tra hộp thử để lấy lại mật khẩu" +
                        "\nĐường dẫn kích hoạt chỉ có thời hạn trong 10 phút" +
                        "\nLưu ý: Vui lòng kiểm tra kỹ trong: Bulk mail / Junk mail / Spam mail / Thư rác, " +
                        "trong trường hợp hộp thư bạn lọc tự động")
                .build();
    }

    @Override
    public void logout(String authHeader) throws ParseException, JOSEException {
        String token = jwtUtil.extractToken(authHeader);

        jwtUtil.removeToken(token);
    }

    @Override
    public IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException {
        String token = request.getToken();
        boolean isValid = true;
        try {
            jwtUtil.verifyToken(token,false);
        } catch (AppException e) {
            isValid = false;
        }
        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    @Override
    public LoginResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException {
        var signJwt = jwtUtil.verifyToken(request.getToken(), true);

        //xoa token gan het han
        var jit = signJwt.getJWTClaimsSet().getJWTID();
        var expiryTime = signJwt.getJWTClaimsSet().getExpirationTime();

        InvalidatedTokenEntity token = InvalidatedTokenEntity.builder()
                .id(jit)
                .expiryTime(expiryTime)
                .build();
        invalidatedTokenRepository.save(token);

        var userId = signJwt.getJWTClaimsSet().getSubject();
        var user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));
        var token1 = jwtUtil.generateToken(user);
        return LoginResponse.builder()
                .token(token1)
                .authenticated(true)
                .build();
    }

    @Override
    @Transactional
    public PasswordResponse changePassword(ChangePasswordRequest request, String authHeader)
            throws ParseException, JOSEException {
        String token = jwtUtil.extractToken(authHeader);

        var signJwt = jwtUtil.verifyToken(token,false);

        String userId = signJwt.getJWTClaimsSet().getSubject();
        String passwordOld = request.getPasswordOld().trim();
        String passwordNew = request.getPasswordNew().trim();
        String rePasswordNew = request.getRePasswordNew().trim();

        var user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        validatePasswordChange(user,passwordOld,passwordNew,rePasswordNew);


        user.setPassword(passwordEncoder.encode(rePasswordNew)); // lưu pass mới
        user.setLastPasswordChange(LocalDateTime.now());
        userRepository.save(user);

        tokenBlacklistService.updatePasswordChangeTime(Long.valueOf(userId));

        jwtUtil.removeToken(token);

        return PasswordResponse.builder()
                .content("Đổi mật khẩu thành công, vui lòng đăng nhập lại")
                .build();
    }

    @Override
    @Transactional
    public PasswordResponse resetPassword(String username, String email, String passNew) {

        var user = userRepository.findByUsernameAndEmailAndDeletedAtIsNull(username, email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        assertThat(!(LocalDateTime.now().isAfter(user.getPasswordResetLinkExpirationTime())),
                ErrorCode.LINK_HAS_EXPIRED);
        assertThat(!user.isResetPassword(), ErrorCode.IS_RESET_PASSWORD);
        assertThat((user.getPassNewRS().equals(passNew)),ErrorCode.LINK_RESET_PASSWORD_INVALID);

        user.setPassword(passNew);
        user.setLastPasswordChange(LocalDateTime.now());
        user.setResetPassword(true);
        user.setPassNewRS(null);

        userRepository.save(user);

        return PasswordResponse.builder()
                .content("Đặt lại mật khẩu thành công, hãy đăng nhập bằng mật khẩu chúng tôi gửi trong email của bạn")
                .build();
    }

    @Override
    @Transactional
    public void verifyAccount(VerifyAccountRequest request) {
        UserEntity user = userRepository.findByUsernameAndDeletedAtIsNull(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        assertThat(!user.isActive(), ErrorCode.USER_ACTIVE);
        assertThat(!user.isBan(), ErrorCode.USER_IS_BAN);

        OtpEntity otp = user.getOtpEntity();
        assertThat(otp != null, ErrorCode.OTP_NOT_FOUND);

        assertThat(!(otp.getExpireTime() != null && otp.getExpireTime().isBefore(LocalDateTime.now())),
                ErrorCode.OTP_EXPIRED);
        assertThat(otp.getCode().equals(Integer.valueOf(request.getOtp())),ErrorCode.OTP_INVALID);

        user.setActive(true);
        user.setUpdatedTime(LocalDateTime.now());

        otp.setVerifyAt(LocalDateTime.now());

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void sendOtp(String username) {
        UserEntity user = userRepository.findByUsernameAndDeletedAtIsNull(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        assertThat(!user.isActive(), ErrorCode.USER_ACTIVE);
        assertThat(!user.isBan(), ErrorCode.USER_IS_BAN);

        int otp = RandomOtpNumberUtil.getInstance().getOtp();
        user.getOtpEntity().setCode(otp);
        user.getOtpEntity().setVerifyAt(null);
        user.getOtpEntity().setExpireTime(LocalDateTime.now().plusMinutes(10));

        try {
            userRepository.save(user);
            sendEmailUtil.send(user.getEmail(),EmailRegisterUtil.getInstance().SUBJECT,
                    EmailRegisterUtil.getInstance().body(username,otp));
        } catch (Exception e) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    //login with gg
    @Override
    @Transactional
    public LoginResponse outboundAuthenticate(String code) {

        ExchangeTokenResponse response = outboundIdentityClient.exchangeToken(ExchangeTokenRequest.builder()
                        .code(code)
                        .clientId(CLIENT_ID)
                        .clientSecret(CLIENT_SECRET)
                        .redirectUri(REDIRECT_URI)
                        .grantType(GRANT_TYPE)
                .build());
        //get user info from google
        OutboundUserResponse userInfo = outboundUserClient.getUserInfo("json",response.getAccessToken());

        //set role
        HashSet<RoleEntity> roles = new HashSet<>();
        roleRepository.findById(Role.USER.name()).ifPresent(roles::add);

        //onboard user vào DB
        int otp = RandomOtpNumberUtil.getInstance().getOtp();
        OtpEntity otpEntity = OtpEntity.builder()
                .code(otp)
                .expireTime(LocalDateTime.now().plusMinutes(10))
                .build();
        String userName = userInfo.getEmail().split("@")[0] + "_" +
                RandomOtpNumberUtil.getInstance().getOtp(); //them so ngau nhien
        var userOutbound = userRepository.findByEmail(userInfo.getEmail())
                .orElseGet(
                        () -> userRepository.save(UserEntity.builder()
                                        .username(userName)
                                        .firstName(userInfo.getGivenName())
                                        .lastName(userInfo.getFamilyName())
                                        .email(userInfo.getEmail())
                                        .roles(roles)
                                        .avatar(userInfo.getPicture())
                                        .password(passwordEncoder.encode(userInfo.getEmail()))
                                        .otpEntity(otpEntity)
                                        .active(true)
                                .build())
                );
//        sendEmailUtil.send(userInfo.getEmail(),EmailRegisterUtil.getInstance().SUBJECT,
//                EmailRegisterUtil.getInstance().body(userName,otp));
        var token = jwtUtil.generateToken(userOutbound);

        return LoginResponse.builder()
                .authenticated(true)
                .token(token)
                .build();
    }

    private void validatePasswordChange(UserEntity user, String passwordOld, String passwordNew, String rePasswordNew) {
        boolean authenticated = passwordEncoder.matches(passwordOld, user.getPassword());
        assertThat(authenticated, ErrorCode.WRONG_PASSWORD_OLD);
        assertThat(rePasswordNew.equals(passwordNew), ErrorCode.REPASS_NOT_MATCHES_PASSWORD);
        assertThat(!rePasswordNew.equals(passwordOld), ErrorCode.REPASS_MATCHES_PASSWORD_OLD);
    }


    private void assertThat(boolean condition, ErrorCode errorCode) {
        if (!condition) {
            throw new AppException(errorCode);
        }
    }

}
