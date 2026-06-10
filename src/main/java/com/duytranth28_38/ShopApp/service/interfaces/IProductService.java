package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.product.ProductCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.product.ProductUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductUpdatedResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface IProductService {
    ProductCreationResponse creatProduct(MultipartFile[] images, ProductCreationRequest request) throws IOException;

    ProductResponse getProductById(Long id);

    List<ProductResponse> getAllProducts();

    ProductUpdatedResponse updateProduct(Long id, MultipartFile[] images, ProductUpdatedRequest request) throws IOException;

    void deleteProductById(Long id);

    PageResponse<ProductResponse> getProductsActive(int page, int size);

    PageResponse<ProductResponse> getProductsByCategory(Long category, int page, int size);

    ProductResponse getProductActiveById(Long id);
}
