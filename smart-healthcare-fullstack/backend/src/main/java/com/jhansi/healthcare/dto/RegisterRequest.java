package com.jhansi.healthcare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Public self-registration. Always creates a PATIENT account (doctors and admins are created by an admin). */
public record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 30, message = "Username must be 3 to 30 characters") String username,
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid") String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String password,
        @NotBlank(message = "Full name is required") String fullName,
        @Min(value = 0, message = "Age cannot be negative") @Max(value = 150, message = "Age is not valid") int age,
        String gender,
        String phone,
        String address
) {
}
