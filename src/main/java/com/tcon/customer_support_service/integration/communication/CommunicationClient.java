package com.tcon.customer_support_service.integration.communication;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import com.tcon.customer_support_service.common.enums.UserRole;
import com.tcon.customer_support_service.integration.communication.dto.MessageDto;
import com.tcon.customer_support_service.integration.communication.dto.MessageSendRequest;

@FeignClient(name = "communication-service")
public interface CommunicationClient {

    @PostMapping("/api/messages")
    MessageDto sendMessage(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") UserRole role, // ✅ enum instead of String
            @RequestBody MessageSendRequest request
    );
}