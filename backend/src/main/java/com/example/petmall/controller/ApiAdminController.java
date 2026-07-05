package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.model.ChatKnowledge;
import com.example.petmall.service.AdminService;
import com.example.petmall.service.AiConfigService;
import com.example.petmall.service.AnalyticsService;
import com.example.petmall.service.ChatService;
import com.example.petmall.service.ProductService;
import com.example.petmall.service.RecommendationService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {
    private final AdminService adminService;
    private final ProductService productService;
    private final AnalyticsService analyticsService;
    private final RecommendationService recommendationService;
    private final AiConfigService aiConfigService;
    private final ChatService chatService;

    public ApiAdminController(AdminService adminService,
                              ProductService productService,
                              AnalyticsService analyticsService,
                              RecommendationService recommendationService,
                              AiConfigService aiConfigService,
                              ChatService chatService) {
        this.adminService = adminService;
        this.productService = productService;
        this.analyticsService = analyticsService;
        this.recommendationService = recommendationService;
        this.aiConfigService = aiConfigService;
        this.chatService = chatService;
    }

    @GetMapping("/overview")
    public ResponseEntity<?> overview(HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        return ResponseEntity.ok(Map.of(
                "applications", adminService.listApplications(),
                "accounts", adminService.listAccounts(),
                "products", productService.listAllForAdmin()
        ));
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> analytics(@RequestParam(required = false, defaultValue = "1") Long recommendCustomerId,
                                       HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("eventMetrics", analyticsService.countEventsByType());
        result.put("categoryMetrics", analyticsService.countEventsByCategory());
        result.put("topViewedProducts", analyticsService.topViewedProducts());
        result.put("topPurchasedProducts", analyticsService.topPurchasedProducts());
        result.put("revenueByCategory", analyticsService.revenueByCategory());
        result.put("salesTrend", analyticsService.salesTrend(30));
        result.put("userSegments", analyticsService.userSegments());
        result.put("conversionFunnel", analyticsService.conversionFunnel());
        result.put("todayEvents", analyticsService.countTodayEvents());
        result.put("recentEvents", analyticsService.recentEvents(12));
        result.put("profiles", analyticsService.listProfiles());
        result.put("recommendations", recommendationService.recommendForCustomer(recommendCustomerId, 8));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/recommend/strategies")
    public ResponseEntity<?> recommendStrategies(@RequestParam(required = false, defaultValue = "1") Long customerId,
                                                 @RequestParam(required = false, defaultValue = "8") Integer topN,
                                                 HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        return ResponseEntity.ok(recommendationService.compareStrategies(customerId, topN == null ? 8 : topN));
    }

    @GetMapping("/ai")
    public ResponseEntity<?> ai(HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        return ResponseEntity.ok(Map.of(
                "config", aiConfigService.getConfigForAdmin(),
                "chatSessions", chatService.listSessionsForAdmin(20),
                "sessionCount", chatService.countSessions(),
                "messageCount", chatService.countMessages(),
                "knowledgeList", chatService.listKnowledgeForAdmin()
        ));
    }

    @PostMapping("/ai/config")
    public ResponseEntity<Map<String, Object>> saveAi(@RequestBody Map<String, String> request, HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        Map<String, String> values = new LinkedHashMap<>();
        if (request.get("apiKey") != null && !request.get("apiKey").contains("*")) {
            values.put("api_key", request.get("apiKey"));
        }
        values.put("base_url", request.get("baseUrl"));
        values.put("chat_model", request.get("chatModel"));
        values.put("system_prompt", request.get("systemPrompt"));
        values.put("temperature", request.get("temperature"));
        values.put("max_tokens", request.get("maxTokens"));
        values.put("embedding_model", request.get("embeddingModel"));
        values.put("asr_model", request.get("asrModel"));
        values.put("tool_call_enabled", request.get("toolCallEnabled"));
        values.put("rag_enabled", request.get("ragEnabled"));
        values.put("rag_top_k", request.get("ragTopK"));
        values.put("asr_enabled", request.get("asrEnabled"));
        aiConfigService.save(values);
        return ResponseEntity.ok(Map.of("success", true, "message", "AI 配置已保存。"));
    }

    @PostMapping("/ai/test")
    public ResponseEntity<?> testAi(HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        return ResponseEntity.ok(aiConfigService.testConnection());
    }

    @PostMapping("/ai/knowledge/save")
    public ResponseEntity<Map<String, Object>> saveKnowledge(@RequestBody ChatKnowledge knowledge, HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        try {
            String error = chatService.saveKnowledge(knowledge);
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", error));
            }
            return ResponseEntity.ok(Map.of("success", true, "message", "知识库内容已保存。"));
        } catch (Exception e) {
            String message = e.getMessage() == null ? "知识库内容保存失败。" : e.getMessage();
            if (message.contains("Duplicate") || message.contains("uk_chat_knowledge_title")) {
                message = "知识标题已存在，请换一个标题。";
            }
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", message));
        }
    }

    @PostMapping("/ai/knowledge/delete")
    public ResponseEntity<Map<String, Object>> deleteKnowledge(@RequestBody Map<String, Object> request, HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        chatService.deleteKnowledge(asLong(request.get("id")));
        return ResponseEntity.ok(Map.of("success", true, "message", "知识库内容已删除。"));
    }

    @PostMapping("/accounts/status")
    public ResponseEntity<Map<String, Object>> accountStatus(@RequestBody Map<String, Object> request, HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        adminService.updateAccountStatus(asLong(request.get("id")), stringValue(request.get("role")), stringValue(request.get("status")));
        return ResponseEntity.ok(Map.of("success", true, "message", "账号状态已更新。"));
    }

    @PostMapping("/applications/review")
    public ResponseEntity<Map<String, Object>> review(@RequestBody Map<String, Object> request, HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        adminService.reviewMerchantApplication(asLong(request.get("id")), stringValue(request.get("status")), stringValue(request.get("comment")));
        return ResponseEntity.ok(Map.of("success", true, "message", "商家申请已处理。"));
    }

    @PostMapping("/products/return")
    public ResponseEntity<Map<String, Object>> returnProduct(@RequestBody Map<String, Object> request, HttpSession session) {
        if (!isAdmin(session)) {
            return unauthorized();
        }
        productService.returnProduct(asLong(request.get("id")), stringValue(request.get("reason")));
        return ResponseEntity.ok(Map.of("success", true, "message", "商品已打回。"));
    }

    private boolean isAdmin(HttpSession session) {
        User user = WebUtil.currentUser(session);
        return user != null && user.isAdmin();
    }

    private ResponseEntity<Map<String, Object>> unauthorized() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", false);
        result.put("message", "请先登录管理员账号。");
        return ResponseEntity.status(401).body(result);
    }

    private Long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value == null ? null : Long.parseLong(value.toString());
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
