package com.tcon.customer_support_service.ticket.dto.response;

import com.tcon.customer_support_service.common.enums.TicketPriority;
import com.tcon.customer_support_service.common.enums.TicketStatus;
import com.tcon.customer_support_service.common.enums.TicketType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TicketResponse {

    private String id;
    private String userId;

    private String subject;
    private String description;

    private TicketStatus status;
    private TicketPriority priority;
    private TicketType type;

    private String assignedSupportUserId;
    private String chatId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}