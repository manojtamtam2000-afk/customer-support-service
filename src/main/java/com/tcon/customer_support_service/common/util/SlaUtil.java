package com.tcon.customer_support_service.common.util;

import com.tcon.customer_support_service.common.enums.TicketPriority;

import java.time.LocalDateTime;

public class SlaUtil {

    public static LocalDateTime calculateDeadline(TicketPriority priority) {

        return switch (priority) {
            case LOW -> LocalDateTime.now().plusHours(24);
            case MEDIUM -> LocalDateTime.now().plusHours(12);
            case HIGH -> LocalDateTime.now().plusHours(4);
            case CRITICAL -> LocalDateTime.now().plusHours(1);
        };
    }
}