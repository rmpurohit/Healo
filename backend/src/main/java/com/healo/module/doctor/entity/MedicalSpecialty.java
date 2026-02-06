package com.healo.module.doctor.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MedicalSpecialty {

    GENERAL_PRACTICE("General Practice", "Allgemeinmedizin"),
    ORTHOPEDICS("Orthopedics", "Orthopädie"),
    DERMATOLOGY("Dermatology", "Dermatologie"),
    OPHTHALMOLOGY("Ophthalmology", "Augenheilkunde"),
    OTOLARYNGOLOGY("ENT (Ear, Nose, Throat)", "Hals-Nasen-Ohren"),
    CARDIOLOGY("Cardiology", "Kardiologie"),
    NEUROLOGY("Neurology", "Neurologie"),
    PEDIATRICS("Pediatrics", "Kinderheilkunde"),
    GYNECOLOGY("Gynecology", "Gynäkologie"),
    PSYCHIATRY("Psychiatry", "Psychiatrie"),
    UROLOGY("Urology", "Urologie"),
    DENTISTRY("Dentistry", "Zahnmedizin"),
    INTERNAL_MEDICINE("Internal Medicine", "Innere Medizin"),
    SURGERY("Surgery", "Chirurgie"),
    RADIOLOGY("Radiology", "Radiologie"),
    ONCOLOGY("Oncology", "Onkologie"),
    ENDOCRINOLOGY("Endocrinology", "Endokrinologie"),
    GASTROENTEROLOGY("Gastroenterology", "Gastroenterologie"),
    PULMONOLOGY("Pulmonology", "Pneumologie"),
    NEPHROLOGY("Nephrology", "Nephrologie");

    private final String displayName;
    private final String germanName;

    public static MedicalSpecialty fromDisplayName(String name) {
        for (MedicalSpecialty specialty : values()) {
            if (specialty.displayName.equalsIgnoreCase(name) || 
                specialty.germanName.equalsIgnoreCase(name) ||
                specialty.name().equalsIgnoreCase(name)) {
                return specialty;
            }
        }
        throw new IllegalArgumentException("Unknown specialty: " + name);
    }
}
