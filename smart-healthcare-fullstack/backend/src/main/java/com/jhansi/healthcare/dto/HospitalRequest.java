package com.jhansi.healthcare.dto;

import jakarta.validation.constraints.NotBlank;

public record HospitalRequest(
        @NotBlank(message = "Hospital name is required") String name,
        String address,
        String city,
        String phone
) {
}
