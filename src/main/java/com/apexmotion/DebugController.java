package com.apexmotion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
class DebugController {
    @GetMapping("/api/test-auth")
    public Object testAuth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
