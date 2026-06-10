package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.request.product.ProductCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.product.ProductUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductUpdatedResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IProductService;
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
@RequestMapping("/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductController {

    IProductService productService;

    @PostMapping
    ApiResponse<ProductCreationResponse> creatProduct(@RequestPart(value = "images", required = false)
                                                        MultipartFile[] images,
                                                      @ModelAttribute ProductCreationRequest request)
            throws IOException {
        return ApiResponse.<ProductCreationResponse>builder()
                .data(productService.creatProduct(images,request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<ProductResponse> getProductById(@PathVariable("id") Long id) {
        return ApiResponse.<ProductResponse>builder()
                .data(productService.getProductById(id))
                .build();
    }

    @GetMapping
    ApiResponse<List<ProductResponse>> getAllProducts() {
        return ApiResponse.<List<ProductResponse>>builder()
                .data(productService.getAllProducts())
                .build();
    }
    @PutMapping("/{id}")
    ApiResponse<ProductUpdatedResponse> updateProduct(@PathVariable("id") Long id,
                                                      @RequestPart(value = "images", required = false)
                                                        MultipartFile[] images,
                                                      @ModelAttribute ProductUpdatedRequest request)
            throws IOException {
        return ApiResponse.<ProductUpdatedResponse>builder()
                .data(productService.updateProduct(id,images,request))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteProductById(@PathVariable("id") Long id) {
        productService.deleteProductById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    ApiResponse<PageResponse<ProductResponse>> getProductsActive(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "8") int size) {
        return ApiResponse.<PageResponse<ProductResponse>>builder()
                .data(productService.getProductsActive(page,size))
                .build();
    }

    @GetMapping("/active/{id}")
    ApiResponse<ProductResponse> getProductActiveById(@PathVariable("id") Long id) {
        return ApiResponse.<ProductResponse>builder()
                .data(productService.getProductActiveById(id))
                .build();
    }

    @GetMapping("/active/category/{category}")
    ApiResponse<PageResponse<ProductResponse>> getProductsByCategory(
            @PathVariable("category") Long category,
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue =  "8") int size
    ) {
        return ApiResponse.<PageResponse<ProductResponse>>builder()
                .data(productService.getProductsByCategory(category, page, size))
                .build();
    }
}
