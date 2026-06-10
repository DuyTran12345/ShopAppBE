package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryUpdateResponse;
import com.duytranth28_38.ShopApp.service.interfaces.ICategoryService;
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
@RequestMapping("/category")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryController {

    ICategoryService categoryService;

    @PostMapping
    ApiResponse<CategoryCreationResponse> createCategory(@RequestParam Map<String, String> params,
                                                         @RequestParam(value = "img", required = false) MultipartFile img)
            throws IOException {

        return ApiResponse.<CategoryCreationResponse>builder()
                .data(categoryService.createCategory(params,img))
                .build();
    }

    @GetMapping({"/{id}"})
    ApiResponse<CategoryResponse> getCategoryById(@PathVariable("id") Long id) {
        return ApiResponse.<CategoryResponse>builder()
                .data(categoryService.getCategoryById(id))
                .build();
    }

    @GetMapping()
    ApiResponse<List<CategoryResponse>> getAllCategory() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .data(categoryService.geAllCategory())
                .build();
    }
    @GetMapping("/active")
    ApiResponse<List<CategoryResponse>> getAllCategoryActive() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .data(categoryService.getAllCategoryActive())
                .build();
    }
    @GetMapping("/active/{id}")
    ApiResponse<CategoryResponse> getCategoryActiveById(@PathVariable("id") Long id) {
        return ApiResponse.<CategoryResponse>builder()
                .data(categoryService.getCategoryActiveById(id))
                .build();
    }

    @PutMapping("/{id}")
    ApiResponse<CategoryUpdateResponse> updateCategory(@PathVariable("id") Long id,
                                                       @RequestPart(value = "img", required = false) MultipartFile img,
                                                       @RequestParam(required = false) Map<String, String> params)
            throws IOException {
        return ApiResponse.<CategoryUpdateResponse>builder()
                .data(categoryService.updateCategory(id,img,params))
                .build();
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteCategory(@PathVariable("id") Long id) {
        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }

}
