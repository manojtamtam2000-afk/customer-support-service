package com.tcon.customer_support_service.integration.communication.dto;

import lombok.Data;

@Data
public class MessageSendRequest {
    private String receiverId;
    private String content;
}