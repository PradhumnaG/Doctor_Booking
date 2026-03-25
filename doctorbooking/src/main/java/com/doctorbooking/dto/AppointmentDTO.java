package com.doctorbooking.dto;

import com.doctorbooking.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {

    private Integer appointmentId;
    private Integer patientId;
    private Integer doctorId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private LocalTime endTime;
    private AppointmentStatus status;
    private Integer consultationFeeInPaise;
    private String notes;
    private String cancellationReason;
    private String cancelledBy;
    private LocalDateTime cancelledAt;
    private Boolean isReminderSent;
    private LocalDateTime createdAt;
}