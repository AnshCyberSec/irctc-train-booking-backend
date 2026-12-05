package com.trainbooking.mapper;

import com.trainbooking.dto.response.UserProfileResponse;
import com.trainbooking.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserProfileResponse toProfileResponse(User user);
}
