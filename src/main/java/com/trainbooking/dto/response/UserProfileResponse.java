package com.trainbooking.dto.response;

import com.trainbooking.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserProfileResponse {

    private final Long id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final Role role;
}