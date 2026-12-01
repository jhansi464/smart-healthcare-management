package com.jhansi.healthcare.controller;

import com.jhansi.healthcare.dto.AccountRequest;
import com.jhansi.healthcare.dto.AccountResponse;
import com.jhansi.healthcare.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // Creates a login for an existing doctor record. Admin only (see SecurityConfig).
    @PostMapping("/doctors/{doctorId}/account")
    public ResponseEntity<AccountResponse> createDoctorAccount(@PathVariable Long doctorId,
                                                               @Valid @RequestBody AccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createDoctorAccount(doctorId, request));
    }
}
