package com.jhansi.healthcare.service;

import com.jhansi.healthcare.dto.MedicalServiceRequest;
import com.jhansi.healthcare.dto.MedicalServiceResponse;
import com.jhansi.healthcare.entity.Hospital;
import com.jhansi.healthcare.entity.MedicalService;
import com.jhansi.healthcare.exception.ResourceNotFoundException;
import com.jhansi.healthcare.repository.HospitalRepository;
import com.jhansi.healthcare.repository.MedicalServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicalServiceService {

    private final MedicalServiceRepository medicalServiceRepository;
    private final HospitalRepository hospitalRepository;

    public MedicalServiceResponse create(MedicalServiceRequest request) {
        MedicalService service = new MedicalService();
        apply(service, request);
        return toResponse(medicalServiceRepository.save(service));
    }

    @Transactional(readOnly = true)
    public List<MedicalServiceResponse> getAll(Long hospitalId) {
        List<MedicalService> services = hospitalId != null
                ? medicalServiceRepository.findByHospitalId(hospitalId)
                : medicalServiceRepository.findAll();
        return services.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MedicalServiceResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public MedicalServiceResponse update(Long id, MedicalServiceRequest request) {
        MedicalService service = findOrThrow(id);
        apply(service, request);
        return toResponse(medicalServiceRepository.save(service));
    }

    public void delete(Long id) {
        MedicalService service = findOrThrow(id);
        medicalServiceRepository.delete(service);
        medicalServiceRepository.flush();
    }

    private MedicalService findOrThrow(Long id) {
        return medicalServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical service not found with id " + id));
    }

    private void apply(MedicalService service, MedicalServiceRequest request) {
        Hospital hospital = hospitalRepository.findById(request.hospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found with id " + request.hospitalId()));
        service.setName(request.name());
        service.setDescription(request.description());
        service.setPrice(request.price());
        service.setHospital(hospital);
    }

    private MedicalServiceResponse toResponse(MedicalService s) {
        Hospital h = s.getHospital();
        return new MedicalServiceResponse(
                s.getId(),
                s.getName(),
                s.getDescription(),
                s.getPrice(),
                h != null ? h.getId() : null,
                h != null ? h.getName() : null
        );
    }
}
