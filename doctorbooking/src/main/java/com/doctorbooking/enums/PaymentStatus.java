package com.doctorbooking.enums;

/**
 * Enum representing the status of a payment transaction
 * Tracks payment lifecycle from initiation to completion or failure
 */
public enum PaymentStatus {
    PENDING,   // Payment is initiated but not yet processed
    SUCCESS,   // Payment has been successfully processed
    FAILED,    // Payment processing has failed
    REFUNDED   // Payment has been refunded to the customer
}