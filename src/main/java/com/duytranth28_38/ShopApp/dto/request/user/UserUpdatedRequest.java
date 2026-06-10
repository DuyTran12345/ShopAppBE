package com.duytranth28_38.ShopApp.dto.request.user;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdatedRequest {
    String email;
    String phone;
    String firstName;
    String lastName;
    String avatar;
    Date dob;
    String address;
    Set<String> roles;
}
