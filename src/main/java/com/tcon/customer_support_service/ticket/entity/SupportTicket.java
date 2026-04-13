package com.tcon.customer_support_service.ticket.entity;

import com.tcon.customer_support_service.common.enums.TicketPriority;
import com.tcon.customer_support_service.common.enums.TicketStatus;
import com.tcon.customer_support_service.common.enums.TicketType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "support_tickets")
public class SupportTicket {

    @Id
    private String id;

    // 👤 User who created the ticket
    private String userId;

    // 📝 Basic details
    private String subject;
    private String description;

    // 📊 Ticket classification
    private TicketStatus status;
    private TicketPriority priority;
    private TicketType type;

    // 👨‍💼 Assigned customer support user
    private String assignedSupportUserId;

    // 💬 Chat reference (from communication-service)
    private String chatId;

    // ⏱ Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 🚨 SLA SYSTEM (NEW)
    private LocalDateTime slaDeadline;   // when ticket should be resolved
    private boolean escalated;           // whether escalated or not
}