package com.codewithmosh.store.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ChangePasswordRequest {
    @NotBlank(message = "Old Password is required")
    private String oldPassword;

    @NotBlank(message = "New Password is required")
    @Size(min = 6, max = 25, message = "Password must be between 6 and 255 characters long")
    private String newPassword;

    @NotBlank(message = "Confirm Password is required")
    @Size(min = 6, max = 25, message = "Password must be between 6 and 255 characters long")
    private String confirmPassword;
}
