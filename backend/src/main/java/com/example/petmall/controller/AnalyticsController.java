package com.example.petmall.controller;

import com.example.petmall.model.BehaviorEventRequest;
import com.example.petmall.model.User;
import com.example.petmall.service.AnalyticsService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @PostMapping("/api/analytics/events")
    public ResponseEntity<Map<String, Object>> track(@RequestBody BehaviorEventRequest request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        Long customerId = user != null && user.isCustomer() ? user.getId() : null;
        analyticsService.trackFrontendEvent(customerId, request);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
