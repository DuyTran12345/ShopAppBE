package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.service.interfaces.ITokenBlacklistService;
import com.duytranth28_38.ShopApp.utils.JwtUtil;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Duration;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenBlacklistService implements ITokenBlacklistService {

    RedisTemplate<String, String> redisTemplate;


    @Override
    public void updatePasswordChangeTime(Long userId) {
        String key = "pwd_change" + userId;
        redisTemplate.opsForValue().set(key,
                String.valueOf(System.currentTimeMillis()),
                Duration.ofDays(30)
                );
    }

    @Override
    public boolean isTokenValidAfterPasswordChange(Long userId, Date tokenIssuedAt) {
        String key = "pwd_change" + userId;
        String passwordChangeTime = redisTemplate.opsForValue().get(key);

        if (passwordChangeTime != null) {
            long pwdChangeTimestamp = Long.parseLong(passwordChangeTime);
            return tokenIssuedAt.getTime() >= pwdChangeTimestamp;
        }
        return true; // ko đổi mk
    }



}
