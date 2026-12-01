package com.jhansi.healthcare.controller;

import com.jhansi.healthcare.dto.MedicalServiceRequest;
import com.jhansi.healthcare.dto.MedicalServiceResponse;
import com.jhansi.healthcare.service.MedicalServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-services")
@RequiredArgsConstructor
public class MedicalServiceController {

    private final MedicalServiceService medicalServiceService;

    @PostMapping
    public ResponseEntity<MedicalServiceResponse> create(@Valid @RequestBody MedicalServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicalServiceService.create(request));
    }

    @GetMapping
    public List<MedicalServiceResponse> getAll(@RequestParam(required = false) Long hospitalId) {
        return medicalServiceService.getAll(hospitalId);
    }

    @GetMapping("/{id}")
    public MedicalServiceResponse getById(@PathVariable Long id) {
        return medicalServiceService.getById(id);
    }

    @PutMapping("/{id}")
    public MedicalServiceResponse update(@PathVariable Long id, @Valid @RequestBody MedicalServiceRequest request) {
        return medicalServiceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        medicalServiceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
