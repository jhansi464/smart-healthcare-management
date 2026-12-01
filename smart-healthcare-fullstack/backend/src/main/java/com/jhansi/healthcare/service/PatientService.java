package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.PatientRequest;
import com.jhansi.healthcare.dto.PatientResponse;
import com.jhansi.healthcare.entity.Patient;
import com.jhansi.healthcare.enums.Role;
import com.jhansi.healthcare.exception.ResourceNotFoundException;
import com.jhansi.healthcare.repository.PatientRepository;
import com.jhansi.healthcare.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final CurrentUser currentUser;

    public PatientResponse create(PatientRequest request) {
        Patient patient = new Patient();
        apply(patient, request);
        return toResponse(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> getAll() {
        return patientRepository.findAll().stream().map(this::toResponse).toList();
    }

    /** Admin and doctors can view any patient. A patient can only view their own profile. */
    @Transactional(readOnly = true)
    public PatientResponse getById(Long id) {
        if (currentUser.role() == Role.ROLE_PATIENT && !currentUser.ownsPatient(id)) {
            throw new AccessDeniedException("You can only view your own profile");
        }
        return toResponse(findOrThrow(id));
    }

    /** Admin can update any patient. A patient can only update their own profile. */
    public PatientResponse update(Long id, PatientRequest request) {
        Role role = currentUser.role();
        boolean allowed = role == Role.ROLE_ADMIN || (role == Role.ROLE_PATIENT && currentUser.ownsPatient(id));
        if (!allowed) {
            throw new AccessDeniedException("You can only update your own profile");
        }
        Patient patient = findOrThrow(id);
        apply(patient, request);
        return toResponse(patientRepository.save(patient));
    }

    public void delete(Long id) {
        Patient patient = findOrThrow(id);
        patientRepository.delete(patient);
        patientRepository.flush();
    }

    private Patient findOrThrow(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }

    private void apply(Patient patient, PatientRequest request) {
        patient.setName(request.name());
        patient.setAge(request.age());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setAddress(request.address());
    }

    private PatientResponse toResponse(Patient p) {
        return new PatientResponse(p.getId(), p.getName(), p.getAge(), p.getGender(), p.getPhone(), p.getAddress());
    }
}
