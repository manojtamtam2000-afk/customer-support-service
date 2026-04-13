package com.tcon.customer_support_service.ticket.dto.request;

import com.tcon.customer_support_service.common.enums.TicketPriority;
import com.tcon.customer_support_service.common.enums.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTicketRequest {

    // ❌ COMPLETELY REMOVE userId

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Priority is required")
    private TicketPriority priority;

    @NotNull(message = "Type is required")
    private TicketType type;
}