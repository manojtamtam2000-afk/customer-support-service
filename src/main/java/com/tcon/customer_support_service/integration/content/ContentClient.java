package com.tcon.customer_support_service.integration.content;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Map;

@FeignClient(name = "content-service")
public interface ContentClient {

    @PostMapping("/api/content/resolve-flag")
    void resolveFlag(Map<String, Object> request);
}