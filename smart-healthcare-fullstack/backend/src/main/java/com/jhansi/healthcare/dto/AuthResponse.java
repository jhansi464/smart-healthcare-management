package com.jhansi.healthcare.dto;

public record AuthResponse(String token, String tokenType, String username, String role) {
}
