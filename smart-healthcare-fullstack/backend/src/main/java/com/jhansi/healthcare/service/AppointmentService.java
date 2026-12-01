package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.AppointmentRequest;
import com.jhansi.healthcare.dto.AppointmentResponse;
import com.jhansi.healthcare.entity.Appointment;
import com.jhansi.healthcare.entity.Doctor;
import com.jhansi.healthcare.entity.Patient;
import com.jhansi.healthcare.enums.AppointmentStatus;
import com.jhansi.healthcare.enums.Role;
import com.jhansi.healthcare.exception.BadRequestException;
import com.jhansi.healthcare.exception.ConflictException;
import com.jhansi.healthcare.exception.ResourceNotFoundException;
import com.jhansi.healthcare.repository.AppointmentRepository;
import com.jhansi.healthcare.repository.DoctorRepository;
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
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final CurrentUser currentUser;

    /**
     * Book an appointment. A patient can only book for themselves.
     * Business rule: a doctor cannot have two active appointments at the same time.
     */
    public AppointmentResponse create(AppointmentRequest request) {
        if (currentUser.role() == Role.ROLE_PATIENT && !currentUser.ownsPatient(request.patientId())) {
            throw new AccessDeniedException("You can only book appointments for yourself");
        }

        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + request.patientId()));
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + request.doctorId()));

        boolean slotTaken = appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                request.doctorId(), request.appointmentTime(), AppointmentStatus.CANCELLED);
        if (slotTaken) {
            throw new ConflictException("Doctor already has an appointment at " + request.appointmentTime());
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(request.appointmentTime());
        appointment.setReason(request.reason());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        return toResponse(appointmentRepository.save(appointment));
    }

    /** Admin only (enforced in SecurityConfig). */
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAll() {
        return appointmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        Appointment appointment = findOrThrow(id);
        if (!canView(appointment)) {
            throw new AccessDeniedException("You cannot view this appointment");
        }
        return toResponse(appointment);
    }

    /** Appointments of whoever is logged in: a patient's own, a doctor's own, or everything for admin. */
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMine() {
        Role role = currentUser.role();
        List<Appointment> list;
        if (role == Role.ROLE_PATIENT) {
            Long patientId = currentUser.patientId()
                    .orElseThrow(() -> new BadRequestException("No patient profile linked to this account"));
            list = appointmentRepository.findByPatientId(patientId);
        } else if (role == Role.ROLE_DOCTOR) {
            Long doctorId = currentUser.doctorId()
                    .orElseThrow(() -> new BadRequestException("No doctor profile linked to this account"));
            list = appointmentRepository.findByDoctorId(doctorId);
        } else {
            list = appointmentRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    /**
     * Admin: any patient. Patient: only themselves.
     * Doctor: only the appointments that are with that doctor.
     */
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getByPatient(Long patientId) {
        Role role = currentUser.role();
        if (role == Role.ROLE_PATIENT && !currentUser.ownsPatient(patientId)) {
            throw new AccessDeniedException("You can only view your own appointments");
        }

        List<Appointment> list = appointmentRepository.findByPatientId(patientId);
        if (role == Role.ROLE_DOCTOR) {
            Long myDoctorId = currentUser.doctorId().orElse(-1L);
            list = list.stream().filter(a -> a.getDoctor().getId().equals(myDoctorId)).toList();
        }
        return list.stream().map(this::toResponse).toList();
    }

    /** Admin: any doctor. Doctor: only themselves. Patients are not allowed. */
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getByDoctor(Long doctorId) {
        Role role = currentUser.role();
        if (role == Role.ROLE_PATIENT) {
            throw new AccessDeniedException("Patients cannot view a doctor's appointment list");
        }
        if (role == Role.ROLE_DOCTOR && !currentUser.ownsDoctor(doctorId)) {
            throw new AccessDeniedException("You can only view your own appointments");
        }
        return appointmentRepository.findByDoctorId(doctorId).stream().map(this::toResponse).toList();
    }

    /**
     * Admin: any change. Doctor: only on their own appointments. Patient: only cancel their own.
     * Finished (completed or cancelled) appointments cannot be changed again.
     */
    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus) {
        Appointment appointment = findOrThrow(id);

        Role role = currentUser.role();
        if (role == Role.ROLE_DOCTOR && !currentUser.ownsDoctor(appointment.getDoctor().getId())) {
            throw new AccessDeniedException("You can only update your own appointments");
        }
        if (role == Role.ROLE_PATIENT) {
            if (!currentUser.ownsPatient(appointment.getPatient().getId())) {
                throw new AccessDeniedException("You can only update your own appointments");
            }
            if (newStatus != AppointmentStatus.CANCELLED) {
                throw new AccessDeniedException("Patients can only cancel an appointment");
            }
        }

        AppointmentStatus current = appointment.getStatus();
        if (current == AppointmentStatus.CANCELLED || current == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("A " + current + " appointment cannot be changed");
        }
        appointment.setStatus(newStatus);
        return toResponse(appointmentRepository.save(appointment));
    }

    /** Admin only (enforced in SecurityConfig). */
    public void delete(Long id) {
        Appointment appointment = findOrThrow(id);
        appointmentRepository.delete(appointment);
    }

    private boolean canView(Appointment appointment) {
        Role role = currentUser.role();
        if (role == Role.ROLE_ADMIN) {
            return true;
        }
        if (role == Role.ROLE_DOCTOR) {
            return currentUser.ownsDoctor(appointment.getDoctor().getId());
        }
        return currentUser.ownsPatient(appointment.getPatient().getId());
    }

    private Appointment findOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
    }

    private AppointmentResponse toResponse(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getPatient().getId(),
                a.getPatient().getName(),
                a.getDoctor().getId(),
                a.getDoctor().getName(),
                a.getAppointmentTime(),
                a.getReason(),
                a.getStatus()
        );
    }
}
