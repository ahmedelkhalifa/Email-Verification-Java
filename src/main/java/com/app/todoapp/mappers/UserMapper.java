package com.app.todoapp.mappers;

import com.app.todoapp.dtos.RegisterRequest;
import com.app.todoapp.dtos.RegisterResponse;
import com.app.todoapp.models.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    RegisterResponse toRegisterResponse(User user);

    @Mapping(target = "username", source = "username")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "password", source = "password")
    User toEntity(RegisterRequest registerRequest);
}
