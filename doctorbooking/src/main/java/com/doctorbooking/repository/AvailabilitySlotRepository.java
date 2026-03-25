package com.doctorbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doctorbooking.entity.AvailabilitySlot;

import java.util.List;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Integer> {

    @Query("SELECT a FROM AvailabilitySlot a WHERE a.doctor.doctorId = :doctorId AND a.isAvailable = true AND a.deletedAt IS NULL")
    List<AvailabilitySlot> findByDoctorIdAndAvailable(@Param("doctorId") Integer doctorId);

    @Query("SELECT a FROM AvailabilitySlot a WHERE a.doctor.doctorId = :doctorId AND a.dayOfWeek = :dayOfWeek AND a.isAvailable = true AND a.deletedAt IS NULL")
    List<AvailabilitySlot> findByDoctorAndDay(@Param("doctorId") Integer doctorId, @Param("dayOfWeek") String dayOfWeek);

    @Query("SELECT a FROM AvailabilitySlot a WHERE a.doctor.doctorId = :doctorId AND a.deletedAt IS NULL")
    List<AvailabilitySlot> findByDoctorId(@Param("doctorId") Integer doctorId);
}