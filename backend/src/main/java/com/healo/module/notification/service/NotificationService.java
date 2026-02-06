package com.healo.module.notification.service;

import com.healo.module.appointment.entity.Appointment;
import com.healo.module.notification.dto.NotificationDTOs.*;
import com.healo.module.notification.entity.Notification;
import com.healo.module.notification.entity.Notification.NotificationType;
import com.healo.module.notification.repository.NotificationRepository;
import com.healo.module.report.entity.LabReport;
import com.healo.module.report.entity.ReportPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMMM d 'at' HH:mm");

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUnreadNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(UUID notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Transactional
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    // Appointment notifications
    @Transactional
    public void notifyNewAppointmentRequest(Appointment appointment) {
        String formattedDate = appointment.getStartTime().format(DATE_FORMATTER);
        
        Notification notification = Notification.builder()
                .user(appointment.getDoctor().getUser())
                .type(NotificationType.APPOINTMENT_REQUEST)
                .title("New Appointment Request")
                .message(String.format("Patient %s has requested an appointment on %s",
                        appointment.getPatient().getFullName(), formattedDate))
                .actionUrl("/appointments/" + appointment.getId())
                .relatedEntityId(appointment.getId().toString())
                .build();

        notificationRepository.save(notification);
        log.debug("Notification sent for new appointment request: {}", appointment.getId());
    }

    @Transactional
    public void notifyAppointmentConfirmed(Appointment appointment) {
        String formattedDate = appointment.getStartTime().format(DATE_FORMATTER);
        
        Notification notification = Notification.builder()
                .user(appointment.getPatient().getUser())
                .type(NotificationType.APPOINTMENT_CONFIRMED)
                .title("Appointment Confirmed")
                .message(String.format("Your appointment with Dr. %s on %s has been confirmed",
                        appointment.getDoctor().getFullName(), formattedDate))
                .actionUrl("/appointments/" + appointment.getId())
                .relatedEntityId(appointment.getId().toString())
                .build();

        notificationRepository.save(notification);
        log.debug("Notification sent for appointment confirmed: {}", appointment.getId());
    }

    @Transactional
    public void notifyAppointmentCancelled(Appointment appointment, String cancelledBy) {
        String formattedDate = appointment.getStartTime().format(DATE_FORMATTER);
        
        // Notify the other party
        if ("doctor".equals(cancelledBy)) {
            Notification notification = Notification.builder()
                    .user(appointment.getPatient().getUser())
                    .type(NotificationType.APPOINTMENT_CANCELLED)
                    .title("Appointment Cancelled")
                    .message(String.format("Your appointment with Dr. %s on %s has been cancelled",
                            appointment.getDoctor().getFullName(), formattedDate))
                    .actionUrl("/appointments")
                    .relatedEntityId(appointment.getId().toString())
                    .build();
            notificationRepository.save(notification);
        } else {
            Notification notification = Notification.builder()
                    .user(appointment.getDoctor().getUser())
                    .type(NotificationType.APPOINTMENT_CANCELLED)
                    .title("Appointment Cancelled")
                    .message(String.format("Appointment with patient %s on %s has been cancelled",
                            appointment.getPatient().getFullName(), formattedDate))
                    .actionUrl("/appointments")
                    .relatedEntityId(appointment.getId().toString())
                    .build();
            notificationRepository.save(notification);
        }

        log.debug("Notification sent for appointment cancelled: {}", appointment.getId());
    }

    @Transactional
    public void notifyAppointmentAutoCancelled(Appointment appointment) {
        String formattedDate = appointment.getStartTime().format(DATE_FORMATTER);
        
        // Notify patient
        Notification patientNotification = Notification.builder()
                .user(appointment.getPatient().getUser())
                .type(NotificationType.APPOINTMENT_AUTO_CANCELLED)
                .title("Appointment Request Expired")
                .message(String.format("Your appointment request with Dr. %s on %s was automatically cancelled " +
                        "because the doctor did not respond in time",
                        appointment.getDoctor().getFullName(), formattedDate))
                .actionUrl("/doctors/" + appointment.getDoctor().getId())
                .relatedEntityId(appointment.getId().toString())
                .build();
        notificationRepository.save(patientNotification);

        // Notify doctor
        Notification doctorNotification = Notification.builder()
                .user(appointment.getDoctor().getUser())
                .type(NotificationType.APPOINTMENT_AUTO_CANCELLED)
                .title("Appointment Request Expired")
                .message(String.format("Appointment request from %s on %s was automatically cancelled " +
                        "due to no response",
                        appointment.getPatient().getFullName(), formattedDate))
                .actionUrl("/appointments")
                .relatedEntityId(appointment.getId().toString())
                .build();
        notificationRepository.save(doctorNotification);

        log.debug("Notifications sent for auto-cancelled appointment: {}", appointment.getId());
    }

    // Lab report notifications
    @Transactional
    public void notifyNewLabReport(LabReport report) {
        Notification notification = Notification.builder()
                .user(report.getPatient().getUser())
                .type(NotificationType.NEW_LAB_REPORT)
                .title("New Lab Report Available")
                .message(String.format("Lab %s has uploaded a new report: %s",
                        report.getLaboratory().getName(), report.getTitle()))
                .actionUrl("/reports/" + report.getId())
                .relatedEntityId(report.getId().toString())
                .build();

        notificationRepository.save(notification);
        log.debug("Notification sent for new lab report: {}", report.getId());
    }

    @Transactional
    public void notifyReportAccessGranted(ReportPermission permission) {
        Notification notification = Notification.builder()
                .user(permission.getDoctor().getUser())
                .type(NotificationType.REPORT_ACCESS_GRANTED)
                .title("Report Access Granted")
                .message(String.format("Patient %s has granted you access to view their report: %s",
                        permission.getGrantedByPatient().getFullName(),
                        permission.getReport().getTitle()))
                .actionUrl("/reports/" + permission.getReport().getId())
                .relatedEntityId(permission.getReport().getId().toString())
                .build();

        notificationRepository.save(notification);
        log.debug("Notification sent for report access granted: {}", permission.getReport().getId());
    }
}
