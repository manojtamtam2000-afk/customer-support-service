package com.tcon.customer_support_service.ticket.repository;

import com.tcon.customer_support_service.ticket.entity.TicketActivity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TicketActivityRepository extends MongoRepository<TicketActivity, String> {

    List<TicketActivity> findByTicketId(String ticketId);
}