package com.codewithmosh.store.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UserDto {
    private Long id;
    private String name;
    private String email;
}

/*
    @JsonIgnore                 //id field will no longer be included inside the JSON Response
    private Long id;

    @JsonProperty("user_id")    //Rename the field inside the JSON Response
    private Long id;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String phoneNumber; //User doesn't have phoneNumber field, it will be null inside the JSON Response
                                //We use JsonInclude to prevent a non-null value

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
*/