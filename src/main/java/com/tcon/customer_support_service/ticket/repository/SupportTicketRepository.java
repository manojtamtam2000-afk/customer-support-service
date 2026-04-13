package com.tcon.customer_support_service.ticket.repository;

import com.tcon.customer_support_service.ticket.entity.SupportTicket;
import com.tcon.customer_support_service.common.enums.TicketStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SupportTicketRepository extends MongoRepository<SupportTicket, String> {

    // 🔍 Get all tickets created by a user
    List<SupportTicket> findByUserId(String userId);

    // 🔍 Get tickets by status
    List<SupportTicket> findByStatus(TicketStatus status);

    // 🔍 Get tickets assigned to a support user
    List<SupportTicket> findByAssignedSupportUserId(String supportUserId);

    // 🔍 Combined query (very useful in dashboards)
    List<SupportTicket> findByAssignedSupportUserIdAndStatus(
            String supportUserId,
            TicketStatus status
    );
}