package com.doctorbooking.dto;

import com.doctorbooking.enums.DoctorStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorDTO {

    private Integer doctorId;
    private UserDTO user;
    private String licenseNumber;
    private String specialization;
    private String bio;
    private Integer yearsOfExperience;
    private Integer consultationFeeInPaise;
    private DoctorStatus status;
    private Boolean verifiedBadge;
    private BigDecimal averageRating;
    private Integer totalReviews;
    private Integer totalAppointments;
    private LocalDateTime approvalDate;
    private List<DoctorQualificationDTO> qualifications;
}