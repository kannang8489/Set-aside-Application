package com.darts.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/")
    public Map<String, String> home() {
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Server is running");
        return response;
    }

    @GetMapping("/test")
    public Map<String, Object> testDatabase() {
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        try {
            String timestamp = jdbcTemplate.queryForObject("SELECT NOW()::text", String.class);
            response.put("success", true);
            response.put("timestamp", timestamp);
            return response;
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return response;
        }
    }
}
