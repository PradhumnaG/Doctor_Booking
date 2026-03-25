package com.doctorbooking.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

import com.doctorbooking.dto.AppointmentDTO;
import com.doctorbooking.dto.BookAppointmentRequest;
import com.doctorbooking.service.AppointmentService;
import com.doctorbooking.repository.UserRepository;
import com.doctorbooking.entity.User;

@Slf4j
@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserRepository userRepository;

    /**
     * Book a new appointment
     * POST /appointments
     * Creates a new appointment booking with a doctor (Patient only)
     */
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Book a new appointment",
            description = "Creates a new appointment booking with a doctor (Patient only)",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Appointment booked successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppointmentDTO.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request or slot not available"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized - Patient access required")
            }
    )
    public ResponseEntity<AppointmentDTO> bookAppointment(
            @Valid @RequestBody BookAppointmentRequest request,
            @AuthenticationPrincipal Authentication authentication) {

        log.info("Appointment booking request received");
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Integer patientId = user.getUserId();
        AppointmentDTO appointment = appointmentService.bookAppointment(patientId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    /**
     * Get appointments with pagination
     * GET /appointments
     * Retrieve appointments by patient ID or doctor ID with pagination
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Get appointments",
            description = "Retrieve appointments by patient ID or doctor ID with pagination",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Appointments retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))
                    ),
                    @ApiResponse(responseCode = "403", description = "Either patientId or doctorId must be provided"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized access")
            }
    )
    public ResponseEntity<Page<AppointmentDTO>> getAppointments(
            @Parameter(description = "Patient ID (optional)") @RequestParam(required = false) Integer patientId,
            @Parameter(description = "Doctor ID (optional)") @RequestParam (required = false) Integer doctorId,
            @Parameter(description = "Page number (0-indexed)") @RequestParam( defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam( defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<AppointmentDTO> appointments;

        if (patientId != null) {
            appointments = appointmentService.getPatientAppointments(patientId, pageable);
        } else if (doctorId != null) {
            appointments = appointmentService.getDoctorAppointments(doctorId, pageable);
        } else {
            throw new IllegalArgumentException("Either patientId or doctorId must be provided");
        }
        return ResponseEntity.ok(appointments);
    }

    /**
     * Get appointment by ID
     * GET /appointments/{id}
     * Retrieve detailed information about a specific appointment
     */
    @GetMapping("/{appointmentId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Get appointment by ID",
            description = "Retrieve detailed information about a specific appointment",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Appointment retrieved successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppointmentDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Appointment not found"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized access")
            }
    )
    public ResponseEntity<AppointmentDTO> getAppointmentById(
            @Parameter(description = "Appointment ID") @PathVariable Integer appointmentId) {

        log.info("Fetching appointment with ID: {}", appointmentId);
        AppointmentDTO appointment = appointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(appointment);
    }

    /**
     * Confirm appointment
     * PUT /appointments/{id}/confirm
     * Doctor confirms an appointment (Doctor only)
     */
    @PutMapping("/{appointmentId}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Confirm appointment",
            description = "Doctor confirms an appointment (Doctor only)",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Appointment confirmed successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppointmentDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Appointment not found"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized - Doctor access required")
            }
    )
    public ResponseEntity<AppointmentDTO> confirmAppointment(
            @Parameter(description = "Appointment ID") @PathVariable Integer appointmentId) {

        log.info("Confirming appointment with ID: {}", appointmentId);
        AppointmentDTO appointment = appointmentService.confirmAppointment(appointmentId);
        return ResponseEntity.ok(appointment);
    }

    /**
     * Cancel appointment
     * PUT /appointments/{id}/cancel
     * Cancel an appointment with a reason
     */
    @PutMapping("/{appointmentId}/cancel")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Cancel appointment",
            description = "Cancel an appointment with a reason",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Appointment cancelled successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppointmentDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Appointment not found"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized access")
            }
    )
    public ResponseEntity<AppointmentDTO> cancelAppointment(
            @Parameter(description = "Appointment ID")  @PathVariable Integer appointmentId,
            @Parameter(description = "Cancellation reason") @RequestParam String reason,
            @Parameter(description = "Who is cancelling (PATIENT/DOCTOR/ADMIN)") @RequestParam String cancelledBy) {

        log.info("Cancelling appointment with ID: {}", appointmentId);
        AppointmentDTO appointment = appointmentService.cancelAppointment(appointmentId, reason, cancelledBy);
        return ResponseEntity.ok(appointment);
    }
}
