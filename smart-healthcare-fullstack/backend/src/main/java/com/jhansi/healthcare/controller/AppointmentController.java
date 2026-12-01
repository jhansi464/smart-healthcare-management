package com.jhansi.healthcare.controller;

import com.jhansi.healthcare.dto.AppointmentRequest;
import com.jhansi.healthcare.dto.AppointmentResponse;
import com.jhansi.healthcare.enums.AppointmentStatus;
import com.jhansi.healthcare.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.create(request));
    }

    // All appointments: admin only
    @GetMapping
    public List<AppointmentResponse> getAll() {
        return appointmentService.getAll();
    }

    // Appointments of the logged-in user (patient or doctor)
    @GetMapping("/my")
    public List<AppointmentResponse> getMine() {
        return appointmentService.getMine();
    }

    @GetMapping("/{id}")
    public AppointmentResponse getById(@PathVariable Long id) {
        return appointmentService.getById(id);
    }

    @GetMapping("/patient/{patientId}")
    public List<AppointmentResponse> getByPatient(@PathVariable Long patientId) {
        return appointmentService.getByPatient(patientId);
    }

    @GetMapping("/doctor/{doctorId}")
    public List<AppointmentResponse> getByDoctor(@PathVariable Long doctorId) {
        return appointmentService.getByDoctor(doctorId);
    }

    // Example: PATCH /api/appointments/1/status?status=COMPLETED
    @PatchMapping("/{id}/status")
    public AppointmentResponse updateStatus(@PathVariable Long id, @RequestParam AppointmentStatus status) {
        return appointmentService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
