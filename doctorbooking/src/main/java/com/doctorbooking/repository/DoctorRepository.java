package com.doctorbooking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doctorbooking.entity.Doctor;
import com.doctorbooking.enums.DoctorStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    @Query("SELECT d FROM Doctor d WHERE d.user.userId = :userId")
    Optional<Doctor> findByUserId(@Param("userId") Integer userId);

    @Query("SELECT d FROM Doctor d WHERE d.status = :status AND d.deletedAt IS NULL")
    List<Doctor> findByStatus(@Param("status") DoctorStatus status);

    @Query("SELECT d FROM Doctor d WHERE d.status = :status AND d.deletedAt IS NULL")
    Page<Doctor> findByStatus(@Param("status") DoctorStatus status, Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.specialization = :specialization AND d.status = 'APPROVED' AND d.deletedAt IS NULL")
    Page<Doctor> findBySpecialization(@Param("specialization") String specialization, Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.status = 'APPROVED' AND d.deletedAt IS NULL ORDER BY d.averageRating DESC")
    Page<Doctor> findTopRatedDoctors(Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.status = :status AND d.averageRating >= :minRating AND d.deletedAt IS NULL")
    Page<Doctor> findByStatusAndMinRating(@Param("status") DoctorStatus status, @Param("minRating") BigDecimal minRating, Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.deletedAt IS NULL ORDER BY d.createdAt DESC")
    Page<Doctor> findAllPending(Pageable pageable);

    long countByStatus(DoctorStatus status);
}