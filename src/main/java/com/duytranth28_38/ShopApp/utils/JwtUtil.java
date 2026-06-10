package com.duytranth28_38.ShopApp.utils;

import com.duytranth28_38.ShopApp.entity.InvalidatedTokenEntity;
import com.duytranth28_38.ShopApp.entity.UserEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.repository.InvalidatedTokenRepository;
import com.duytranth28_38.ShopApp.repository.UserRepository;
import com.duytranth28_38.ShopApp.service.interfaces.ITokenBlacklistService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class JwtUtil {

    @Value("${jwt.singerKey}")
    String SINGER_KEY;

    @Value("${jwt.valid-duration}")
    int VALID_DURATION;

    @Value("${jwt.refreshable-duration}")
    int REFRESHABLE_DURATION;


    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final UserRepository userRepository;
    private final ITokenBlacklistService tokenBlacklistService;


    public String generateToken(UserEntity user) {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issuer("Duy")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope",buildScope(user))
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(jwsHeader, payload);

        try {
            jwsObject.sign(new MACSigner(SINGER_KEY.getBytes(StandardCharsets.UTF_8)));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token:, ", e);
            throw new RuntimeException(e);
        }
    }

    public SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        JWSVerifier jwsVerifier = new MACVerifier(SINGER_KEY.getBytes(StandardCharsets.UTF_8));

        SignedJWT signedJWT = SignedJWT.parse(token);
        Date exprieTime = (isRefresh)
                ? new Date(signedJWT.getJWTClaimsSet().getIssueTime().toInstant()
                .plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS).toEpochMilli()) //refresh token
                : signedJWT.getJWTClaimsSet().getExpirationTime();

        var verified = signedJWT.verify(jwsVerifier);
        if (!(verified && exprieTime.after(new Date()))) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) { //có trong DB -> đã logout, hết hạn
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        validateTokenAgainstPasswordChange(signedJWT);
        return signedJWT;
    }

    public void removeToken(String token) throws JOSEException, ParseException {
        try {
            var signToken = verifyToken(token,true);
            String jit = signToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();
            InvalidatedTokenEntity invalidatedToken = InvalidatedTokenEntity.builder()
                    .id(jit)
                    .expiryTime(expiryTime)
                    .build();
            invalidatedTokenRepository.save(invalidatedToken);

            String userId = signToken.getJWTClaimsSet().getSubject();
            if (userId != null &&  !userId.equals("anonymousUser")) {
                var user = userRepository.findById(Long.valueOf(userId))
                        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
                user.setLastTimeLogout(LocalDateTime.now());
                userRepository.save(user);
            }
        } catch (AppException e) {
            log.info("Token đã hết hạn");
        }
    }

    public String extractToken(String authHeader) {
        if (authHeader == null || authHeader.isEmpty()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
    }

    private void validateTokenAgainstPasswordChange(SignedJWT signedJWT) throws ParseException {
        String userId = signedJWT.getJWTClaimsSet().getSubject();
        Date tokenIssuedAt = signedJWT.getJWTClaimsSet().getIssueTime();

        boolean isValid = tokenBlacklistService.isTokenValidAfterPasswordChange(
                Long.valueOf(userId), tokenIssuedAt);

        if (!isValid) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }

    private String buildScope(UserEntity user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions())) {
                    role.getPermissions().forEach(permission -> {
                        stringJoiner.add(permission.getName());
                    });
                }
            });
        }
        return stringJoiner.toString();
    }
}
