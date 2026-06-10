package com.duytranth28_38.ShopApp.utils;

import com.duytranth28_38.ShopApp.dto.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class PageUtils {
    public <E, R>PageResponse<R> toPageResponse(Page<E> pageData, Function<E, R> mapper) {
        return PageResponse.<R>builder()
                .currentPage(pageData.getNumber() + 1)
                .pageSize(pageData.getSize())
                .totalPage(pageData.getTotalPages())
                .totalElement(pageData.getTotalElements())
                .data(pageData.getContent().stream().map(mapper).toList())
                .build();
    }
}
