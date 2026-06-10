package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.brand.BrandCreationRequest;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandUpdateResponse;
import com.duytranth28_38.ShopApp.entity.BrandEntity;
import com.duytranth28_38.ShopApp.enums.OwnerType;
import com.duytranth28_38.ShopApp.enums.Status;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.BrandMapper;
import com.duytranth28_38.ShopApp.repository.BrandRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IBrandService;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BrandServiceImpl implements IBrandService {

    BrandRepository brandRepository;
    IFileManagementService fileManagementService;
    BrandMapper brandMapper;
    DeleteImgUrlUtil deleteImgUrlUtil;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BrandCreationResponse createBrand(MultipartFile logo, Map<String, String> params) throws IOException {
        BrandCreationRequest request = BrandCreationRequest.builder()
                .name(params.get("name"))
                .description(params.get("description"))
                .altText(params.get("altText"))
                .logo(logo)
                .build();
        BrandEntity brand = BrandEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(Status.ACTIVE.name())
                .build();
        brandRepository.save(brand);

        Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                brand.getId(),
                OwnerType.BRAND_IMAGE,
                request.getIsPrimary(),
                request.getDisplayOrder(),
                request.getAltText()
        );
        var file = fileManagementService.uploadFile(request.getLogo(), fileParams);
        brand.setLogo(file.getUrl());

        return brandMapper.toBrandCreationResponse(brandRepository.save(brand));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public BrandResponse getBrandById(Long id) {
        var bran = brandRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        return brandMapper.toBrandResponse(bran);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<BrandResponse> getAllBrands() {

        List<BrandEntity> brands = brandRepository.findAll();
        if (brands.isEmpty()) throw new AppException(ErrorCode.BRAND_NOT_FOUND);

        return brands.stream()
                .map(brandMapper::toBrandResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BrandUpdateResponse updateBrand(Long id, MultipartFile logo, Map<String, String> params)
            throws IOException {
        var brand = brandRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        brand.setName(params.get("name"));
        brand.setDescription(params.get("description"));
        brand.setStatus(params.get("status"));
        if (logo != null && !logo.isEmpty()) {
            if (brand.getLogo() != null) {
                deleteImgUrlUtil.deleteUrl(brand.getLogo());
            }
            Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                    brand.getId(),
                    OwnerType.BRAND_IMAGE,
                    false,
                    0,
                    params.get("altText")
            );
            var newLogo = fileManagementService.uploadFile(logo,fileParams);
            brand.setLogo(newLogo.getUrl());
        }

        return brandMapper.toBrandUpdateResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteBrandById(Long id) {
        var brand = brandRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        if (brand.getLogo() != null) {
            deleteImgUrlUtil.deleteUrl(brand.getLogo());
        }
        brand.setDeletedAt(LocalDateTime.now());
        brandRepository.save(brand);
    }

    @Override
    public List<BrandResponse> getBrandsActive() {
        List<BrandEntity> brands = brandRepository.findAllByStatusAndDeletedAtIsNull(Status.ACTIVE.name());
        if (brands.isEmpty()) throw new AppException(ErrorCode.BRAND_NOT_FOUND);

        return brands.stream()
                .map(brandMapper::toBrandResponse)
                .toList();
    }

    @Override
    public BrandResponse getBrandActive(Long id) {
        var bran = brandRepository.findByIdAndStatusAndDeletedAtIsNull(id, Status.ACTIVE.name())
                .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
        return brandMapper.toBrandResponse(bran);
    }
}
