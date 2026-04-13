package com.tcon.customer_support_service.ticket.controller;

import com.tcon.customer_support_service.common.enums.TicketStatus;
import com.tcon.customer_support_service.common.exception.UnauthorizedException;
import com.tcon.customer_support_service.common.security.SecurityUtil;
import com.tcon.customer_support_service.ticket.dto.request.CreateTicketRequest;
import com.tcon.customer_support_service.common.enums.TicketType;
import com.tcon.customer_support_service.common.enums.TicketPriority;
import com.tcon.customer_support_service.ticket.dto.response.TicketResponse;
import com.tcon.customer_support_service.ticket.entity.SupportTicket;
import com.tcon.customer_support_service.ticket.mapper.TicketMapper;
import com.tcon.customer_support_service.ticket.service.SupportTicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/support/tickets")
@RequiredArgsConstructor
public class SupportTicketController {

    private final SupportTicketService service;
    private final SecurityUtil securityUtil;

    // 🎯 1. CREATE TICKET (FIXED 🔥)
    @PostMapping
    public TicketResponse createTicket(@Valid @RequestBody CreateTicketRequest request) {

        log.info("🚀 Create Ticket API called");

        if (!securityUtil.isEndUser()) {
            throw new UnauthorizedException("Only students, teachers, or parents can create tickets");
        }

        SupportTicket ticket = TicketMapper.toEntity(request);

        // 🔥🔥🔥 CHANGE #1 (CRITICAL SECURITY FIX)
        // ❌ BEFORE: userId came from request (unsafe)
        // ✅ NOW: always take userId from JWT
        ticket.setUserId(securityUtil.getUserId());

        TicketResponse response = TicketMapper.toResponse(service.createTicket(ticket));

        log.info("✅ Ticket created successfully: {}", response.getId());

        return response;
    }

    // 🎯 2. GET USER TICKETS (ALREADY CORRECT ✅)
    @GetMapping("/user/{userId}")
    public List<TicketResponse> getTicketsByUser(@PathVariable String userId) {

        // 🔥 CHANGE #2 (you already had this - good)
        // Ensures user can ONLY access their own tickets
        if (!userId.equals(securityUtil.getUserId())) {
            throw new UnauthorizedException("You can only view your own tickets");
        }

        return service.getTicketsByUser(userId)
                .stream()
                .map(TicketMapper::toResponse)
                .toList();
    }

    // 🎯 3. GET SUPPORT USER TICKETS
    @GetMapping("/support/{supportUserId}")
    public List<TicketResponse> getTicketsBySupportUser(@PathVariable String supportUserId) {

        if (!securityUtil.isCustomerSupport()) {
            throw new UnauthorizedException("Only customer support can view assigned tickets");
        }

        return service.getTicketsBySupportUser(supportUserId)
                .stream()
                .map(TicketMapper::toResponse)
                .toList();
    }

    // 🎯 4. ASSIGN TICKET
    @PutMapping("/{ticketId}/assign/{supportUserId}")
    public TicketResponse assignTicket(@PathVariable String ticketId,
                                       @PathVariable String supportUserId) {

        if (!securityUtil.isCustomerSupport()) {
            throw new UnauthorizedException("Only customer support can assign tickets");
        }

        return TicketMapper.toResponse(
                service.assignTicket(ticketId, supportUserId)
        );
    }

    // 🎯 5. UPDATE STATUS
    @PutMapping("/{ticketId}/status")
    public TicketResponse updateStatus(@PathVariable String ticketId,
                                       @RequestParam String status) {

        TicketStatus newStatus;

        try {
            newStatus = TicketStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid ticket status: " + status);
        }

        // 🔥 ADMIN ONLY → RESOLVE / CLOSE
        if (newStatus == TicketStatus.RESOLVED || newStatus == TicketStatus.CLOSED) {

            if (!securityUtil.isSupportAdmin()) {
                throw new UnauthorizedException("Only admin can resolve or close tickets");
            }

        } else {
            // 🔥 CUSTOMER SUPPORT → other updates
            if (!securityUtil.isCustomerSupport()) {
                throw new UnauthorizedException("Only customer support can update ticket status");
            }
        }

        return TicketMapper.toResponse(
                service.updateStatus(ticketId, status)
        );
    }
}