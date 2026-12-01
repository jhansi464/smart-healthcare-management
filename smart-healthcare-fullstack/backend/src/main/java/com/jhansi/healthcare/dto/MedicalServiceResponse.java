package com.jhansi.healthcare.dto;

import java.math.BigDecimal;

public record MedicalServiceResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Long hospitalId,
        String hospitalName
) {
}
