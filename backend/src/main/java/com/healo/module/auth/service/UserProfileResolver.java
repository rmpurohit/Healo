package com.healo.module.auth.service;

import com.healo.module.auth.entity.User;
import com.healo.module.doctor.entity.Doctor;
import com.healo.module.doctor.repository.DoctorRepository;
import com.healo.module.laboratory.entity.Laboratory;
import com.healo.module.laboratory.repository.LaboratoryRepository;
import com.healo.module.patient.entity.Patient;
import com.healo.module.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Resolves user profile information based on user role.
 * Extracted to follow DRY principle - this logic was duplicated in AuthService.
 */
@Component
@RequiredArgsConstructor
public class UserProfileResolver {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final LaboratoryRepository laboratoryRepository;

    /**
     * Resolves the display name for a user based on their role.
     * 
     * @param user The user entity
     * @return UserProfile containing firstName and lastName
     */
    public UserProfile resolve(User user) {
        return switch (user.getRole()) {
            case DOCTOR -> resolveDoctor(user);
            case PATIENT -> resolvePatient(user);
            case LABORATORY -> resolveLaboratory(user);
        };
    }

    private UserProfile resolveDoctor(User user) {
        return doctorRepository.findByUser(user)
                .map(doctor -> new UserProfile(doctor.getFirstName(), doctor.getLastName()))
                .orElse(UserProfile.empty());
    }

    private UserProfile resolvePatient(User user) {
        return patientRepository.findByUser(user)
                .map(patient -> new UserProfile(patient.getFirstName(), patient.getLastName()))
                .orElse(UserProfile.empty());
    }

    private UserProfile resolveLaboratory(User user) {
        return laboratoryRepository.findByUser(user)
                .map(lab -> new UserProfile(lab.getName(), null))
                .orElse(UserProfile.empty());
    }

    /**
     * Simple record to hold user profile display information.
     */
    public record UserProfile(String firstName, String lastName) {
        public static UserProfile empty() {
            return new UserProfile("", "");
        }

        public static UserProfile of(String firstName, String lastName) {
            return new UserProfile(firstName, lastName);
        }
    }
}
