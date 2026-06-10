package com.duytranth28_38.ShopApp.dto.response.banner;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BannerResponse {
    String id;
    String imgUrl;
    String linkUrl;
    Date startDate;
    Date endDate;
    Integer displayOrder;

    LocalDateTime createdTime;
}
