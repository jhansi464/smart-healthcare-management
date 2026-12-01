package com.jhansi.healthcare.repository;

import com.jhansi.healthcare.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findBySpecializationIgnoreCase(String specialization);

    List<Doctor> findByHospitalId(Long hospitalId);

    Optional<Doctor> findByUserId(Long userId);
}
