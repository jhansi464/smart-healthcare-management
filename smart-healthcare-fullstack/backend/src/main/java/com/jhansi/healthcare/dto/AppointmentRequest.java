package com.jhansi.healthcare.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotNull(message = "patientId is required") Long patientId,
        @NotNull(message = "doctorId is required") Long doctorId,
        @NotNull(message = "appointmentTime is required") @Future(message = "Appointment time must be in the future") LocalDateTime appointmentTime,
        String reason
) {
}
