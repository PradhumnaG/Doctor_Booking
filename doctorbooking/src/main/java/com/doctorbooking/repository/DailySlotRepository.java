package com.doctorbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doctorbooking.entity.DailySlot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailySlotRepository extends JpaRepository<DailySlot, Integer> {

    @Query("SELECT d FROM DailySlot d WHERE d.doctor.doctorId = :doctorId AND d.slotDate = :date AND d.isAvailable = true AND d.deletedAt IS NULL ORDER BY d.startTime")
    List<DailySlot> findAvailableSlotsByDoctorAndDate(@Param("doctorId") Integer doctorId, @Param("date") LocalDate date);

    @Query("SELECT d FROM DailySlot d WHERE d.doctor.doctorId = :doctorId AND d.slotDate = :date AND d.deletedAt IS NULL ORDER BY d.startTime")
    List<DailySlot> findByDoctorAndDate(@Param("doctorId") Integer doctorId, @Param("date") LocalDate date);

    @Query("SELECT d FROM DailySlot d WHERE d.doctor.doctorId = :doctorId AND d.slotDate BETWEEN :startDate AND :endDate AND d.isAvailable = true AND d.deletedAt IS NULL ORDER BY d.slotDate, d.startTime")
    List<DailySlot> findAvailableSlotsByDoctorAndDateRange(@Param("doctorId") Integer doctorId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT d FROM DailySlot d WHERE d.dailySlotId = :slotId AND d.deletedAt IS NULL")
    Optional<DailySlot> findByIdAndActive(@Param("slotId") Integer slotId);

    @Query("SELECT d FROM DailySlot d WHERE d.doctor.doctorId = :doctorId AND d.slotDate >= :fromDate AND d.deletedAt IS NULL")
    List<DailySlot> findFutureSlots(@Param("doctorId") Integer doctorId, @Param("fromDate") LocalDate fromDate);
}