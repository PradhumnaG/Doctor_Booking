#!/usr/bin/env kotlin

package db.migration
/* package whatever; // don't place package name! */

-- ============================================================================
    -- DOCTOR BOOKING APP - INITIAL DATABASE SCHEMA (PHASE 1)
-- Database: PostgreSQL 12+
        -- Version: 1.0
-- ============================================================================

    -- ============================================================================
    -- 1. CREATE ENUMS
            -- ============================================================================

    CREATE TYPE user_role AS ENUM ('PATIENT', 'DOCTOR', 'ADMIN');
CREATE TYPE doctor_status AS ENUM ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED');
CREATE TYPE appointment_status AS ENUM ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW');
CREATE TYPE payment_status AS ENUM ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED');
CREATE TYPE day_of_week AS ENUM ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY');

-- ============================================================================
    -- 2. USERS TABLE
            -- ============================================================================

    CREATE TABLE users (
        user_id SERIAL PRIMARY KEY,
        email VARCHAR(255) UNIQUE NOT NULL,
        password_hash VARCHAR(255) NOT NULL,
        phone_number VARCHAR(20) UNIQUE NOT NULL,
        full_name VARCHAR(255) NOT NULL,
        role user_role NOT NULL DEFAULT 'PATIENT',
        profile_picture_url VARCHAR(500),
        is_active BOOLEAN DEFAULT TRUE,
        email_verified BOOLEAN DEFAULT FALSE,
        phone_verified BOOLEAN DEFAULT FALSE,
        two_factor_enabled BOOLEAN DEFAULT FALSE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        deleted_at TIMESTAMP,

        CONSTRAINT users_email_check CHECK (email ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Z|a-z]{2,}$')
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone_number);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_created_at ON users(created_at);

-- ============================================================================
    -- 3. DOCTORS TABLE
            -- ============================================================================

    CREATE TABLE doctors (
        doctor_id SERIAL PRIMARY KEY,
        user_id INTEGER NOT NULL UNIQUE REFERENCES users(user_id) ON DELETE CASCADE,
        license_number VARCHAR(100) UNIQUE NOT NULL,
        specialization VARCHAR(255) NOT NULL,
        bio TEXT,
        years_of_experience INTEGER,
        consultation_fee_in_paise INTEGER NOT NULL DEFAULT 0,
        status doctor_status DEFAULT 'PENDING',
        verified_badge BOOLEAN DEFAULT FALSE,
        approval_date TIMESTAMP,
        rejection_reason VARCHAR(500),
        average_rating DECIMAL(3, 2) DEFAULT 0.00,
total_reviews INTEGER DEFAULT 0,
total_appointments INTEGER DEFAULT 0,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
deleted_at TIMESTAMP
);

CREATE INDEX idx_doctors_specialization ON doctors(specialization);
CREATE INDEX idx_doctors_status ON doctors(status);
CREATE INDEX idx_doctors_average_rating ON doctors(average_rating DESC);
CREATE INDEX idx_doctors_license ON doctors(license_number);
CREATE INDEX idx_doctors_user_id ON doctors(user_id);

-- ============================================================================
    -- 4. DOCTOR QUALIFICATIONS
            -- ============================================================================

    CREATE TABLE doctor_qualifications (
        qualification_id SERIAL PRIMARY KEY,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        degree VARCHAR(255) NOT NULL,
        institution VARCHAR(255) NOT NULL,
        year_of_completion INTEGER NOT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

CREATE INDEX idx_qualifications_doctor_id ON doctor_qualifications(doctor_id);

-- ============================================================================
    -- 5. AVAILABILITY SLOTS (Weekly Recurring Schedule)
-- ============================================================================

    CREATE TABLE availability_slots (
        slot_id SERIAL PRIMARY KEY,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        day_of_week day_of_week NOT NULL,
        start_time TIME NOT NULL,
        end_time TIME NOT NULL,
        slot_duration_minutes INTEGER DEFAULT 30,
        is_available BOOLEAN DEFAULT TRUE,
        max_patients_per_slot INTEGER DEFAULT 1,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT time_order CHECK (start_time < end_time),
        CONSTRAINT duration_positive CHECK (slot_duration_minutes > 0),
        CONSTRAINT max_patients_positive CHECK (max_patients_per_slot > 0)
    );

CREATE INDEX idx_availability_doctor_id ON availability_slots(doctor_id);
CREATE INDEX idx_availability_day_of_week ON availability_slots(day_of_week);
CREATE INDEX idx_availability_is_available ON availability_slots(is_available);

-- ============================================================================
    -- 6. DAILY SLOTS (Generated from recurring availability)
-- ============================================================================

    CREATE TABLE daily_slots (
        daily_slot_id SERIAL PRIMARY KEY,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        slot_date DATE NOT NULL,
        start_time TIME NOT NULL,
        end_time TIME NOT NULL,
        slot_duration_minutes INTEGER DEFAULT 30,
        available_seats INTEGER DEFAULT 1,
        booked_seats INTEGER DEFAULT 0,
        is_available BOOLEAN DEFAULT TRUE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT time_order_daily CHECK (start_time < end_time),
        CONSTRAINT seats_valid CHECK (available_seats > 0 AND booked_seats >= 0 AND booked_seats <= available_seats)
    );

CREATE INDEX idx_daily_slots_doctor_id ON daily_slots(doctor_id);
CREATE INDEX idx_daily_slots_date ON daily_slots(slot_date);
CREATE INDEX idx_daily_slots_available ON daily_slots(is_available);
CREATE INDEX idx_daily_slots_doctor_date ON daily_slots(doctor_id, slot_date);
CREATE UNIQUE INDEX idx_unique_daily_slot ON daily_slots(doctor_id, slot_date, start_time, end_time);

-- ============================================================================
    -- 7. APPOINTMENTS
-- ============================================================================

    CREATE TABLE appointments (
        appointment_id SERIAL PRIMARY KEY,
        patient_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE RESTRICT,
        daily_slot_id INTEGER REFERENCES daily_slots(daily_slot_id) ON DELETE SET NULL,
        appointment_date DATE NOT NULL,
        appointment_time TIME NOT NULL,
        end_time TIME NOT NULL,
        status appointment_status DEFAULT 'PENDING',
        consultation_fee_in_paise INTEGER NOT NULL,
        notes TEXT,
        cancellation_reason VARCHAR(500),
        cancelled_by VARCHAR(50),
        cancelled_at TIMESTAMP,
        is_reminder_sent BOOLEAN DEFAULT FALSE,
        reminder_sent_at TIMESTAMP,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT time_order_appt CHECK (appointment_time < end_time),
        CONSTRAINT fee_non_negative CHECK (consultation_fee_in_paise >= 0)
    );

CREATE INDEX idx_appointments_patient_id ON appointments(patient_id);
CREATE INDEX idx_appointments_doctor_id ON appointments(doctor_id);
CREATE INDEX idx_appointments_status ON appointments(status);
CREATE INDEX idx_appointments_date ON appointments(appointment_date);
CREATE INDEX idx_appointments_doctor_date ON appointments(doctor_id, appointment_date);
CREATE INDEX idx_appointments_patient_date ON appointments(patient_id, appointment_date);
CREATE INDEX idx_appointments_created_at ON appointments(created_at);

-- ============================================================================
    -- 8. PAYMENTS
-- ============================================================================

    CREATE TABLE payments (
        payment_id SERIAL PRIMARY KEY,
        appointment_id INTEGER NOT NULL REFERENCES appointments(appointment_id) ON DELETE CASCADE,
        patient_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        amount_in_paise INTEGER NOT NULL,
        status payment_status DEFAULT 'PENDING',
        payment_method VARCHAR(50),
        transaction_id VARCHAR(255) UNIQUE,
        payment_gateway VARCHAR(50),
        gateway_response TEXT,
        refund_amount_in_paise INTEGER DEFAULT 0,
        refund_transaction_id VARCHAR(255),
        refund_reason VARCHAR(500),
        refunded_at TIMESTAMP,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT amount_positive CHECK (amount_in_paise > 0),
        CONSTRAINT refund_valid CHECK (refund_amount_in_paise >= 0 AND refund_amount_in_paise <= amount_in_paise)
    );

CREATE INDEX idx_payments_appointment_id ON payments(appointment_id);
CREATE INDEX idx_payments_patient_id ON payments(patient_id);
CREATE INDEX idx_payments_doctor_id ON payments(doctor_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_transaction_id ON payments(transaction_id);
CREATE INDEX idx_payments_created_at ON payments(created_at);

-- ============================================================================
    -- 9. REVIEWS AND RATINGS
-- ============================================================================

    CREATE TABLE reviews (
        review_id SERIAL PRIMARY KEY,
        appointment_id INTEGER NOT NULL UNIQUE REFERENCES appointments(appointment_id) ON DELETE CASCADE,
        patient_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        rating INTEGER NOT NULL,
        title VARCHAR(255),
        comment TEXT,
        is_approved BOOLEAN DEFAULT TRUE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT rating_range CHECK (rating >= 1 AND rating <= 5)
    );

CREATE INDEX idx_reviews_doctor_id ON reviews(doctor_id);
CREATE INDEX idx_reviews_patient_id ON reviews(patient_id);
CREATE INDEX idx_reviews_rating ON reviews(rating);
CREATE INDEX idx_reviews_created_at ON reviews(created_at);

-- ============================================================================
    -- 10. PRESCRIPTIONS
-- ============================================================================

    CREATE TABLE prescriptions (
        prescription_id SERIAL PRIMARY KEY,
        appointment_id INTEGER NOT NULL REFERENCES appointments(appointment_id) ON DELETE CASCADE,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        patient_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
        prescription_text TEXT NOT NULL,
        notes TEXT,
        is_digital_signed BOOLEAN DEFAULT FALSE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

CREATE INDEX idx_prescriptions_appointment_id ON prescriptions(appointment_id);
CREATE INDEX idx_prescriptions_doctor_id ON prescriptions(doctor_id);
CREATE INDEX idx_prescriptions_patient_id ON prescriptions(patient_id);

-- ============================================================================
    -- 11. JWT TOKEN BLACKLIST (for logout)
-- ============================================================================

    CREATE TABLE token_blacklist (
        token_id SERIAL PRIMARY KEY,
        user_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
        token_hash VARCHAR(500) NOT NULL,
        blacklisted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        expires_at TIMESTAMP NOT NULL,

        CONSTRAINT expires_after_blacklist CHECK (expires_at >= blacklisted_at)
    );

CREATE INDEX idx_token_blacklist_user_id ON token_blacklist(user_id);
CREATE INDEX idx_token_blacklist_expires_at ON token_blacklist(expires_at);

-- ============================================================================
    -- 12. AUDIT LOG
            -- ============================================================================

    CREATE TABLE audit_log (
        log_id SERIAL PRIMARY KEY,
        user_id INTEGER REFERENCES users(user_id) ON DELETE SET NULL,
        action VARCHAR(255) NOT NULL,
        entity_type VARCHAR(100) NOT NULL,
        entity_id INTEGER,
        old_values JSONB,
        new_values JSONB,
        ip_address VARCHAR(45),
        user_agent VARCHAR(500),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at DESC);

-- ============================================================================
    -- 13. NOTIFICATIONS
-- ============================================================================

    CREATE TABLE notifications (
        notification_id SERIAL PRIMARY KEY,
        user_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
        appointment_id INTEGER REFERENCES appointments(appointment_id) ON DELETE CASCADE,
        notification_type VARCHAR(50) NOT NULL,
        title VARCHAR(255) NOT NULL,
        message TEXT NOT NULL,
        is_read BOOLEAN DEFAULT FALSE,
        read_at TIMESTAMP,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);
CREATE INDEX idx_notifications_created_at ON notifications(created_at DESC);

-- ============================================================================
    -- 14. DOCTOR AVAILABILITY EXCEPTIONS (Holidays, Leaves)
-- ============================================================================

    CREATE TABLE doctor_availability_exceptions (
        exception_id SERIAL PRIMARY KEY,
        doctor_id INTEGER NOT NULL REFERENCES doctors(doctor_id) ON DELETE CASCADE,
        exception_date DATE NOT NULL,
        reason VARCHAR(255),
        is_available BOOLEAN DEFAULT FALSE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT unique_exception UNIQUE(doctor_id, exception_date)
    );

CREATE INDEX idx_exceptions_doctor_id ON doctor_availability_exceptions(doctor_id);
CREATE INDEX idx_exceptions_date ON doctor_availability_exceptions(exception_date);

-- ============================================================================
    -- FUNCTIONS FOR AUDIT TRAIL
            -- ============================================================================

    CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply update_updated_at trigger to all necessary tables
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_doctors_updated_at BEFORE UPDATE ON doctors
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_appointments_updated_at BEFORE UPDATE ON appointments
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_payments_updated_at BEFORE UPDATE ON payments
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_availability_slots_updated_at BEFORE UPDATE ON availability_slots
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_daily_slots_updated_at BEFORE UPDATE ON daily_slots
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
    -- COMMENTS FOR DOCUMENTATION
-- ============================================================================

    COMMENT ON TABLE users IS 'Base table for all system users (patients, doctors, admins)';
COMMENT ON TABLE doctors IS 'Doctor profiles extending users table';
COMMENT ON TABLE appointments IS 'Appointment bookings between patients and doctors';
COMMENT ON TABLE payments IS 'Payment records for appointments (stores amounts in paise to avoid floating point)';
COMMENT ON TABLE reviews IS 'Patient reviews and ratings for doctors';
COMMENT ON COLUMN appointments.consultation_fee_in_paise IS 'Fee stored in paise (smallest currency unit) to avoid floating point errors';
COMMENT ON COLUMN payments.amount_in_paise IS 'Amount stored in paise (1 rupee = 100 paise)';
