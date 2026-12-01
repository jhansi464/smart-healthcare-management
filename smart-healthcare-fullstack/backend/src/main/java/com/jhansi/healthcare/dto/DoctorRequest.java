package com.jhansi.healthcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DoctorRequest(
        @NotBlank(message = "Doctor name is required") String name,
        @NotBlank(message = "Specialization is required") String specialization,
        String phone,
        @NotNull(message = "hospitalId is required") Long hospitalId
) {
}
