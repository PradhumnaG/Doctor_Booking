package com.doctorbooking.service;

import com.doctorbooking.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import com.doctorbooking.dto.DoctorDTO;
import com.doctorbooking.entity.Doctor;
import com.doctorbooking.entity.User;
import com.doctorbooking.enums.DoctorStatus;
import com.doctorbooking.repository.DoctorRepository;
import com.doctorbooking.repository.UserRepository;

import java.time.LocalDateTime;

@Slf4j
@Service
@Transactional
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get all approved doctors with pagination
     */
    public Page<DoctorDTO> getAllApprovedDoctors(Pageable pageable) {
        Page<Doctor> doctors = doctorRepository.findByStatus(DoctorStatus.APPROVED, pageable);
        return doctors.map(this::convertToDTO);
    }

    /**
     * Get doctors by specialization
     */
    public Page<DoctorDTO> getDoctorsBySpecialization(String specialization, Pageable pageable) {
        Page<Doctor> doctors = doctorRepository.findBySpecialization(specialization, pageable);
        return doctors.map(this::convertToDTO);
    }

    /**
     * Get top-rated doctors
     */
    public Page<DoctorDTO> getTopRatedDoctors(Pageable pageable) {
        Page<Doctor> doctors = doctorRepository.findTopRatedDoctors(pageable);
        return doctors.map(this::convertToDTO);
    }

    /**
     * Get doctor by ID
     */
    public DoctorDTO getDoctorById(Integer doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        return convertToDTO(doctor);
    }

    /**
     * Get pending doctors (Admin only)
     */
    public Page<DoctorDTO> getPendingDoctors(Pageable pageable) {
        Page<Doctor> doctors = doctorRepository.findByStatus(DoctorStatus.PENDING, pageable);
        return doctors.map(this::convertToDTO);
    }

    /**
     * Approve doctor registration
     */
    public DoctorDTO approveDoctorRegistration(Integer doctorId, String reason) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        doctor.setStatus(DoctorStatus.APPROVED);
        doctor.setApprovalDate(LocalDateTime.now());
        doctor.setVerifiedBadge(true);

        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor {} approved", doctorId);

        return convertToDTO(savedDoctor);
    }

    /**
     * Reject doctor registration
     */
    public DoctorDTO rejectDoctorRegistration(Integer doctorId, String rejectionReason) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        doctor.setStatus(DoctorStatus.REJECTED);
        doctor.setRejectionReason(rejectionReason);

        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor {} rejected", doctorId);

        return convertToDTO(savedDoctor);
    }

    /**
     * Convert Doctor entity to DTO
     */
    private DoctorDTO convertToDTO(Doctor doctor) {
        return DoctorDTO.builder()
                .doctorId(doctor.getDoctorId())
                .user(convertUserToDTO(doctor.getUser()))
                .licenseNumber(doctor.getLicenseNumber())
                .specialization(doctor.getSpecialization())
                .bio(doctor.getBio())
                .yearsOfExperience(doctor.getYearsOfExperience())
                .consultationFeeInPaise(doctor.getConsultationFeeInPaise())
                .status(doctor.getStatus())
                .verifiedBadge(doctor.getVerifiedBadge())
                .averageRating(doctor.getAverageRating())
                .totalReviews(doctor.getTotalReviews())
                .totalAppointments(doctor.getTotalAppointments())
                .approvalDate(doctor.getApprovalDate())
                .build();
    }

    /**
     * Convert User entity to DTO
     */
    private UserDTO convertUserToDTO(User user) {
        return UserDTO.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .fullName(user.getFullName())
                .role(user.getRole())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isActive(user.getIsActive())
                .emailVerified(user.getEmailVerified())
                .phoneVerified(user.getPhoneVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }
}