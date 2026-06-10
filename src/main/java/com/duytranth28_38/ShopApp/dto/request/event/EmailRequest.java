package com.duytranth28_38.ShopApp.dto.request.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailRequest {
    String from;
    String to;
    String subject;
    String html;
}
