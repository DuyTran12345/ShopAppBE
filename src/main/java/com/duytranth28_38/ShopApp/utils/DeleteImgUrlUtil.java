package com.duytranth28_38.ShopApp.utils;

import com.duytranth28_38.ShopApp.service.interfaces.IFileManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteImgUrlUtil {
    private final IFileManagementService fileManagementService;

    public void deleteUrl(String imgUrl) {
        String url = imgUrl.substring(imgUrl.lastIndexOf("download/") + "download/".length());
        fileManagementService.deleteFile(url);
    }
}
