package com.tcon.customer_support_service.integration.auth;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auth-user-service")
public interface AuthUserClient {

    @GetMapping("/api/users/{id}")
    Object getUserById(@PathVariable String id);
}