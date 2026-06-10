package com.duytranth28_38.ShopApp.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PageResponse<T> {
    int currentPage;
    int totalPage;
    int pageSize; //số phần tử trên mỗi trang
    long totalElement;

    @Builder.Default
    List<T> data = Collections.emptyList();
}
