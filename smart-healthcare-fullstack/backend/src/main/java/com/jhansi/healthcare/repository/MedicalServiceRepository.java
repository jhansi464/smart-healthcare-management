package com.jhansi.healthcare.repository;

import com.jhansi.healthcare.entity.MedicalService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalServiceRepository extends JpaRepository<MedicalService, Long> {

    List<MedicalService> findByHospitalId(Long hospitalId);
}
