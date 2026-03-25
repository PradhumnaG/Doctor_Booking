package com.doctorbooking.controller;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import com.doctorbooking.dto.DoctorDTO;
import com.doctorbooking.service.DoctorService;

@Slf4j
@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "APIs for doctor management and search")
public class DoctorController {

    @Autowired
    private final DoctorService doctorService;

    /**
     * Get all approved doctors
     * GET /doctors
     * Retrieve a paginated list of approved doctors, optionally filtered by specialization
     */
    @GetMapping
    @Operation(
            summary = "Get all approved doctors",
            description = "Retrieve a paginated list of approved doctors, optionally filtered by specialization",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of doctors retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))
                    )
            }
    )
    public ResponseEntity<Page<DoctorDTO>> getAllDoctors(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam( defaultValue = "10") int size,
            @Parameter(description = "Filter by specialization (optional)") @RequestParam( required = false) String specialization) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("averageRating").descending());

        Page<DoctorDTO> doctors;
        if (specialization != null && !specialization.isEmpty()) {
            doctors = doctorService.getDoctorsBySpecialization(specialization, pageable);
        } else {
            doctors = doctorService.getAllApprovedDoctors(pageable);
        }

        return ResponseEntity.ok(doctors);
    }

    /**
     * Get pending doctor registrations
     * GET /doctors/pending
     * Retrieve a paginated list of doctors pending approval (Admin only)
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Get pending doctor registrations",
            description = "Retrieve a paginated list of doctors pending approval (Admin only)",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Pending doctors retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))
                    ),
                    @ApiResponse(responseCode = "403", description = "Unauthorized - Admin access required")
            }
    )
    public ResponseEntity<Page<DoctorDTO>> getPendingDoctors(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam( defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by( "createdAt").descending());
        Page<DoctorDTO> doctors = doctorService.getPendingDoctors(pageable);
        return ResponseEntity.ok(doctors);
    }

    /**
     * Get top-rated doctors
     * GET /doctors/top-rated
     * Retrieve a paginated list of doctors sorted by highest ratings
     */
    @GetMapping("/top-rated")
    @Operation(
            summary = "Get top-rated doctors",
            description = "Retrieve a paginated list of doctors sorted by highest ratings",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Top-rated doctors retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))
                    )
            }
    )
    public ResponseEntity<Page<DoctorDTO>> getTopRatedDoctors(
            @Parameter(description = "Page number (0-indexed)") @RequestParam( defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<DoctorDTO> doctors = doctorService.getTopRatedDoctors(pageable);
        return ResponseEntity.ok(doctors);
    }

    /**
     * Get doctor by ID
     * GET /doctors/{id}
     * Retrieve detailed information about a specific doctor
     */
    @GetMapping("/{doctorId}")
    @Operation(
            summary = "Get doctor by ID",
            description = "Retrieve detailed information about a specific doctor",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Doctor found and returned",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DoctorDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Doctor not found")
            }
    )
    public ResponseEntity<DoctorDTO> getDoctorById(
            @Parameter(description = "Doctor ID") @PathVariable Integer doctorId) {

        log.info("Fetching doctor with ID: {}", doctorId);
        DoctorDTO doctor = doctorService.getDoctorById(doctorId);
        return ResponseEntity.ok(doctor);
    }

    /**
     * Approve doctor registration
     * POST /doctors/{id}/approve
     * Approve a doctor's registration and mark as verified (Admin only)
     */
    @PostMapping("/{doctorId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Approve doctor registration",
            description = "Approve a doctor's registration and mark as verified (Admin only)",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Doctor approved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DoctorDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Doctor not found"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized - Admin access required")
            }
    )
    public ResponseEntity<DoctorDTO> approveDoctorRegistration(
            @Parameter(description = "Doctor ID") @PathVariable Integer doctorId,
            @Parameter(description = "Approval reason (optional)") @RequestParam(required = false) String reason) {

        log.info("Approving doctor with ID: {}", doctorId);
        DoctorDTO doctor = doctorService.approveDoctorRegistration(doctorId, reason);
        return ResponseEntity.ok(doctor);
    }

    /**
     * Reject doctor registration
     * POST /doctors/{id}/reject
     * Reject a doctor's registration with a reason (Admin only)
     */
    @PostMapping("/{doctorId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Reject doctor registration",
            description = "Reject a doctor's registration with a reason (Admin only)",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Doctor registration rejected",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DoctorDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Doctor not found"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized - Admin access required")
            }
    )
    public ResponseEntity<DoctorDTO> rejectDoctorRegistration(
            @Parameter(description = "Doctor ID") @PathVariable Integer doctorId,
            @Parameter(description = "Rejection reason") @RequestParam(required = false) String reason) {

        log.info("Rejecting doctor with ID: {}", doctorId);
        DoctorDTO doctor = doctorService.rejectDoctorRegistration(doctorId, reason);
        return ResponseEntity.ok(doctor);
    }
}