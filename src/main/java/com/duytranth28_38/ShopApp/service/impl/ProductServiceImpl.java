package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.request.product.ProductBaseRequest;
import com.duytranth28_38.ShopApp.dto.request.product.ProductCreationRequest;
import com.duytranth28_38.ShopApp.dto.request.product.ProductUpdatedRequest;
import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import com.duytranth28_38.ShopApp.dto.response.file.FileResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductCreationResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductResponse;
import com.duytranth28_38.ShopApp.dto.response.product.ProductUpdatedResponse;
import com.duytranth28_38.ShopApp.entity.BrandEntity;
import com.duytranth28_38.ShopApp.entity.CategoryEntity;
import com.duytranth28_38.ShopApp.entity.ProductEntity;
import com.duytranth28_38.ShopApp.enums.OwnerType;
import com.duytranth28_38.ShopApp.enums.Status;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.ProductMapper;
import com.duytranth28_38.ShopApp.repository.BrandRepository;
import com.duytranth28_38.ShopApp.repository.CategoryRepository;
import com.duytranth28_38.ShopApp.repository.ProductRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IFileManagementService;
import com.duytranth28_38.ShopApp.service.interfaces.IProductService;
import com.duytranth28_38.ShopApp.utils.DeleteImgUrlUtil;
import com.duytranth28_38.ShopApp.utils.FileParamUtil;
import com.duytranth28_38.ShopApp.utils.PageUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductServiceImpl implements IProductService {

    ProductRepository productRepository;
    ProductMapper productMapper;

    CategoryRepository categoryRepository;
    BrandRepository brandRepository;

    DeleteImgUrlUtil deleteImgUrlUtil;

    IFileManagementService fileManagementService;

    PageUtils pageUtils;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductCreationResponse creatProduct(MultipartFile[] images, ProductCreationRequest request)
            throws IOException {

        ProductEntity product = productMapper.toProductEntityCreation(request);
        setCategoryAndBrand(product,request);
        productRepository.save(product);

        List<String> urlImages = saveImages(images,product);
        product.setImages(toUrlString(urlImages)); //save ảnh entity on product
        productRepository.save(product);

        ProductCreationResponse response = productMapper.toProductCreationResponse(product);
        response.setImages(urlImages);
        return response;
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse getProductById(Long id) {
        var product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductResponse response = productMapper.toProductResponse(product);
        response.setImages(toUrlList(product.getImages()));
        return response;
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductResponse> getAllProducts() {

        List<ProductEntity> products = productRepository.findAllByDeletedAtIsNull();
        if (products.isEmpty()) throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);

        return products.stream()
                .map(product -> {
                    ProductResponse response = productMapper.toProductResponse(product);
                    response.setImages(toUrlList(product.getImages()));
                    return response;
                })
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductUpdatedResponse updateProduct(Long id, MultipartFile[] images, ProductUpdatedRequest request)
            throws IOException {
        var product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        productMapper.updateProductFromRequest(request, product); //set filed update
        setCategoryAndBrand(product,request);

        List<String> urlImages = new ArrayList<>();
        if (images != null && images.length > 0) { //nếu có ảnh mới thì xóa ảnh cũ
            deleteImageProduct(product);
            //set ảnh mới
            urlImages = saveImages(images,product);
            product.setImages(toUrlString(urlImages));
        } else {
            urlImages = toUrlList(product.getImages());
        }

        productRepository.save(product);

        ProductUpdatedResponse response = productMapper.toProductUpdatedResponse(product);
        response.setImages(urlImages);
        return response;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteProductById(Long id) {
        var product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        deleteImageProduct(product);
        product.setDeletedAt(LocalDateTime.now());
        productRepository.save(product);

    }

    @Override
    public PageResponse<ProductResponse> getProductsActive(int page, int size) {

        Sort sort = Sort.by("createdTime").descending(); // sản phẩm mới nhất
        Pageable pageable = PageRequest.of(page - 1, size, sort); // bắt đầu từ 0
        var pageData = productRepository.findAllByStatusAndDeletedAtIsNull(Status.ACTIVE.name(), pageable);

        return PageResponse.<ProductResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.getContent().stream()
                        .map(product -> {
                            var res = productMapper.toProductResponse(product);
                            res.setImages(toUrlList(product.getImages()));
                            return res;
                        })
                        .toList())
                .build();
    }

    @Override
    public PageResponse<ProductResponse> getProductsByCategory(Long category, int page, int size) {

        var cate = categoryRepository.findByIdAndDeletedAtIsNull(category)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        Sort sort = Sort.by("createdTime").descending();
        Pageable pageable = PageRequest.of(page -1, size, sort);
        var pageData = productRepository.findAllByCategoryAndStatusAndDeletedAtIsNull(cate,Status.ACTIVE.name(),pageable);

        return PageResponse.<ProductResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.getContent().stream()
                        .map(product -> {
                            var res = productMapper.toProductResponse(product);
                            res.setImages(toUrlList(product.getImages()));
                            return res;
                        })
                        .toList())
                .build();
    }

    @Override
    public ProductResponse getProductActiveById(Long id) {
        var product = productRepository.findByIdAndStatusAndDeletedAtIsNull(id,Status.ACTIVE.name())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductResponse response = productMapper.toProductResponse(product);
        response.setImages(toUrlList(product.getImages()));
        return response;
    }

    private List<String> saveImages(MultipartFile[] images, ProductEntity product) throws IOException {
        List<String> urlImages = new ArrayList<>();
        if (images != null && images.length > 0) {
            List<Map<String, String>> metadataList = new ArrayList<>();

            for (int i = 0; i < images.length; i++) {
                Map<String, String> fileParams = FileParamUtil.getInstance().buildParams(
                        product.getId(),
                        OwnerType.PRODUCT_IMAGE,
                        i == 0,
                        i,
                        "ảnh " + product.getName() + " " + i
                );
                metadataList.add(fileParams);
            }
            List<FileResponse> fileResponses = fileManagementService.uploadMultipleFiles(images,metadataList);
            urlImages = fileResponses.stream()
                    .map(FileResponse::getUrl)
                    .toList();
        }
        return urlImages;
    }

    private String toUrlString(List<String> url) {
        return url.stream()
                .collect(Collectors.joining("_"));
    }

    private List<String> toUrlList(String url) {
        return Arrays.asList(url.split("_"));
    }

    private void setCategoryAndBrand(ProductEntity product , ProductBaseRequest request) {
        if (request.getCategoryId() != null) {
            CategoryEntity category = categoryRepository.findByIdAndDeletedAtIsNull(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
            product.setCategory(category);
        }
        if (request.getBrandId() != null) {
            BrandEntity brand = brandRepository.findByIdAndDeletedAtIsNull(request.getBrandId())
                    .orElseThrow(() -> new AppException(ErrorCode.BRAND_NOT_FOUND));
            product.setBrand(brand);
        }

    }

    private void deleteImageProduct(ProductEntity product) {
        String productImgs = product.getImages();
        if (productImgs != null && !productImgs.isEmpty()) {
            String[] files = productImgs.split("_");
            for (String file : files) {
                deleteImgUrlUtil.deleteUrl(file);
            }
        }
    }
}
