package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.banner.BannerCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.banner.BannerUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerUpdatedResponse;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface IBannerService {
    BannerCreationResponse creationBanner(MultipartFile img, BannerCreationRequest request) throws IOException;

    List<BannerResponse> getBanners();

    BannerResponse getBannerById(String id);

    BannerUpdatedResponse updateBanner(MultipartFile img, String id, BannerUpdatedRequest request) throws IOException;

    void deleteBanner(String id);
}
