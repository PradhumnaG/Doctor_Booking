package com.doctorbooking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doctorbooking.entity.Appointment;
import com.doctorbooking.enums.AppointmentStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    @Query("SELECT a FROM Appointment a WHERE a.patient.userId = :patientId AND a.deletedAt IS NULL ORDER BY a.appointmentDate DESC")
    Page<Appointment> findByPatientId(@Param("patientId") Integer patientId, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.doctorId = :doctorId AND a.deletedAt IS NULL ORDER BY a.appointmentDate DESC")
    Page<Appointment> findByDoctorId(@Param("doctorId") Integer doctorId, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.doctorId = :doctorId AND a.appointmentDate = :date AND a.deletedAt IS NULL")
    List<Appointment> findByDoctorAndDate(@Param("doctorId") Integer doctorId, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a WHERE a.status = :status AND a.deletedAt IS NULL")
    Page<Appointment> findByStatus(@Param("status") AppointmentStatus status, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.patient.userId = :patientId AND a.status = :status AND a.deletedAt IS NULL")
    List<Appointment> findByPatientIdAndStatus(@Param("patientId") Integer patientId, @Param("status") AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.doctorId = :doctorId AND a.appointmentDate BETWEEN :startDate AND :endDate AND a.deletedAt IS NULL")
    List<Appointment> findDoctorAndDateRange(@Param("doctorId") Integer doctorId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.doctorId = :doctorId AND a.status = 'COMPLETED'")
    long countCompletedByDoctor(@Param("doctorId") Integer doctorId);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.patient.userId = :patientId AND a.status = 'COMPLETED'")
    long countCompletedByPatient(@Param("patientId") Integer patientId);

    Optional<Appointment> findByAppointmentIdAndDeletedAtIsNull(Integer appointmentId);
}