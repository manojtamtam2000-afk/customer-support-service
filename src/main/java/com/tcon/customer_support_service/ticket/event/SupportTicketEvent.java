package com.tcon.customer_support_service.ticket.event;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketEvent {

    private String eventType;
    private String ticketId;
    private String userId;
    private String message;
}