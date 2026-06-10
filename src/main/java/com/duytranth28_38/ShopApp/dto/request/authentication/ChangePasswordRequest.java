package com.duytranth28_38.ShopApp.dto.request.authentication;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangePasswordRequest {
    String passwordOld;
    String passwordNew;
    String rePasswordNew;
}
