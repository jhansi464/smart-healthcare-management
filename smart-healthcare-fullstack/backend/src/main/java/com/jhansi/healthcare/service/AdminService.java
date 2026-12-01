package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.AccountRequest;
import com.jhansi.healthcare.dto.AccountResponse;
import com.jhansi.healthcare.entity.Doctor;
import com.jhansi.healthcare.entity.User;
import com.jhansi.healthcare.enums.Role;
import com.jhansi.healthcare.exception.ConflictException;
import com.jhansi.healthcare.exception.ResourceNotFoundException;
import com.jhansi.healthcare.repository.DoctorRepository;
import com.jhansi.healthcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    /** Creates a DOCTOR login and links it to an existing doctor record. */
    public AccountResponse createDoctorAccount(Long doctorId, AccountRequest request) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + doctorId));

        if (doctor.getUser() != null) {
            throw new ConflictException("This doctor already has a login account");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_DOCTOR);
        userRepository.save(user);

        doctor.setUser(user);
        doctorRepository.save(doctor);

        return new AccountResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }
}
