package com.jhansi.healthcare.repository;

import com.jhansi.healthcare.entity.Appointment;
import com.jhansi.healthcare.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByDoctorId(Long doctorId);

    // Prevents double-booking: is there already a non-cancelled appointment for this doctor at this time?
    boolean existsByDoctorIdAndAppointmentTimeAndStatusNot(Long doctorId,
                                                           LocalDateTime appointmentTime,
                                                           AppointmentStatus status);

    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
}
