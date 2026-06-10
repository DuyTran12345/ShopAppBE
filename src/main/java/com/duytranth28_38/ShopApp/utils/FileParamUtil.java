package com.duytranth28_38.ShopApp.utils;

import com.duytranth28_38.ShopApp.enums.OwnerType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


public class FileParamUtil {

    private static FileParamUtil fileParamUtil;

    private FileParamUtil() {}

    public static FileParamUtil getInstance() {
        if (fileParamUtil == null) {
            fileParamUtil = new FileParamUtil();
        }
        return fileParamUtil;
    }

    public Map<String, String> buildParams(Long ownerId, OwnerType ownerType,
                                                  Boolean isPrimary, Integer displayOrder,
                                                  String altText) {
        Map<String, String> params = new HashMap<>();
        params.put("ownerId", String.valueOf(ownerId));
        params.put("ownerType", ownerType.name());
        params.put("isPrimary", String.valueOf(isPrimary != null ? isPrimary : false));
        params.put("displayOrder", String.valueOf(displayOrder != null ? displayOrder : 0));
        params.put("altText", altText != null ? altText : "");
        return params;
    }
    public Map<String, String> buildParams(String ownerId, OwnerType ownerType,
                                           Boolean isPrimary, Integer displayOrder,
                                           String altText) {
        Map<String, String> params = new HashMap<>();
        params.put("ownerId", String.valueOf(ownerId));
        params.put("ownerType", ownerType.name());
        params.put("isPrimary", String.valueOf(isPrimary != null ? isPrimary : false));
        params.put("displayOrder", String.valueOf(displayOrder != null ? displayOrder : 0));
        params.put("altText", altText != null ? altText : "");
        return params;
    }
}
