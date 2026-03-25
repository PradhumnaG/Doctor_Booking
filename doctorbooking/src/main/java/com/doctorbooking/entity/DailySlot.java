package com.doctorbooking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "daily_slots", indexes = {
        @Index(name = "idx_daily_slots_doctor_id", columnList = "doctor_id"),
        @Index(name = "idx_daily_slots_date", columnList = "slot_date"),
        @Index(name = "idx_daily_slots_available", columnList = "is_available"),
        @Index(name = "idx_daily_slots_doctor_date", columnList = "doctor_id,slot_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailySlot extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "daily_slot_id")
    private Integer dailySlotId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "slot_duration_minutes", nullable = false)
    private Integer slotDurationMinutes = 30;

    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats = 1;

    @Column(name = "booked_seats", nullable = false)
    private Integer bookedSeats = 0;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;
}