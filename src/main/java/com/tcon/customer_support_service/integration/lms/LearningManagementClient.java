package com.tcon.customer_support_service.integration.lms;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "learning-management-service")
public interface LearningManagementClient {

    @GetMapping("/api/classes/{id}")
    Object getClassById(@PathVariable String id);
}