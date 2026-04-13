package com.tcon.customer_support_service.ticket.service;

public interface TicketActivityService {

    void logActivity(String ticketId, String action, String description, String performedBy);
}