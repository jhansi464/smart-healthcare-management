package com.jhansi.healthcare.dto;

public record PatientResponse(Long id, String name, int age, String gender, String phone, String address) {
}
