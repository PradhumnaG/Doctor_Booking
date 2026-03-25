package com.doctorbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorQualificationDTO {

    private Integer qualificationId;
    private String degree;
    private String institution;
    private Integer yearOfCompletion;
}