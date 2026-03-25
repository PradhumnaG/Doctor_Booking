package com.doctorbooking.enums;

/**
 * Enum representing the status of a doctor's registration and verification
 * Used to track the approval workflow for doctors in the system
 */
public enum DoctorStatus {
    PENDING,      // Doctor registration is pending admin approval
    APPROVED,     // Doctor has been approved and verified by admin
    REJECTED,     // Doctor registration has been rejected
    SUSPENDED     // Doctor's account has been suspended
}