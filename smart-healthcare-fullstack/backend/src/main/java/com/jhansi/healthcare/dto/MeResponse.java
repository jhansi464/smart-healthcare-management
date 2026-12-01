package com.jhansi.healthcare.dto;

public record MeResponse(Long userId, String username, String email, String role, Long patientId, Long doctorId) {
}
