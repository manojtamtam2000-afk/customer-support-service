package com.tcon.customer_support_service.ticket.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ticket_activities")
public class TicketActivity {

    @Id
    private String id;

    private String ticketId;

    private String action;     // CREATED, ASSIGNED, STATUS_UPDATED, ESCALATED
    private String description;

    private String performedBy; // support user / system

    private LocalDateTime createdAt;
}