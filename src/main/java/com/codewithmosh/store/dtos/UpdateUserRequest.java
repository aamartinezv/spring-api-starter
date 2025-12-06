package com.codewithmosh.store.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

//Dto for creating users
@AllArgsConstructor
@Getter
public class UpdateUserRequest {
    private String name;
    private String email;
}
