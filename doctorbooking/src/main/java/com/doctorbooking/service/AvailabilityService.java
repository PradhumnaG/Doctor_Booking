package com.doctorbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;

import com.doctorbooking.dto.AvailabilitySlotDTO;
import com.doctorbooking.entity.AvailabilitySlot;
import com.doctorbooking.entity.DailySlot;
import com.doctorbooking.entity.Doctor;
import com.doctorbooking.enums.DayOfWeek;
import com.doctorbooking.repository.AvailabilitySlotRepository;
import com.doctorbooking.repository.DailySlotRepository;
import com.doctorbooking.repository.DoctorRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityService {

    @Autowired
    private AvailabilitySlotRepository availabilitySlotRepository;

    @Autowired
    private DailySlotRepository dailySlotRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    /**
     * Create availability slot for doctor
     */
    public AvailabilitySlotDTO createAvailabilitySlot(Integer doctorId, AvailabilitySlotDTO dto) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        AvailabilitySlot slot = AvailabilitySlot.builder()
                .doctor(doctor)
                .dayOfWeek(dto.getDayOfWeek())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .slotDurationMinutes(dto.getSlotDurationMinutes())
                .isAvailable(true)
                .maxPatientsPerSlot(dto.getMaxPatientsPerSlot() != null ? dto.getMaxPatientsPerSlot() : 1)
                .build();

        AvailabilitySlot savedSlot = availabilitySlotRepository.save(slot);

        // Generate daily slots for the next 30 days
        generateDailySlotsForWeek(doctorId, dto.getDayOfWeek(), savedSlot);

        log.info("Availability slot created for doctor {}", doctorId);
        return convertToDTO(savedSlot);
    }

    /**
     * Get doctor availability slots
     */
    public List<AvailabilitySlotDTO> getDoctorAvailabilitySlots(Integer doctorId) {
        List<AvailabilitySlot> slots = availabilitySlotRepository.findByDoctorId(doctorId);
        return slots.stream().map(this::convertToDTO).toList();
    }

    /**
     * Get available slots for a specific date
     */
    public List<DailySlot> getAvailableSlotsForDate(Integer doctorId, LocalDate date) {
        return dailySlotRepository.findAvailableSlotsByDoctorAndDate(doctorId, date);
    }

    /**
     * Get available slots for a date range
     */
    public List<DailySlot> getAvailableSlotsForDateRange(Integer doctorId, LocalDate startDate, LocalDate endDate) {
        return dailySlotRepository.findAvailableSlotsByDoctorAndDateRange(doctorId, startDate, endDate);
    }

    /**
     * Generate daily slots for next 30 days
     */
    private void generateDailySlotsForWeek(Integer doctorId, DayOfWeek dayOfWeek, AvailabilitySlot availabilitySlot) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(30);
        List<DailySlot> dailySlots = new ArrayList<>();

        LocalDate currentDate = today;
        while (currentDate.isBefore(endDate)) {
            if (toDayOfWeekEnum(currentDate.getDayOfWeek()) == dayOfWeek) {
                dailySlots.addAll(generateSlotsForDate(doctor, currentDate, availabilitySlot));
            }
            currentDate = currentDate.plusDays(1);
        }

        if (!dailySlots.isEmpty()) {
            dailySlotRepository.saveAll(dailySlots);
        }
    }

    /**
     * Generate slots for a specific date
     */
    private List<DailySlot> generateSlotsForDate(Doctor doctor, LocalDate date, AvailabilitySlot availabilitySlot) {
        List<DailySlot> slots = new ArrayList<>();
        LocalTime currentTime = availabilitySlot.getStartTime();

        while (currentTime.isBefore(availabilitySlot.getEndTime())) {
            LocalTime slotEndTime = currentTime.plusMinutes(availabilitySlot.getSlotDurationMinutes());

            DailySlot dailySlot = DailySlot.builder()
                    .doctor(doctor)
                    .slotDate(date)
                    .startTime(currentTime)
                    .endTime(slotEndTime)
                    .slotDurationMinutes(availabilitySlot.getSlotDurationMinutes())
                    .availableSeats(availabilitySlot.getMaxPatientsPerSlot())
                    .bookedSeats(0)
                    .isAvailable(true)
                    .build();

            slots.add(dailySlot);
            currentTime = slotEndTime;
        }

        return slots;
    }

    /**
     * Convert AvailabilitySlot to DTO
     */
    private AvailabilitySlotDTO convertToDTO(AvailabilitySlot slot) {
        return AvailabilitySlotDTO.builder()
                .slotId(slot.getSlotId())
                .dayOfWeek(slot.getDayOfWeek())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .slotDurationMinutes(slot.getSlotDurationMinutes())
                .isAvailable(slot.getIsAvailable())
                .maxPatientsPerSlot(slot.getMaxPatientsPerSlot())
                .build();
    }

/*    *//**
     * Convert DailySlot to DTO
     *//*
    private DailySlot convertToDailySlotDTO(DailySlot slot) {
        return DailySlotDTO.builder()
                .slotId(slot.getDailySlotId())
                .dayOfWeek(slot.getDayOfWeek())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .slotDurationMinutes(slot.getSlotDurationMinutes())
                .availableSeats(slot.getAvailableSeats())
                .bookedSeats(slot.getBookedSeats())
                .isAvailable(slot.getIsAvailable())
                .build();
    }*/

    /**
     * Convert Java DayOfWeek to custom DayOfWeek enum
     */
    private DayOfWeek toDayOfWeekEnum(java.time.DayOfWeek javaDayOfWeek) {
        return switch (javaDayOfWeek) {
            case MONDAY -> DayOfWeek.MONDAY;
            case TUESDAY -> DayOfWeek.TUESDAY;
            case WEDNESDAY -> DayOfWeek.WEDNESDAY;
            case THURSDAY -> DayOfWeek.THURSDAY;
            case FRIDAY -> DayOfWeek.FRIDAY;
            case SATURDAY -> DayOfWeek.SATURDAY;
            case SUNDAY -> DayOfWeek.SUNDAY;
        };
    }
}