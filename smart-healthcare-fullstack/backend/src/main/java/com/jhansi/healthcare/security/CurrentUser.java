package com.jhansi.healthcare.security;

import com.jhansi.healthcare.entity.Doctor;
import com.jhansi.healthcare.entity.Patient;
import com.jhansi.healthcare.entity.User;
import com.jhansi.healthcare.enums.Role;
import com.jhansi.healthcare.repository.DoctorRepository;
import com.jhansi.healthcare.repository.PatientRepository;
import com.jhansi.healthcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Helper to find out who is logged in for the current request. Used for ownership checks. */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public User user() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Not logged in");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    public Role role() {
        return user().getRole();
    }

    public Optional<Long> patientId() {
        return patientRepository.findByUserId(user().getId()).map(Patient::getId);
    }

    public Optional<Long> doctorId() {
        return doctorRepository.findByUserId(user().getId()).map(Doctor::getId);
    }

    public boolean ownsPatient(Long patientId) {
        return patientId().map(id -> id.equals(patientId)).orElse(false);
    }

    public boolean ownsDoctor(Long doctorId) {
        return doctorId().map(id -> id.equals(doctorId)).orElse(false);
    }
}
