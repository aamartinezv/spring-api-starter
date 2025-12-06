package com.codewithmosh.store.mappers;

import com.codewithmosh.store.dtos.RegisterUserRequest;
import com.codewithmosh.store.dtos.UpdateUserRequest;
import com.codewithmosh.store.dtos.UserDto;
import com.codewithmosh.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(RegisterUserRequest request);
    void updateUser(UpdateUserRequest request, @MappingTarget User user);
}

/*
  @MappingTarget tells MapStruct: “don’t create a new entity, update this existing one.”
  When updating a user, if the request does not include the email,
  its value in the DTO will be null. Without using IGNORE, mapping this DTO
  onto the entity fetched from the database 'user' would overwrite the existing email with null.
  Using NullValuePropertyMappingStrategy.IGNORE allows updating the name,
  the email, or both safely, without affecting fields not included in the request.
*/
/*
Instead of writing inside the controller:
new UserDto(user.getId(), user.getName(), user.getEmail()); before returning the dto object
It will be done automatically, see spring-api-starter\target\generated-sources\annotations\com\codewithmosh\store\mappers\UserMapperImpl.java

@Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
In case we have createdAt UserDto but not inside the User entity and we want to give it a value
*/