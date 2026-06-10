package com.duytranth28_38.ShopApp.dto.response.user;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponseReview {
    Long id;
    String username;
    String firstName;
    String lastName;
    String avatar;
}
