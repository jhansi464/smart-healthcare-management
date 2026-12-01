package com.jhansi.healthcare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Used by an admin to create a login account for a doctor. */
public record AccountRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 30, message = "Username must be 3 to 30 characters") String username,
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid") String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String password
) {
}
