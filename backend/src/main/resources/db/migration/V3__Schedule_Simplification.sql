-- V3: Simplified Schedule System
-- Adds doctor_schedule table for simplified weekly schedule management

CREATE TABLE doctor_schedule (
    id UUID PRIMARY KEY,
    doctor_id UUID NOT NULL REFERENCES doctors(id) ON DELETE CASCADE,
    day_of_week VARCHAR(20) NOT NULL CHECK (day_of_week IN ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY')),
    start_time TIME NOT NULL,
    shift_length_hours INT NOT NULL CHECK (shift_length_hours IN (8, 10)),
    effective_from DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    version BIGINT DEFAULT 0,
    UNIQUE (doctor_id, day_of_week, effective_from)
);

CREATE INDEX idx_schedule_doctor ON doctor_schedule(doctor_id);
CREATE INDEX idx_schedule_effective ON doctor_schedule(doctor_id, day_of_week, effective_from);
