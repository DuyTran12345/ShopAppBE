package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.category.CategoryCreationRequest;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryResponse;
import com.duytranth28_38.ShopApp.dto.response.category.CategoryUpdateResponse;
import com.duytranth28_38.ShopApp.entity.CategoryEntity;
import com.duytranth28_38.ShopApp.enums.OwnerType;
import com.duytranth28_38.ShopApp.enums.Status;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.CategoryMapper;
import com.duytranth28_38.ShopApp.repository.CategoryRepository;
import com.duytranth28_38.ShopApp.service.interfaces.ICategoryService;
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
public class CategoryServiceImpl implements ICategoryService {

    CategoryRepository categoryRepository;
    IFileManagementService fileManagementService;
    CategoryMapper categoryMapper;
    DeleteImgUrlUtil deleteImgCategory;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryCreationResponse createCategory(Map<String, String> params, MultipartFile img) throws IOException {

        CategoryCreationRequest request = CategoryCreationRequest.builder()
                .name(params.get("name"))
                .description(params.get("description"))
                .img(img)
                .altText(params.get("altText"))
                .build();
        CategoryEntity categoryEntity = CategoryEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(Status.ACTIVE.name())
                .build();
        categoryRepository.save(categoryEntity);

        Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                categoryEntity.getId(),
                OwnerType.CATEGORY_IMAGE,
                request.getIsPrimary(),
                request.getDisplayOrder(),
                request.getAltText()
        );

        var file = fileManagementService.uploadFile(request.getImg(),fileParams);

        categoryEntity.setImg(file.getUrl());

        return categoryMapper.toCategoryCreationResponse(categoryRepository.save(categoryEntity));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse getCategoryById(Long id) {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        return categoryMapper.toCategoryResponse(category);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<CategoryResponse> geAllCategory() {
        List<CategoryEntity> category = categoryRepository.findAll();
        if (category.isEmpty()) throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);

        return category.stream()
                .map(categoryMapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryUpdateResponse updateCategory(Long id, MultipartFile img, Map<String, String> params)
            throws IOException {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        category.setName(params.get("name"));
        category.setDescription(params.get("description"));
        category.setStatus(params.get("status"));
        if (img != null && !img.isEmpty()) {
            if (category.getImg() != null) {
                deleteImgCategory.deleteUrl(category.getImg());
            }

            Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                    category.getId(),
                    OwnerType.CATEGORY_IMAGE,
                    false,
                    0,
                    params.get("altText")
            );
            var newFile = fileManagementService.uploadFile(img, fileParams);
            category.setImg(newFile.getUrl());
        }

        return categoryMapper.toCategoryUpdateResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCategory(Long id) {
        var category = categoryRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        if (category.getImg() != null) {
            deleteImgCategory.deleteUrl(category.getImg());
        }
        category.setDeletedAt(LocalDateTime.now());
        categoryRepository.save(category);
    }

    @Override
    public List<CategoryResponse> getAllCategoryActive() {
        List<CategoryEntity> category = categoryRepository.findAllByStatusAndDeletedAtIsNull(Status.ACTIVE.name());
        if (category.isEmpty()) throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);

        return category.stream()
                .map(categoryMapper::toCategoryResponse)
                .toList();
    }

    @Override
    public CategoryResponse getCategoryActiveById(Long id) {
        var category = categoryRepository.findByIdAndStatusAndDeletedAtIsNull(id,Status.ACTIVE.name())
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        return categoryMapper.toCategoryResponse(category);
    }
}
