package com.jhansi.healthcare.controller;

import com.jhansi.healthcare.dto.MeResponse;
import com.jhansi.healthcare.entity.User;
import com.jhansi.healthcare.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final CurrentUser currentUser;

    /** Who am I? Useful for a frontend to know the logged-in user's role and profile ids. */
    @GetMapping
    public MeResponse me() {
        User user = currentUser.user();
        return new MeResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                currentUser.patientId().orElse(null),
                currentUser.doctorId().orElse(null)
        );
    }
}
