package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.request.category.CategoryCreationRequest;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryUpdateResponse;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;


public interface ICategoryService {
    CategoryCreationResponse createCategory(Map<String, String> params, MultipartFile img) throws IOException;

    CategoryResponse getCategoryById(Long id);

    List<CategoryResponse> geAllCategory();

    CategoryUpdateResponse updateCategory(Long id, MultipartFile img, Map<String, String> params) throws IOException;

    void deleteCategory(Long id);

    List<CategoryResponse> getAllCategoryActive();

    CategoryResponse getCategoryActiveById(Long id);
}
