package com.tcon.customer_support_service.ticket.mapper;

import com.tcon.customer_support_service.ticket.dto.request.CreateTicketRequest;
import com.tcon.customer_support_service.ticket.dto.response.TicketResponse;
import com.tcon.customer_support_service.ticket.entity.SupportTicket;

import java.time.LocalDateTime;

public class TicketMapper {

    // ✅ REQUEST → ENTITY
    public static SupportTicket toEntity(CreateTicketRequest request) {
        return SupportTicket.builder()
                // ❌ REMOVE userId from here
                .subject(request.getSubject())
                .description(request.getDescription())
                .priority(request.getPriority())
                .type(request.getType())
                .build();
    }

    // ✅ ENTITY → RESPONSE
    public static TicketResponse toResponse(SupportTicket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .userId(ticket.getUserId())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .type(ticket.getType())
                .assignedSupportUserId(ticket.getAssignedSupportUserId())
                .chatId(ticket.getChatId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }
}