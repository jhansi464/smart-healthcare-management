package com.jhansi.healthcare.dto;

public record DoctorResponse(
        Long id,
        String name,
        String specialization,
        String phone,
        Long hospitalId,
        String hospitalName
) {
}
