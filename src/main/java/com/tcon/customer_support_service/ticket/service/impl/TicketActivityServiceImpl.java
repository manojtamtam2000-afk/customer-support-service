package com.tcon.customer_support_service.ticket.service.impl;

import com.tcon.customer_support_service.ticket.entity.TicketActivity;
import com.tcon.customer_support_service.ticket.repository.TicketActivityRepository;
import com.tcon.customer_support_service.ticket.service.TicketActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TicketActivityServiceImpl implements TicketActivityService {

    private final TicketActivityRepository repository;

    @Override
    public void logActivity(String ticketId, String action, String description, String performedBy) {

        TicketActivity activity = TicketActivity.builder()
                .ticketId(ticketId)
                .action(action)
                .description(description)
                .performedBy(performedBy)
                .createdAt(LocalDateTime.now())
                .build();

        repository.save(activity);
    }
}