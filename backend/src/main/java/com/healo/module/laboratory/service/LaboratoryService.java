package com.healo.module.laboratory.service;

import com.healo.common.dto.PageResponse;
import com.healo.common.exception.ApplicationExceptions.*;
import com.healo.module.laboratory.dto.LaboratoryDTOs.*;
import com.healo.module.laboratory.entity.Laboratory;
import com.healo.module.laboratory.repository.LaboratoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LaboratoryService {

    private final LaboratoryRepository laboratoryRepository;

    @Transactional(readOnly = true)
    public Page<LaboratoryResponse> getAllLaboratories(Pageable pageable) {
        return laboratoryRepository.findByActiveTrue(pageable)
                .map(LaboratoryResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public LaboratoryResponse getLaboratoryById(UUID id) {
        Laboratory laboratory = laboratoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "id", id));
        return LaboratoryResponse.fromEntity(laboratory);
    }

    @Transactional(readOnly = true)
    public LaboratoryProfileResponse getLaboratoryProfile(UUID userId) {
        Laboratory laboratory = laboratoryRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "userId", userId));
        return LaboratoryProfileResponse.fromEntity(laboratory);
    }

    @Transactional
    public LaboratoryProfileResponse updateLaboratoryProfile(UUID userId, UpdateLaboratoryProfileRequest request) {
        Laboratory laboratory = laboratoryRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "userId", userId));

        if (request.getName() != null) {
            laboratory.setName(request.getName());
        }
        if (request.getPhone() != null) {
            laboratory.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            laboratory.setAddress(request.getAddress());
        }
        if (request.getDescription() != null) {
            laboratory.setDescription(request.getDescription());
        }

        laboratory = laboratoryRepository.save(laboratory);
        log.info("Laboratory profile updated: {}", laboratory.getId());
        
        return LaboratoryProfileResponse.fromEntity(laboratory);
    }

    @Transactional(readOnly = true)
    public Laboratory getLaboratoryEntity(UUID id) {
        return laboratoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "id", id));
    }

    @Transactional(readOnly = true)
    public Laboratory getLaboratoryEntityByUserId(UUID userId) {
        return laboratoryRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory", "userId", userId));
    }
}
