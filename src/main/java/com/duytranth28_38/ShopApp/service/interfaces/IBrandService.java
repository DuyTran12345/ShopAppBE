package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.response.brand.BrandCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandUpdateResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface IBrandService {
    BrandCreationResponse createBrand(MultipartFile logo, Map<String, String> params) throws IOException;

    BrandResponse getBrandById(Long id);

    List<BrandResponse> getAllBrands();

    BrandUpdateResponse updateBrand(Long id, MultipartFile logo, Map<String, String> params) throws IOException;

    void deleteBrandById(Long id);

    List<BrandResponse> getBrandsActive();

    BrandResponse getBrandActive(Long id);
}
