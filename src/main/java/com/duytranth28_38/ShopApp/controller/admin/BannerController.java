package com.duytranth28_38.ShopApp.controller.admin;

import com.duytranth28_38.ShopApp.dto.request.banner.BannerCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.banner.BannerUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerUpdatedResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IBannerService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/banner")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BannerController {

    IBannerService bannerService;

    @PostMapping
    ApiResponse<BannerCreationResponse> creationBanner(@RequestPart("imgUrl")MultipartFile imgUrl,
                                                       @ModelAttribute BannerCreationRequest request)
            throws IOException {
        return ApiResponse.<BannerCreationResponse>builder()
                .data(bannerService.creationBanner(imgUrl,request))
                .build();
    }

    @GetMapping
    ApiResponse<List<BannerResponse>> getBanners() {
        return ApiResponse.<List<BannerResponse>>builder()
                .data(bannerService.getBanners())
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<BannerResponse> getBannerById(@PathVariable("id") String id) {
        return ApiResponse.<BannerResponse>builder()
                .data(bannerService.getBannerById(id))
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<BannerUpdatedResponse> updateBanner(@RequestPart("img") MultipartFile img,
                                                    @PathVariable("id") String id,
                                                    @ModelAttribute BannerUpdatedRequest request) throws IOException {
        return ApiResponse.<BannerUpdatedResponse>builder()
                .data(bannerService.updateBanner(img,id,request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteBanner(@PathVariable("id") String id) {
        bannerService.deleteBanner(id);
        return ResponseEntity.noContent().build();
    }
}
