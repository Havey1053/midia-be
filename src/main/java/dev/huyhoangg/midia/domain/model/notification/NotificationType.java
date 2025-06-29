package dev.huyhoangg.midia.domain.model.notification;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationType {
    FOLLOW("FOLLOW"),
    LIKE("LIKE"),
    COMMENT("COMMENT"),
    MENTION("MENTION");

    private final String value;
} 