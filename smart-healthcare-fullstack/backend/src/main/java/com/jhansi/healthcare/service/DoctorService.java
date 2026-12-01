package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.DoctorRequest;
import com.jhansi.healthcare.dto.DoctorResponse;
import com.jhansi.healthcare.entity.Doctor;
import com.jhansi.healthcare.entity.Hospital;
import com.jhansi.healthcare.exception.ResourceNotFoundException;
import com.jhansi.healthcare.repository.DoctorRepository;
import com.jhansi.healthcare.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final HospitalRepository hospitalRepository;

    public DoctorResponse create(DoctorRequest request) {
        Doctor doctor = new Doctor();
        apply(doctor, request);
        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> getAll(String specialization, Long hospitalId) {
        boolean hasSpec = specialization != null && !specialization.isBlank();

        List<Doctor> doctors;
        if (hospitalId != null) {
            doctors = doctorRepository.findByHospitalId(hospitalId);
            if (hasSpec) {
                doctors = doctors.stream()
                        .filter(d -> d.getSpecialization().equalsIgnoreCase(specialization))
                        .toList();
            }
        } else if (hasSpec) {
            doctors = doctorRepository.findBySpecializationIgnoreCase(specialization);
        } else {
            doctors = doctorRepository.findAll();
        }
        return doctors.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public DoctorResponse update(Long id, DoctorRequest request) {
        Doctor doctor = findOrThrow(id);
        apply(doctor, request);
        return toResponse(doctorRepository.save(doctor));
    }

    public void delete(Long id) {
        Doctor doctor = findOrThrow(id);
        doctorRepository.delete(doctor);
        doctorRepository.flush();
    }

    private Doctor findOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
    }

    private void apply(Doctor doctor, DoctorRequest request) {
        Hospital hospital = hospitalRepository.findById(request.hospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found with id " + request.hospitalId()));
        doctor.setName(request.name());
        doctor.setSpecialization(request.specialization());
        doctor.setPhone(request.phone());
        doctor.setHospital(hospital);
    }

    private DoctorResponse toResponse(Doctor d) {
        Hospital h = d.getHospital();
        return new DoctorResponse(
                d.getId(),
                d.getName(),
                d.getSpecialization(),
                d.getPhone(),
                h != null ? h.getId() : null,
                h != null ? h.getName() : null
        );
    }
}
