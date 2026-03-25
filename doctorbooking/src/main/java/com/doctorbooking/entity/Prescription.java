package com.doctorbooking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "prescriptions", indexes = {
        @Index(name = "idx_prescriptions_appointment_id", columnList = "appointment_id"),
        @Index(name = "idx_prescriptions_doctor_id", columnList = "doctor_id"),
        @Index(name = "idx_prescriptions_patient_id", columnList = "patient_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prescription_id")
    private Integer prescriptionId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @Column(name = "prescription_text", nullable = false, columnDefinition = "TEXT")
    private String prescriptionText;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_digital_signed", nullable = false)
    private Boolean isDigitalSigned = false;
}