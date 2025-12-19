package com.codewithmosh.store.users;

import lombok.AllArgsConstructor;
import lombok.Getter;

//Dto for creating users
@AllArgsConstructor
@Getter
public class UpdateUserRequest {
    private String name;
    private String email;
}
