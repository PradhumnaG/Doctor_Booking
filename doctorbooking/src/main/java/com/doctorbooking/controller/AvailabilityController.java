package com.doctorbooking.controller;

import com.doctorbooking.entity.DailySlot;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

import com.doctorbooking.dto.AvailabilitySlotDTO;

import com.doctorbooking.service.AvailabilityService;

@Slf4j
@RestController
@RequestMapping("/doctors/{doctorId}/availability")
@RequiredArgsConstructor
@Tag(name = "Availability", description = "APIs for doctor availability management and search")
public class AvailabilityController{

    @Autowired
    private final AvailabilityService availabilityService;

    /**
     * Create availability slot
     * POST /doctors/{id}/availability
     * Doctor creates an availability slot for appointments
     */
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(
            summary = "Create availability slot",
            description = "Doctor creates an availability slot for appointments",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Availability slot created successfully",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AvailabilitySlotDTO.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request or slot not available"),
                    @ApiResponse(responseCode = "403", description = "Unauthorized - Doctor access required")
            }
    )
    public ResponseEntity<AvailabilitySlotDTO> createAvailabilitySlot(
            @PathVariable Integer doctorId,
            @Valid @RequestBody AvailabilitySlotDTO request) {

        log.info("Creating availability slot for doctor: {}", doctorId);
        AvailabilitySlotDTO slot = availabilityService.createAvailabilitySlot(doctorId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(slot);
    }

    /**
     * Get doctor availability slots
     * GET /doctors/{id}/availability
     * Fetch all availability slots for a specific doctor
     */
    @GetMapping
    public ResponseEntity<List<AvailabilitySlotDTO>> getDoctorAvailabilitySlots(
            @PathVariable Integer doctorId) {

        log.info("Fetching availability slots for doctor: {}", doctorId);
        List<AvailabilitySlotDTO> slots = availabilityService.getDoctorAvailabilitySlots(doctorId);
        return ResponseEntity.ok(slots);
    }

    /**
     * Get available slots for a date range
     * GET /doctors/{id}/availability/slots
     * Retrieve daily slots with optional date range filtering
     */
    @GetMapping("/slots")
    public ResponseEntity<List<DailySlot>> getAvailableSlots(
            @PathVariable Integer doctorId,
            @RequestParam LocalDate date,
            @RequestParam(required = false) LocalDate endDate) {

        log.info("Fetching available slots for doctor {} on date: {}", doctorId, date);

        List<DailySlot> slots;
        if (endDate != null) {
            slots = availabilityService.getAvailableSlotsForDateRange(doctorId, date, endDate);
        } else {
            slots = availabilityService.getAvailableSlotsForDate(doctorId, date);
        }

        return ResponseEntity.ok(slots);
    }
}