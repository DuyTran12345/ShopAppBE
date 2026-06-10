package com.duytranth28_38.ShopApp.service.interfaces;

import com.nimbusds.jwt.SignedJWT;

import java.text.ParseException;
import java.util.Date;

public interface ITokenBlacklistService {
    void updatePasswordChangeTime(Long userId);
    boolean isTokenValidAfterPasswordChange(Long userId, Date tokenIssuedAt);
}
