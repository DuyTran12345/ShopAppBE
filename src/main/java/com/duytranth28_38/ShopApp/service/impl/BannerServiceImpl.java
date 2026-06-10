package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.banner.BannerCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.banner.BannerUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerResponse;
import com.duytranth28_38.ShopApp.dto.response.banner.BannerUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.BannerEntity;
import com.duytranth28_38.ShopApp.enums.OwnerType;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.BannerMapper;
import com.duytranth28_38.ShopApp.repository.BannerRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IBannerService;
import com.duytranth28_38.ShopApp.service.interfaces.IFileManagementService;
import com.duytranth28_38.ShopApp.utils.DeleteImgUrlUtil;
import com.duytranth28_38.ShopApp.utils.FileParamUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BannerServiceImpl implements IBannerService {

    BannerRepository bannerRepository;
    BannerMapper bannerMapper;
    IFileManagementService fileManagementService;
    DeleteImgUrlUtil deleteImgUrlUtil;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BannerCreationResponse creationBanner(MultipartFile img, BannerCreationRequest request) throws IOException {

        BannerEntity banner = bannerMapper.toBannerEntityCreation(request);
        bannerRepository.save(banner);

        Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                banner.getId(),
                OwnerType.BANNER_IMAGE,
                false,
                0,
                "Banner " + banner.getId()
        );
        var file = fileManagementService.uploadFile(img, fileParams);
        banner.setImgUrl(file.getUrl());



        return bannerMapper.toBannerCreationResponse(bannerRepository.save(banner));
    }

    @Override
    public List<BannerResponse> getBanners() {
        List<BannerEntity> banners = bannerRepository.findAllByOrderByDisplayOrderAsc();
        banners.stream()
                .findAny()
                .orElseThrow(() -> new AppException(ErrorCode.BANNER_NOT_FOUND));


        return banners.stream()
                .map(bannerMapper::toBannerResponse)
                .toList();
    }

    @Override
    public BannerResponse getBannerById(String id) {
        BannerEntity banner = bannerRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.BANNER_NOT_FOUND));

        return bannerMapper.toBannerResponse(banner);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BannerUpdatedResponse updateBanner(MultipartFile img, String id, BannerUpdatedRequest request)
            throws IOException {
        var banner = bannerRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.BANNER_NOT_FOUND));
        banner.setLinkUrl(request.getLinkUrl());
        banner.setStartDate(request.getStartDate());
        banner.setEndDate(request.getEndDate());
        banner.setDisplayOrder(request.getDisplayOrder());

        if (img != null && !img.isEmpty()) {
            if (banner.getImgUrl() != null) {
                deleteImgUrlUtil.deleteUrl(banner.getImgUrl());
            }

            Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                    banner.getId(),
                    OwnerType.BANNER_IMAGE,
                    false,
                    request.getDisplayOrder(),
                    "Banner " + banner.getId()
            );
            var file = fileManagementService.uploadFile(img, fileParams);
            banner.setImgUrl(file.getUrl());
        }


        return bannerMapper.toBannerUpdatedResponse(bannerRepository.save(banner));
    }

    @Override
    @Transactional
    public void deleteBanner(String id) {
        var banner = bannerRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.BANNER_NOT_FOUND));
        try {
            bannerRepository.delete(banner);
        }catch (Exception e) {
            throw new RuntimeException("Có lỗi xảy ra khi xóa banner: " + banner.getId());
        }
    }
}
