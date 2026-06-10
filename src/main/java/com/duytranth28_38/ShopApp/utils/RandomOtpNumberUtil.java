package com.duytranth28_38.ShopApp.utils;

public class RandomOtpNumberUtil {

    private static RandomOtpNumberUtil randomOtpNumberUtil;

    private RandomOtpNumberUtil() {}

    public static RandomOtpNumberUtil getInstance() {
        if (randomOtpNumberUtil == null) {
            randomOtpNumberUtil = new RandomOtpNumberUtil();
        }
        return randomOtpNumberUtil;
    }

    public int getOtp() {
        int code = (int) Math.floor(((Math.random() * 899999) + 100000));
        return code;
    }
}
