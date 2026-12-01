package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.HospitalRequest;
import com.jhansi.healthcare.dto.HospitalResponse;
import com.jhansi.healthcare.entity.Hospital;
import com.jhansi.healthcare.exception.ResourceNotFoundException;
import com.jhansi.healthcare.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    public HospitalResponse create(HospitalRequest request) {
        Hospital hospital = new Hospital();
        apply(hospital, request);
        return toResponse(hospitalRepository.save(hospital));
    }

    @Transactional(readOnly = true)
    public List<HospitalResponse> getAll(String city) {
        List<Hospital> hospitals = (city == null || city.isBlank())
                ? hospitalRepository.findAll()
                : hospitalRepository.findByCityIgnoreCase(city);
        return hospitals.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public HospitalResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public HospitalResponse update(Long id, HospitalRequest request) {
        Hospital hospital = findOrThrow(id);
        apply(hospital, request);
        return toResponse(hospitalRepository.save(hospital));
    }

    public void delete(Long id) {
        Hospital hospital = findOrThrow(id);
        hospitalRepository.delete(hospital);
        hospitalRepository.flush(); // surfaces foreign-key errors here so they become a clean 409
    }

    private Hospital findOrThrow(Long id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found with id " + id));
    }

    private void apply(Hospital hospital, HospitalRequest request) {
        hospital.setName(request.name());
        hospital.setAddress(request.address());
        hospital.setCity(request.city());
        hospital.setPhone(request.phone());
    }

    private HospitalResponse toResponse(Hospital h) {
        return new HospitalResponse(h.getId(), h.getName(), h.getAddress(), h.getCity(), h.getPhone());
    }
}
