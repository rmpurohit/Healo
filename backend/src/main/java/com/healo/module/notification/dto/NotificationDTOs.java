package com.healo.module.notification.dto;

import com.healo.module.notification.entity.Notification;
import com.healo.module.notification.entity.Notification.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

public class NotificationDTOs {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotificationResponse {
        private UUID id;
        private NotificationType type;
        private String title;
        private String message;
        private boolean read;
        private String actionUrl;
        private LocalDateTime createdAt;

        public static NotificationResponse fromEntity(Notification notification) {
            return NotificationResponse.builder()
                    .id(notification.getId())
                    .type(notification.getType())
                    .title(notification.getTitle())
                    .message(notification.getMessage())
                    .read(notification.isRead())
                    .actionUrl(notification.getActionUrl())
                    .createdAt(notification.getCreatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnreadCountResponse {
        private long unreadCount;
    }
}
