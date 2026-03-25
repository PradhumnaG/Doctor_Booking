package com.doctorbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import com.doctorbooking.dto.AppointmentDTO;
import com.doctorbooking.dto.BookAppointmentRequest;
import com.doctorbooking.entity.Appointment;
import com.doctorbooking.entity.Doctor;
import com.doctorbooking.entity.DailySlot;
import com.doctorbooking.entity.User;
import com.doctorbooking.enums.AppointmentStatus;
import com.doctorbooking.repository.AppointmentRepository;
import com.doctorbooking.repository.DoctorRepository;
import com.doctorbooking.repository.UserRepository;
import com.doctorbooking.repository.DailySlotRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@Transactional
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailySlotRepository dailySlotRepository;

    /**
     * Book a new appointment for a patient
     */
    public AppointmentDTO bookAppointment(Integer patientId, BookAppointmentRequest request) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        List<DailySlot> availableSlots = dailySlotRepository.findAvailableSlotsByDoctorAndDate(
                request.getDoctorId(), request.getAppointmentDate());

        DailySlot selectedSlot = availableSlots.stream()
                .filter(slot -> slot.getStartTime().equals(request.getAppointmentTime()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Selected slot not available"));

        LocalTime endTime = request.getAppointmentTime().plusMinutes(selectedSlot.getSlotDurationMinutes());

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .dailySlot(selectedSlot)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .endTime(endTime)
                .status(AppointmentStatus.PENDING)
                .consultationFeeInPaise(doctor.getConsultationFeeInPaise())
                .notes(request.getNotes())
                .isReminderSent(false)
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Free up the slot
        if (appointment.getDailySlot() != null) {
            DailySlot slot = appointment.getDailySlot();
            slot.setBookedSeats(Math.max(0, slot.getBookedSeats() - 1));
            if (slot.getBookedSeats() >= slot.getAvailableSeats()) {
                slot.setIsAvailable(false);
            }
            dailySlotRepository.save(slot);
        }

        log.info("Appointment {} booked", savedAppointment.getAppointmentId());
        return convertToDTO(savedAppointment);
    }

    /**
     * Get appointments for a patient
     */
    public Page<AppointmentDTO> getPatientAppointments(Integer patientId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByPatientId(patientId, pageable);
        return appointments.map(this::convertToDTO);
    }

    /**
     * Get appointments for a doctor
     */
    public Page<AppointmentDTO> getDoctorAppointments(Integer doctorId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId, pageable);
        return appointments.map(this::convertToDTO);
    }

    /**
     * Get appointment by ID
     */
    public AppointmentDTO getAppointmentById(Integer appointmentId) {
        Appointment appointment = appointmentRepository.findByAppointmentIdAndDeletedAtIsNull(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        return convertToDTO(appointment);
    }

    /**
     * Confirm an appointment (Doctor only)
     */
    public AppointmentDTO confirmAppointment(Integer appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        Appointment savedAppointment = appointmentRepository.save(appointment);

        log.info("Appointment {} confirmed", appointmentId);
        return convertToDTO(savedAppointment);
    }

    /**
     * Cancel an appointment with reason
     */
    public AppointmentDTO cancelAppointment(Integer appointmentId, String reason, String cancelledBy) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot cancel this appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(reason);
        appointment.setCancelledBy(cancelledBy);
        appointment.setCancelledAt(LocalDateTime.now());

        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Free up the slot
        if (appointment.getDailySlot() != null) {
            DailySlot slot = appointment.getDailySlot();
            slot.setBookedSeats(Math.max(0, slot.getBookedSeats() - 1));
            slot.setIsAvailable(true);
            dailySlotRepository.save(slot);
        }

        log.info("Appointment {} cancelled", appointmentId);
        return convertToDTO(savedAppointment);
    }

    /**
     * Get upcoming appointments for a doctor on a specific date
     */
    public List<AppointmentDTO> getUpcomingAppointmentsForDoctor(Integer doctorId, LocalDate date) {
        List<Appointment> appointments = appointmentRepository.findByDoctorAndDate(doctorId, date);
        return appointments.stream().map(this::convertToDTO).toList();
    }

    /**
     * Convert Appointment entity to DTO
     */
    private AppointmentDTO convertToDTO(Appointment appointment) {
        return AppointmentDTO.builder()
                .appointmentId(appointment.getAppointmentId())
                .patientId(appointment.getPatient().getUserId())
                .doctorId(appointment.getDoctor().getDoctorId())
                .appointmentDate(appointment.getAppointmentDate())
                .appointmentTime(appointment.getAppointmentTime())
                .endTime(appointment.getEndTime())
                .status(appointment.getStatus())
                .consultationFeeInPaise(appointment.getConsultationFeeInPaise())
                .notes(appointment.getNotes())
                .cancellationReason(appointment.getCancellationReason())
                .cancelledBy(appointment.getCancelledBy())
                .cancelledAt(appointment.getCancelledAt())
                .isReminderSent(appointment.getIsReminderSent())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}