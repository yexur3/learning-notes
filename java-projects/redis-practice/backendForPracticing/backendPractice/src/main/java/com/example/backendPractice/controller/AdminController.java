package com.example.backendPractice.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/ping")
    public String adminPing(@AuthenticationPrincipal Jwt jwt) {
        return "Admin access OK: " + jwt.getClaimAsString("preferred_username");
    }

}
