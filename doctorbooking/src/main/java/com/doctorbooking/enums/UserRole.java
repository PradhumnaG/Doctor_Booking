package com.doctorbooking.enums;

/**
 * Enum representing user roles in the doctor booking application
 * Used for role-based access control and authorization
 */
public enum UserRole {
    PATIENT,  // Regular user who books appointments with doctors
    DOCTOR,   // Healthcare professional who provides appointments
    ADMIN     // Administrator who manages doctors and system settings
}