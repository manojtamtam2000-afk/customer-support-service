package com.tcon.customer_support_service.ticket.service.impl;

import com.tcon.customer_support_service.common.enums.TicketStatus;
import com.tcon.customer_support_service.common.enums.TicketType;
import com.tcon.customer_support_service.common.enums.UserRole;
import com.tcon.customer_support_service.common.exception.ResourceNotFoundException;
import com.tcon.customer_support_service.common.util.SlaUtil;
import com.tcon.customer_support_service.integration.auth.AuthUserClient;
import com.tcon.customer_support_service.integration.communication.CommunicationClient;
import com.tcon.customer_support_service.integration.communication.dto.MessageSendRequest;
import com.tcon.customer_support_service.integration.lms.LearningManagementClient;
import com.tcon.customer_support_service.integration.content.ContentClient;
import com.tcon.customer_support_service.ticket.entity.SupportTicket;
import com.tcon.customer_support_service.ticket.event.SupportTicketEvent;
import com.tcon.customer_support_service.ticket.event.SupportTicketEventProducer;
import com.tcon.customer_support_service.ticket.repository.SupportTicketRepository;
import com.tcon.customer_support_service.ticket.service.SupportTicketService;
import com.tcon.customer_support_service.ticket.service.TicketActivityService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportTicketServiceImpl implements SupportTicketService {

    private final SupportTicketRepository repository;

    private final AuthUserClient authUserClient;
    private final CommunicationClient communicationClient;
    private final LearningManagementClient learningManagementClient;
    private final ContentClient contentClient;
    private final SupportTicketEventProducer eventProducer;

    private final TicketActivityService activityService;

    // 🎯 CREATE TICKET
    @Override
    public SupportTicket createTicket(SupportTicket ticket) {

        // ✅ 1. Validate user
        validateUser(ticket.getUserId());

        // ✅ 2. Conditional integrations
        handleConditionalIntegrations(ticket);

        // ✅ 3. Defaults
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());

        // ✅ 4. SLA
        ticket.setSlaDeadline(SlaUtil.calculateDeadline(ticket.getPriority()));
        ticket.setEscalated(false);

        SupportTicket savedTicket = repository.save(ticket);

        // 🔥 5. Send message to support
        sendMessageToSupport(savedTicket);

        // 🔥 6. Log activity
        activityService.logActivity(
                savedTicket.getId(),
                "CREATED",
                "Ticket created by user",
                ticket.getUserId()
        );

        // ✅ 7. Kafka Event
        publishTicketCreatedEvent(savedTicket);

        return savedTicket;
    }

    // 🔐 AUTH
    @CircuitBreaker(name = "authService")
    @Retry(name = "authService")
    public void validateUser(String userId) {
        authUserClient.getUserById(userId);
    }

    // 💬 SEND MESSAGE (FIXED)
    @CircuitBreaker(name = "communicationService", fallbackMethod = "messageFallback")
    @Retry(name = "communicationService")
    public void sendMessageToSupport(SupportTicket ticket) {

        try {
            MessageSendRequest request = new MessageSendRequest();
            request.setReceiverId("SUPPORT_USER_ID"); // TODO: dynamic
            request.setContent("New Ticket Created: " + ticket.getSubject());

            communicationClient.sendMessage(
                    ticket.getUserId(),
                    UserRole.STUDENT, // TODO: dynamic role
                    request
            );

        } catch (Exception ex) {
            log.warn("Message send failed: {}", ex.getMessage());
        }
    }

    public void messageFallback(SupportTicket ticket, Throwable ex) {
        log.warn("Communication service fallback triggered: {}", ex.getMessage());
    }

    // 🔁 CONDITIONAL
    private void handleConditionalIntegrations(SupportTicket ticket) {

        if (ticket.getType() == null) return;

        switch (ticket.getType()) {

            case TECHNICAL -> {
                try {
                    learningManagementClient.getClassById("class-id");
                } catch (Exception ex) {
                    log.warn("LMS service failed: {}", ex.getMessage());
                }
            }

            case CONTENT_FLAG -> {
                try {
                    contentClient.resolveFlag(
                            java.util.Map.of(
                                    "userId", ticket.getUserId(),
                                    "issue", "Content flagged from support"
                            )
                    );
                } catch (Exception ex) {
                    log.warn("Content service failed: {}", ex.getMessage());
                }
            }

            default -> {}
        }
    }

    // 📢 KAFKA
    private void publishTicketCreatedEvent(SupportTicket ticket) {

        try {
            SupportTicketEvent event = SupportTicketEvent.builder()
                    .eventType("TICKET_CREATED")
                    .ticketId(ticket.getId())
                    .userId(ticket.getUserId())
                    .message("Your support ticket has been created")
                    .build();

            eventProducer.sendEvent(event);

        } catch (Exception ex) {
            log.warn("Kafka publish failed: {}", ex.getMessage());
        }
    }

    // 🎯 GET USER TICKETS
    @Override
    public List<SupportTicket> getTicketsByUser(String userId) {
        return repository.findByUserId(userId);
    }

    // 🎯 GET SUPPORT USER TICKETS
    @Override
    public List<SupportTicket> getTicketsBySupportUser(String supportUserId) {
        return repository.findByAssignedSupportUserId(supportUserId);
    }

    // 🎯 ASSIGN
    @Override
    public SupportTicket assignTicket(String ticketId, String supportUserId) {

        SupportTicket ticket = repository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found with id: " + ticketId)
                );

        ticket.setAssignedSupportUserId(supportUserId);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.setUpdatedAt(LocalDateTime.now());

        SupportTicket updated = repository.save(ticket);

        activityService.logActivity(
                ticketId,
                "ASSIGNED",
                "Assigned to support user: " + supportUserId,
                supportUserId
        );

        return updated;
    }

    // 🎯 UPDATE STATUS
    @Override
    public SupportTicket updateStatus(String ticketId, String status) {

        SupportTicket ticket = repository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Ticket not found with id: " + ticketId)
                );

        TicketStatus newStatus;

        try {
            newStatus = TicketStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid ticket status: " + status);
        }

        ticket.setStatus(newStatus);
        ticket.setUpdatedAt(LocalDateTime.now());

        SupportTicket updated = repository.save(ticket);

        activityService.logActivity(
                ticketId,
                "STATUS_UPDATED",
                "Status changed to: " + newStatus,
                "SYSTEM"
        );

        return updated;
    }
}