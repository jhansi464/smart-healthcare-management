package com.jhansi.healthcare.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record PatientRequest(
        @NotBlank(message = "Patient name is required") String name,
        @Min(value = 0, message = "Age cannot be negative") @Max(value = 150, message = "Age is not valid") int age,
        String gender,
        String phone,
        String address
) {
}
