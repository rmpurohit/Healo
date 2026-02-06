package com.healo.module.appointment.entity;

public enum AppointmentStatus {
    PENDING,      // Requested by patient, awaiting doctor confirmation
    CONFIRMED,    // Accepted by doctor
    CANCELLED,    // Cancelled by patient or doctor
    COMPLETED,    // Appointment has occurred
    NO_SHOW,      // Patient didn't show up
    AUTO_CANCELLED // Auto-cancelled due to timeout (3 hours)
}
