package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.service.AuthService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class ApiAuthController {
    private final AuthService authService;

    public ApiAuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpSession session) {
        User user = WebUtil.currentUser(session);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("authenticated", user != null);
        result.put("user", sanitize(user));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request, HttpSession session) {
        User user = authService.login(request.get("username"), request.get("password"));
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户名或密码错误，或账号已被禁用。"));
        }
        session.setAttribute("loginUser", user);
        return ResponseEntity.ok(Map.of("success", true, "user", sanitize(user)));
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> request) {
        try {
            String error = authService.register(
                    request.get("username"),
                    request.get("password"),
                    request.get("displayName"),
                    request.get("phone"),
                    request.getOrDefault("role", "CUSTOMER"),
                    request.get("shopName"),
                    request.get("reason")
            );
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", error));
            }
            return ResponseEntity.ok(Map.of("success", true, "message", "注册成功，请登录。商家账号需要等待管理员审核。"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true));
    }

    private Map<String, Object> sanitize(User user) {
        if (user == null) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("role", user.getRole());
        result.put("displayName", user.getDisplayName());
        result.put("phone", user.getPhone());
        result.put("status", user.getStatus());
        result.put("merchantReviewStatus", user.getMerchantReviewStatus());
        result.put("merchantApproved", user.isMerchantApproved());
        return result;
    }
}
