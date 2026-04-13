package com.tcon.customer_support_service.ticket.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportTicketEventProducer {

    private final KafkaTemplate<String, SupportTicketEvent> kafkaTemplate;

    private static final String TOPIC = "support-ticket-events";

    public void sendEvent(SupportTicketEvent event) {
        log.info("Sending event: {}", event);
        kafkaTemplate.send(TOPIC, event);
    }
}