package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandResponse;
import com.duytranth28_38.ShopApp.dto.response.brand.BrandUpdateResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IBrandService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/brand")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BrandController {

    IBrandService brandService;

    @PostMapping
    ApiResponse<BrandCreationResponse> createBrand(@RequestPart(value = "logo", required = false) MultipartFile logo,
                                                   @RequestParam(required = false)Map<String, String> params)
            throws IOException {
        return ApiResponse.<BrandCreationResponse>builder()
                .data(brandService.createBrand(logo, params))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<BrandResponse> getBrandById(@PathVariable("id") Long id) {
        return ApiResponse.<BrandResponse>builder()
                .data(brandService.getBrandById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<BrandResponse>> getAllBrands() {
        return ApiResponse.<List<BrandResponse>>builder()
                .data(brandService.getAllBrands())
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<BrandUpdateResponse> updateBrand(@PathVariable("id") Long id,
                                                 @RequestPart(value = "logo", required = false) MultipartFile logo,
                                                 @RequestParam(required = false) Map<String, String> params)
            throws IOException {
        return ApiResponse.<BrandUpdateResponse>builder()
                .data(brandService.updateBrand(id,logo,params))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteBrandById(@PathVariable("id") Long id) {
        brandService.deleteBrandById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    ApiResponse<List<BrandResponse>> brandsActive() {
        return ApiResponse.<List<BrandResponse>>builder()
                .data(brandService.getBrandsActive())
                .build();
    }
    @GetMapping("/active/{id}")
    ApiResponse<BrandResponse> getBrandActive(@PathVariable("id") Long id) {
        return ApiResponse.<BrandResponse>builder()
                .data(brandService.getBrandActive(id))
                .build();
    }
}
