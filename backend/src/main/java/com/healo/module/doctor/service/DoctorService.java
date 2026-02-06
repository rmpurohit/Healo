package com.healo.module.doctor.service;

import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.doctor.dto.DoctorDTOs.*;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.entity.MedicalSpecialty;
import com.healo.module.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public Page<DoctorResponse> getAllDoctors(Pageable pageable) {
        return doctorRepository.findByAcceptingPatientsTrue(pageable)
                .map(DoctorResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<DoctorResponse> getDoctorsBySpecialty(String specialtyCode, Pageable pageable) {
        MedicalSpecialty specialty = MedicalSpecialty.fromDisplayName(specialtyCode);
        return doctorRepository.findBySpecialtyAndAcceptingPatientsTrue(specialty, pageable)
                .map(DoctorResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<DoctorResponse> searchDoctors(String specialtyCode, String search, Pageable pageable) {
        MedicalSpecialty specialty = null;
        if (specialtyCode != null && !specialtyCode.isBlank()) {
            specialty = MedicalSpecialty.fromDisplayName(specialtyCode);
        }
        String searchTerm = search != null ? search : "";
        
        return doctorRepository.searchDoctors(specialty, searchTerm, pageable)
                .map(DoctorResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(UUID id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
        return DoctorResponse.fromEntity(doctor);
    }

    @Transactional(readOnly = true)
    public DoctorProfileResponse getDoctorProfile(UUID userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "userId", userId));
        return DoctorProfileResponse.fromEntity(doctor);
    }

    @Transactional
    public DoctorProfileResponse updateDoctorProfile(UUID userId, UpdateDoctorProfileRequest request) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "userId", userId));

        if (request.getFirstName() != null) {
            doctor.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            doctor.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            doctor.setPhone(request.getPhone());
        }
        if (request.getBio() != null) {
            doctor.setBio(request.getBio());
        }
        if (request.getAcceptingPatients() != null) {
            doctor.setAcceptingPatients(request.getAcceptingPatients());
        }
        // dayOff can be set to null to clear it, so we check if the field was included
        if (request.getDayOff() != null) {
            doctor.setDayOff(request.getDayOff());
        }

        doctor = doctorRepository.save(doctor);
        log.info("Doctor profile updated: {}", doctor.getId());
        
        return DoctorProfileResponse.fromEntity(doctor);
    }

    @Transactional(readOnly = true)
    public List<SpecialtyResponse> getAllSpecialties() {
        return Arrays.stream(MedicalSpecialty.values())
                .map(SpecialtyResponse::fromEnum)
                .toList();
    }

    @Transactional(readOnly = true)
    public Doctor getDoctorEntity(UUID id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
    }

    @Transactional(readOnly = true)
    public Doctor getDoctorEntityByUserId(UUID userId) {
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "userId", userId));
    }
}
