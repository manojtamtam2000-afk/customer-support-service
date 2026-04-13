package com.tcon.customer_support_service.ticket.service;

import com.tcon.customer_support_service.ticket.entity.SupportTicket;

import java.util.List;

public interface SupportTicketService {

    SupportTicket createTicket(SupportTicket ticket);

    List<SupportTicket> getTicketsByUser(String userId);

    List<SupportTicket> getTicketsBySupportUser(String supportUserId);

    SupportTicket assignTicket(String ticketId, String supportUserId);

    SupportTicket updateStatus(String ticketId, String status);
}