-- ============================================
-- Healo Database Seed Script
--
-- Clears all data and inserts 100 dummy records per table
-- Run: psql -h localhost -p 5433 -U healo -d healo -f seed_dummy_data.sql
-- ============================================

-- Disable foreign key checks temporarily
SET session_replication_role = 'replica';

-- ============================================
-- TRUNCATE ALL TABLES
-- ============================================
TRUNCATE TABLE
    report_permissions,
    lab_patient_access,
    lab_reports,
    notifications,
    appointments,
    doctor_schedule,
    doctor_breaks,
    doctor_availability,
    refresh_tokens,
    doctors,
    patients,
    laboratories,
    users
RESTART IDENTITY CASCADE;

-- Re-enable foreign key checks
SET session_replication_role = 'origin';

-- ============================================
-- INSERT USERS (300 total: 100 doctors, 100 patients, 100 labs)
-- ============================================

-- Password hash for 'Password123!' using BCrypt
-- All dummy users have this password
DO $$
DECLARE
    password_hash VARCHAR(255) := '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.8WmHdSK7/zPKLK/8Wy';
    i INT;
BEGIN
    -- Insert 100 Doctor Users
    FOR i IN 1..100 LOOP
        INSERT INTO users (id, email, password_hash, role, verified, enabled, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            'doctor' || i || '@healo.test',
            password_hash,
            'DOCTOR',
            true,
            true,
            NOW() - (random() * interval '90 days'),
            NOW(),
            0
        );
    END LOOP;

    -- Insert 100 Patient Users
    FOR i IN 1..100 LOOP
        INSERT INTO users (id, email, password_hash, role, verified, enabled, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            'patient' || i || '@healo.test',
            password_hash,
            'PATIENT',
            true,
            true,
            NOW() - (random() * interval '90 days'),
            NOW(),
            0
        );
    END LOOP;

    -- Insert 100 Laboratory Users
    FOR i IN 1..100 LOOP
        INSERT INTO users (id, email, password_hash, role, verified, enabled, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            'lab' || i || '@healo.test',
            password_hash,
            'LABORATORY',
            true,
            true,
            NOW() - (random() * interval '90 days'),
            NOW(),
            0
        );
    END LOOP;
END $$;

-- ============================================
-- INSERT DOCTORS (100 records)
-- ============================================
DO $$
DECLARE
    user_rec RECORD;
    specialties TEXT[] := ARRAY['GENERAL_PRACTICE', 'ORTHOPEDICS', 'DERMATOLOGY', 'OPHTHALMOLOGY',
        'OTOLARYNGOLOGY', 'CARDIOLOGY', 'NEUROLOGY', 'PEDIATRICS', 'GYNECOLOGY', 'PSYCHIATRY',
        'UROLOGY', 'DENTISTRY', 'INTERNAL_MEDICINE', 'SURGERY', 'RADIOLOGY', 'ONCOLOGY',
        'ENDOCRINOLOGY', 'GASTROENTEROLOGY', 'PULMONOLOGY', 'NEPHROLOGY'];
    first_names TEXT[] := ARRAY['Michael', 'Sarah', 'David', 'Emma', 'James', 'Olivia', 'Robert',
        'Sophia', 'William', 'Isabella', 'Thomas', 'Mia', 'Daniel', 'Charlotte', 'Matthew',
        'Amelia', 'Joseph', 'Harper', 'Christopher', 'Evelyn'];
    last_names TEXT[] := ARRAY['Mueller', 'Schmidt', 'Schneider', 'Fischer', 'Weber', 'Meyer',
        'Wagner', 'Becker', 'Schulz', 'Hoffmann', 'Koch', 'Richter', 'Klein', 'Wolf', 'Schroeder',
        'Neumann', 'Schwarz', 'Braun', 'Zimmermann', 'Hartmann'];
    i INT := 1;
BEGIN
    FOR user_rec IN SELECT id FROM users WHERE role = 'DOCTOR' ORDER BY created_at LOOP
        INSERT INTO doctors (id, user_id, first_name, last_name, specialty, license_number, phone, bio, accepting_patients, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            user_rec.id,
            first_names[1 + (i % 20)],
            'Dr. ' || last_names[1 + (i % 20)],
            specialties[1 + (i % 20)],
            'LIC-' || LPAD(i::TEXT, 6, '0'),
            '+49 ' || (150 + (i % 50)) || ' ' || (1000000 + floor(random() * 9000000)::INT),
            'Experienced physician with ' || (5 + (i % 25)) || ' years of practice in ' || specialties[1 + (i % 20)] || '.',
            (i % 5 != 0), -- 80% accepting patients
            NOW() - (random() * interval '90 days'),
            NOW(),
            0
        );
        i := i + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT PATIENTS (100 records)
-- ============================================
DO $$
DECLARE
    user_rec RECORD;
    first_names TEXT[] := ARRAY['Anna', 'Max', 'Laura', 'Felix', 'Julia', 'Leon', 'Lena', 'Paul',
        'Marie', 'Tim', 'Sophie', 'Lukas', 'Hannah', 'Jonas', 'Lea', 'Finn', 'Emily', 'Noah',
        'Mila', 'Ben'];
    last_names TEXT[] := ARRAY['Bauer', 'Krause', 'Lange', 'Werner', 'Peters', 'Moeller', 'Keller',
        'Frank', 'Berger', 'Vogt', 'Friedrich', 'Roth', 'Beck', 'Lorenz', 'Baumann', 'Franke',
        'Albrecht', 'Schuster', 'Simon', 'Ludwig'];
    i INT := 1;
BEGIN
    FOR user_rec IN SELECT id FROM users WHERE role = 'PATIENT' ORDER BY created_at LOOP
        INSERT INTO patients (id, user_id, first_name, last_name, date_of_birth, phone, address, insurance_provider, insurance_number, emergency_contact_name, emergency_contact_phone, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            user_rec.id,
            first_names[1 + (i % 20)],
            last_names[1 + (i % 20)],
            DATE '1950-01-01' + (random() * 25000)::INT, -- Random DOB between 1950-2018
            '+49 ' || (170 + (i % 30)) || ' ' || (1000000 + floor(random() * 9000000)::INT),
            'Street ' || i || ', ' || (10000 + (i * 111)) || ' Berlin',
            CASE (i % 4) WHEN 0 THEN 'AOK' WHEN 1 THEN 'TK' WHEN 2 THEN 'Barmer' ELSE 'DAK' END,
            'INS-' || LPAD((100000 + i)::TEXT, 10, '0'),
            first_names[1 + ((i + 5) % 20)] || ' ' || last_names[1 + ((i + 5) % 20)],
            '+49 ' || (160 + (i % 40)) || ' ' || (1000000 + floor(random() * 9000000)::INT),
            NOW() - (random() * interval '90 days'),
            NOW(),
            0
        );
        i := i + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT LABORATORIES (100 records)
-- ============================================
DO $$
DECLARE
    user_rec RECORD;
    lab_names TEXT[] := ARRAY['LabCorp', 'MedLab', 'BioTest', 'HealthLab', 'DiagnoLab', 'ClinLab',
        'PathLab', 'GenTest', 'MicroLab', 'ChemLab', 'BloodLab', 'ImmunLab', 'CellLab', 'GeneticLab',
        'ToxLab', 'HormonLab', 'VirusLab', 'BacteriaLab', 'AllergyLab', 'CardioLab'];
    cities TEXT[] := ARRAY['Berlin', 'Munich', 'Hamburg', 'Frankfurt', 'Cologne', 'Stuttgart',
        'Dusseldorf', 'Leipzig', 'Dortmund', 'Essen'];
    i INT := 1;
BEGIN
    FOR user_rec IN SELECT id FROM users WHERE role = 'LABORATORY' ORDER BY created_at LOOP
        INSERT INTO laboratories (id, user_id, name, license_number, phone, address, description, active, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            user_rec.id,
            lab_names[1 + (i % 20)] || ' ' || cities[1 + (i % 10)],
            'LAB-' || LPAD(i::TEXT, 6, '0'),
            '+49 ' || (30 + (i % 70)) || ' ' || (1000000 + floor(random() * 9000000)::INT),
            'Lab Street ' || i || ', ' || (10000 + (i * 100)) || ' ' || cities[1 + (i % 10)],
            'Professional laboratory offering comprehensive diagnostic services since ' || (2000 + (i % 20)) || '.',
            (i % 10 != 0), -- 90% active
            NOW() - (random() * interval '90 days'),
            NOW(),
            0
        );
        i := i + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT REFRESH TOKENS (100 records)
-- ============================================
DO $$
DECLARE
    user_rec RECORD;
    i INT := 1;
BEGIN
    FOR user_rec IN SELECT id FROM users ORDER BY created_at LIMIT 100 LOOP
        INSERT INTO refresh_tokens (id, user_id, token, expires_at, revoked, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            user_rec.id,
            encode(gen_random_bytes(32), 'hex'),
            NOW() + interval '7 days',
            false,
            NOW(),
            NOW(),
            0
        );
        i := i + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT DOCTOR AVAILABILITY (Legacy - 5 records per doctor = 500 total)
-- Each doctor gets availability for ALL weekdays
-- ============================================
DO $$
DECLARE
    doctor_rec RECORD;
    days TEXT[] := ARRAY['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
    day_idx INT;
    start_times TIME[] := ARRAY[TIME '08:00:00', TIME '08:30:00', TIME '09:00:00', TIME '07:30:00'];
    end_times TIME[] := ARRAY[TIME '17:00:00', TIME '16:30:00', TIME '18:00:00', TIME '16:00:00'];
    doctor_idx INT := 1;
BEGIN
    FOR doctor_rec IN SELECT id FROM doctors ORDER BY created_at LOOP
        -- Each doctor gets all 5 weekdays
        FOR day_idx IN 1..5 LOOP
            INSERT INTO doctor_availability (id, doctor_id, day_of_week, start_time, end_time, active, created_at, updated_at, version)
            VALUES (
                gen_random_uuid(),
                doctor_rec.id,
                days[day_idx],
                start_times[1 + (doctor_idx % 4)],
                end_times[1 + (doctor_idx % 4)],
                true,
                NOW(),
                NOW(),
                0
            );
        END LOOP;
        doctor_idx := doctor_idx + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT DOCTOR BREAKS (Legacy - 5 records per doctor = 500 total)
-- Each doctor gets a lunch break for ALL weekdays
-- ============================================
DO $$
DECLARE
    doctor_rec RECORD;
    days TEXT[] := ARRAY['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
    day_idx INT;
    break_starts TIME[] := ARRAY[TIME '12:00:00', TIME '12:30:00', TIME '11:30:00', TIME '13:00:00'];
    doctor_idx INT := 1;
BEGIN
    FOR doctor_rec IN SELECT id FROM doctors ORDER BY created_at LOOP
        -- Each doctor gets breaks for all 5 weekdays
        FOR day_idx IN 1..5 LOOP
            INSERT INTO doctor_breaks (id, doctor_id, day_of_week, start_time, end_time, created_at, updated_at, version)
            VALUES (
                gen_random_uuid(),
                doctor_rec.id,
                days[day_idx],
                break_starts[1 + (doctor_idx % 4)],
                break_starts[1 + (doctor_idx % 4)] + interval '1 hour',
                NOW(),
                NOW(),
                0
            );
        END LOOP;
        doctor_idx := doctor_idx + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT DOCTOR SCHEDULE (New simplified system - 5 records per doctor = 500 total)
-- This is the PREFERRED system used by AvailabilityService
-- Each doctor gets a schedule for ALL weekdays with auto-calculated breaks
-- ============================================
DO $$
DECLARE
    doctor_rec RECORD;
    days TEXT[] := ARRAY['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
    day_idx INT;
    -- Vary start times for different doctors
    start_times TIME[] := ARRAY[TIME '08:00:00', TIME '08:30:00', TIME '09:00:00', TIME '07:30:00', TIME '07:00:00'];
    -- Vary shift lengths (8 or 10 hours)
    shift_lengths INT[] := ARRAY[8, 8, 10, 8, 10];
    doctor_idx INT := 1;
    effective_date DATE;
BEGIN
    -- Set effective_from to 30 days ago so schedules are immediately active
    effective_date := CURRENT_DATE - interval '30 days';

    FOR doctor_rec IN SELECT id FROM doctors ORDER BY created_at LOOP
        -- Each doctor gets all 5 weekdays scheduled
        FOR day_idx IN 1..5 LOOP
            INSERT INTO doctor_schedule (id, doctor_id, day_of_week, start_time, shift_length_hours, effective_from, active, created_at, updated_at, version)
            VALUES (
                gen_random_uuid(),
                doctor_rec.id,
                days[day_idx],
                start_times[1 + (doctor_idx % 5)],
                shift_lengths[1 + ((doctor_idx + day_idx) % 5)],
                effective_date,
                true,
                NOW(),
                NOW(),
                0
            );
        END LOOP;
        doctor_idx := doctor_idx + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT APPOINTMENTS (100 records)
-- Appointments are scheduled on weekdays within typical working hours
-- ============================================
DO $$
DECLARE
    doctor_ids UUID[];
    patient_ids UUID[];
    statuses TEXT[] := ARRAY['PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED'];
    reasons TEXT[] := ARRAY['Regular checkup', 'Follow-up visit', 'Consultation', 'Annual exam',
        'Symptoms evaluation', 'Test results review', 'Prescription renewal', 'Second opinion'];
    -- Time slots during working hours (8:00 AM - 4:30 PM, 30-min intervals)
    slot_times TIME[] := ARRAY[
        TIME '08:00:00', TIME '08:30:00', TIME '09:00:00', TIME '09:30:00',
        TIME '10:00:00', TIME '10:30:00', TIME '11:00:00', TIME '11:30:00',
        TIME '13:00:00', TIME '13:30:00', TIME '14:00:00', TIME '14:30:00',
        TIME '15:00:00', TIME '15:30:00', TIME '16:00:00', TIME '16:30:00'
    ];
    i INT;
    appt_date DATE;
    appt_time TIMESTAMP;
    day_offset INT;
BEGIN
    SELECT array_agg(id) INTO doctor_ids FROM doctors;
    SELECT array_agg(id) INTO patient_ids FROM patients;

    FOR i IN 1..100 LOOP
        -- Generate a weekday date within -15 to +30 days from now
        day_offset := -15 + (i % 45);
        appt_date := CURRENT_DATE + day_offset;

        -- Skip weekends: if Saturday (6) or Sunday (0), move to Monday
        WHILE EXTRACT(DOW FROM appt_date) IN (0, 6) LOOP
            appt_date := appt_date + interval '1 day';
        END LOOP;

        -- Combine date with a valid time slot
        appt_time := appt_date + slot_times[1 + (i % array_length(slot_times, 1))];

        INSERT INTO appointments (id, doctor_id, patient_id, start_time, end_time, status, reason, notes, confirmed_at, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            doctor_ids[1 + (i % array_length(doctor_ids, 1))],
            patient_ids[1 + (i % array_length(patient_ids, 1))],
            appt_time,
            appt_time + interval '30 minutes',
            statuses[1 + (i % 4)],
            reasons[1 + (i % 8)],
            CASE WHEN i % 3 = 0 THEN 'Patient notes for appointment ' || i ELSE NULL END,
            CASE WHEN statuses[1 + (i % 4)] IN ('CONFIRMED', 'COMPLETED') THEN appt_time - interval '1 day' ELSE NULL END,
            appt_time - interval '7 days',
            NOW(),
            0
        );
    END LOOP;
END $$;

-- ============================================
-- INSERT LAB REPORTS (100 records)
-- ============================================
DO $$
DECLARE
    lab_ids UUID[];
    patient_ids UUID[];
    report_types TEXT[] := ARRAY['Blood Test', 'Urine Test', 'X-Ray', 'MRI', 'CT Scan',
        'Ultrasound', 'ECG', 'Allergy Test', 'Hormone Panel', 'Lipid Panel'];
    i INT;
BEGIN
    SELECT array_agg(id) INTO lab_ids FROM laboratories;
    SELECT array_agg(id) INTO patient_ids FROM patients;

    FOR i IN 1..100 LOOP
        INSERT INTO lab_reports (id, laboratory_id, patient_id, report_type, title, description, file_path, file_name, file_content_type, file_size, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            lab_ids[1 + (i % array_length(lab_ids, 1))],
            patient_ids[1 + (i % array_length(patient_ids, 1))],
            report_types[1 + (i % 10)],
            report_types[1 + (i % 10)] || ' Report - ' || TO_CHAR(NOW() - (i * interval '1 day'), 'YYYY-MM-DD'),
            'Diagnostic report for patient examination conducted on ' || TO_CHAR(NOW() - (i * interval '1 day'), 'YYYY-MM-DD'),
            '/reports/' || gen_random_uuid() || '.pdf',
            'report_' || i || '.pdf',
            'application/pdf',
            (50000 + floor(random() * 500000)::INT),
            NOW() - (i * interval '1 day'),
            NOW(),
            0
        );
    END LOOP;
END $$;

-- ============================================
-- INSERT REPORT PERMISSIONS (100 records)
-- ============================================
DO $$
DECLARE
    report_rec RECORD;
    doctor_ids UUID[];
    patient_ids UUID[];
    i INT := 1;
BEGIN
    SELECT array_agg(id) INTO doctor_ids FROM doctors;
    SELECT array_agg(id) INTO patient_ids FROM patients;

    FOR report_rec IN SELECT id, patient_id FROM lab_reports ORDER BY created_at LIMIT 100 LOOP
        INSERT INTO report_permissions (id, report_id, doctor_id, granted_by_patient_id, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            report_rec.id,
            doctor_ids[1 + (i % array_length(doctor_ids, 1))],
            report_rec.patient_id,
            NOW() - (random() * interval '30 days'),
            NOW(),
            0
        )
        ON CONFLICT DO NOTHING;
        i := i + 1;
    END LOOP;
END $$;

-- ============================================
-- INSERT LAB PATIENT ACCESS (100 records)
-- ============================================
DO $$
DECLARE
    lab_ids UUID[];
    patient_ids UUID[];
    i INT;
BEGIN
    SELECT array_agg(id) INTO lab_ids FROM laboratories;
    SELECT array_agg(id) INTO patient_ids FROM patients;

    FOR i IN 1..100 LOOP
        INSERT INTO lab_patient_access (id, laboratory_id, patient_id, upload_allowed, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            lab_ids[1 + (i % array_length(lab_ids, 1))],
            patient_ids[1 + ((i * 7) % array_length(patient_ids, 1))], -- Different distribution
            (i % 5 != 0), -- 80% allowed
            NOW() - (random() * interval '60 days'),
            NOW(),
            0
        )
        ON CONFLICT DO NOTHING;
    END LOOP;
END $$;

-- ============================================
-- INSERT NOTIFICATIONS (100 records)
-- ============================================
DO $$
DECLARE
    user_ids UUID[];
    notif_types TEXT[] := ARRAY['APPOINTMENT_REQUEST', 'APPOINTMENT_CONFIRMED', 'APPOINTMENT_CANCELLED',
        'APPOINTMENT_REMINDER', 'NEW_LAB_REPORT', 'REPORT_ACCESS_GRANTED', 'SYSTEM'];
    titles TEXT[] := ARRAY['New Appointment Request', 'Appointment Confirmed', 'Appointment Cancelled',
        'Upcoming Appointment', 'New Lab Report Available', 'Report Access Granted', 'System Notification'];
    messages TEXT[] := ARRAY[
        'You have a new appointment request from a patient.',
        'Your appointment has been confirmed by the doctor.',
        'An appointment has been cancelled.',
        'Reminder: You have an appointment tomorrow.',
        'A new lab report has been uploaded for you.',
        'A doctor has been granted access to your lab report.',
        'System maintenance scheduled for this weekend.'
    ];
    i INT;
BEGIN
    SELECT array_agg(id) INTO user_ids FROM users;

    FOR i IN 1..100 LOOP
        INSERT INTO notifications (id, user_id, type, title, message, is_read, action_url, created_at, updated_at, version)
        VALUES (
            gen_random_uuid(),
            user_ids[1 + (i % array_length(user_ids, 1))],
            notif_types[1 + (i % 7)],
            titles[1 + (i % 7)],
            messages[1 + (i % 7)],
            (i % 3 = 0), -- 33% read
            CASE WHEN i % 2 = 0 THEN '/appointments' ELSE NULL END,
            NOW() - (random() * interval '14 days'),
            NOW(),
            0
        );
    END LOOP;
END $$;

-- ============================================
-- VERIFICATION
-- ============================================
SELECT 'users' as table_name, COUNT(*) as count FROM users
UNION ALL SELECT 'doctors', COUNT(*) FROM doctors
UNION ALL SELECT 'patients', COUNT(*) FROM patients
UNION ALL SELECT 'laboratories', COUNT(*) FROM laboratories
UNION ALL SELECT 'refresh_tokens', COUNT(*) FROM refresh_tokens
UNION ALL SELECT 'doctor_availability', COUNT(*) FROM doctor_availability
UNION ALL SELECT 'doctor_breaks', COUNT(*) FROM doctor_breaks
UNION ALL SELECT 'doctor_schedule', COUNT(*) FROM doctor_schedule
UNION ALL SELECT 'appointments', COUNT(*) FROM appointments
UNION ALL SELECT 'lab_reports', COUNT(*) FROM lab_reports
UNION ALL SELECT 'report_permissions', COUNT(*) FROM report_permissions
UNION ALL SELECT 'lab_patient_access', COUNT(*) FROM lab_patient_access
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications
ORDER BY table_name;
