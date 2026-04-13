package com.tcon.customer_support_service.scheduler;

import com.tcon.customer_support_service.ticket.entity.SupportTicket;
import com.tcon.customer_support_service.ticket.event.SupportTicketEvent;
import com.tcon.customer_support_service.ticket.event.SupportTicketEventProducer;
import com.tcon.customer_support_service.ticket.repository.SupportTicketRepository;
import com.tcon.customer_support_service.ticket.service.TicketActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SlaScheduler {

    private final SupportTicketRepository repository;
    private final SupportTicketEventProducer eventProducer;

    // 🔥 NEW
    private final TicketActivityService activityService;

    // ⏱ Runs every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void checkSlaBreach() {

        List<SupportTicket> tickets = repository.findAll();

        for (SupportTicket ticket : tickets) {

            // ✅ Check SLA breach
            if (!ticket.isEscalated()
                    && ticket.getSlaDeadline() != null
                    && ticket.getSlaDeadline().isBefore(LocalDateTime.now())) {

                log.warn("🚨 SLA breached for ticket: {}", ticket.getId());

                // ✅ Mark escalated
                ticket.setEscalated(true);
                repository.save(ticket);

                // 🔥 LOG ACTIVITY
                activityService.logActivity(
                        ticket.getId(),
                        "ESCALATED",
                        "Ticket escalated due to SLA breach",
                        "SYSTEM"
                );

                // 🔥 KAFKA EVENT
                publishEscalationEvent(ticket);
            }
        }
    }

    // 📢 Kafka Event for escalation
    private void publishEscalationEvent(SupportTicket ticket) {

        try {
            SupportTicketEvent event = SupportTicketEvent.builder()
                    .eventType("TICKET_ESCALATED")
                    .ticketId(ticket.getId())
                    .userId(ticket.getUserId())
                    .message("Ticket escalated due to SLA breach")
                    .build();

            eventProducer.sendEvent(event);

        } catch (Exception ex) {
            log.warn("Kafka escalation event failed: {}", ex.getMessage());
        }
    }
}