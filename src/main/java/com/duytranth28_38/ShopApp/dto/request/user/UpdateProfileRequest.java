package com.duytranth28_38.ShopApp.dto.request.user;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateProfileRequest {
    String phone;
    String firstName;
    String lastName;
    Date dob;
    String address;
}
