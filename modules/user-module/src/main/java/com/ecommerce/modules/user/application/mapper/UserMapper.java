package com.ecommerce.modules.user.application.mapper;

import com.ecommerce.modules.user.application.dto.UserDto;
import com.ecommerce.modules.user.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "email", expression = "java(user.getEmail().value())")
    @Mapping(target = "phoneNumber", expression = "java(user.getPhoneNumber() != null ? user.getPhoneNumber().format() : null)")
    @Mapping(target = "createdAt", ignore = true)
    UserDto toDto(User user);
}
