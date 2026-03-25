package com.doctorbooking.enums;

/**
 * Enum representing the status of an appointment
 * Tracks the lifecycle of appointments from booking to completion or cancellation
 */
public enum AppointmentStatus {
    PENDING,      // Appointment is booked but not yet confirmed by doctor
    CONFIRMED,    // Doctor has confirmed the appointment
    COMPLETED,    // Appointment has been completed/finished
    CANCELLED,    // Appointment has been cancelled
    NO_SHOW       // Patient did not show up for the appointment
}