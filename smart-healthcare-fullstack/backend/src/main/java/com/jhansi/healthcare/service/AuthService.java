package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.AuthResponse;
import com.jhansi.healthcare.dto.LoginRequest;
import com.jhansi.healthcare.dto.RegisterRequest;
import com.jhansi.healthcare.entity.Patient;
import com.jhansi.healthcare.entity.User;
import com.jhansi.healthcare.enums.Role;
import com.jhansi.healthcare.exception.ConflictException;
import com.jhansi.healthcare.repository.PatientRepository;
import com.jhansi.healthcare.repository.UserRepository;
import com.jhansi.healthcare.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /** Registers a new PATIENT: creates the login account and the patient profile, then logs them in. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));   // never store plain passwords
        user.setRole(Role.ROLE_PATIENT);
        userRepository.save(user);

        Patient patient = new Patient();
        patient.setName(request.fullName());
        patient.setAge(request.age());
        patient.setGender(request.gender());
        patient.setPhone(request.phone());
        patient.setAddress(request.address());
        patient.setUser(user);
        patientRepository.save(patient);

        return buildResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        // Throws BadCredentialsException (-> 401) if the username or password is wrong
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }
}
