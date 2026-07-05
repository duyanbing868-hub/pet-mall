package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.service.AdminService;
import com.example.petmall.service.AiConfigService;
import com.example.petmall.service.AnalyticsService;
import com.example.petmall.service.ChatService;
import com.example.petmall.service.ProductService;
import com.example.petmall.service.RecommendationService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {
    private final AdminService adminService;
    private final ProductService productService;
    private final AnalyticsService analyticsService;
    private final RecommendationService recommendationService;
    private final AiConfigService aiConfigService;
    private final ChatService chatService;

    public AdminController(AdminService adminService, ProductService productService,
                           AnalyticsService analyticsService, RecommendationService recommendationService,
                           AiConfigService aiConfigService, ChatService chatService) {
        this.adminService = adminService;
        this.productService = productService;
        this.analyticsService = analyticsService;
        this.recommendationService = recommendationService;
        this.aiConfigService = aiConfigService;
        this.chatService = chatService;
    }

    @GetMapping("/admin")
    public String dashboard(HttpSession session, Model model) {
        if (!requireAdmin(session, model)) {
            return "message";
        }
        return "admin-dashboard";
    }

    @GetMapping("/admin/applications")
    public String applications(HttpSession session, Model model) {
        if (!requireAdmin(session, model)) {
            return "message";
        }
        model.addAttribute("applications", adminService.listApplications());
        return "admin-applications";
    }

    @GetMapping("/admin/accounts")
    public String accounts(HttpSession session, Model model) {
        if (!requireAdmin(session, model)) {
            return "message";
        }
        model.addAttribute("accounts", adminService.listAccounts());
        return "admin-accounts";
    }

    @GetMapping("/admin/products")
    public String products(HttpSession session, Model model) {
        if (!requireAdmin(session, model)) {
            return "message";
        }
        model.addAttribute("products", productService.listAllForAdmin());
        return "admin-products";
    }

    @GetMapping("/admin/analytics")
    public String analytics(@RequestParam(required = false, defaultValue = "1") Long recommendCustomerId,
                            HttpSession session,
                            Model model) {
        if (!requireAdmin(session, model)) {
            return "message";
        }
        model.addAttribute("eventMetrics", analyticsService.countEventsByType());
        model.addAttribute("categoryMetrics", analyticsService.countEventsByCategory());
        model.addAttribute("topViewedProducts", analyticsService.topViewedProducts());
        model.addAttribute("topPurchasedProducts", analyticsService.topPurchasedProducts());
        model.addAttribute("revenueByCategory", analyticsService.revenueByCategory());
        model.addAttribute("salesTrend", analyticsService.salesTrend(30));
        model.addAttribute("userSegments", analyticsService.userSegments());
        model.addAttribute("conversionFunnel", analyticsService.conversionFunnel());
        model.addAttribute("todayEvents", analyticsService.countTodayEvents());
        model.addAttribute("recentEvents", analyticsService.recentEvents(12));
        model.addAttribute("profiles", analyticsService.listProfiles());
        model.addAttribute("recommendCustomerId", recommendCustomerId);
        model.addAttribute("recommendations", recommendationService.recommendForCustomer(recommendCustomerId, 8));
        return "admin-analytics";
    }

    @GetMapping("/admin/ai")
    public String aiConfig(HttpSession session, Model model) {
        if (!requireAdmin(session, model)) {
            return "message";
        }
        model.addAttribute("config", aiConfigService.getConfigForAdmin());
        model.addAttribute("chatSessions", chatService.listSessionsForAdmin(20));
        model.addAttribute("sessionCount", chatService.countSessions());
        model.addAttribute("messageCount", chatService.countMessages());
        model.addAttribute("knowledgeList", chatService.listKnowledge());
        return "admin-ai";
    }

    @PostMapping("/admin/ai/config")
    public String saveAiConfig(@RequestParam(required = false) String apiKey,
                               @RequestParam(required = false) String baseUrl,
                               @RequestParam(required = false) String chatModel,
                               @RequestParam(required = false) String systemPrompt,
                               @RequestParam(required = false) String temperature,
                               @RequestParam(required = false) String maxTokens,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isAdmin()) {
            java.util.Map<String, String> values = new java.util.LinkedHashMap<>();
            if (apiKey != null && !apiKey.contains("*")) {
                values.put("api_key", apiKey);
            }
            values.put("base_url", baseUrl);
            values.put("chat_model", chatModel);
            values.put("system_prompt", systemPrompt);
            values.put("temperature", temperature);
            values.put("max_tokens", maxTokens);
            aiConfigService.save(values);
            redirectAttributes.addFlashAttribute("success", "AI 配置已保存。");
        }
        return "redirect:/admin/ai";
    }

    @PostMapping("/admin/ai/test")
    public String testAiConfig(HttpSession session, RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isAdmin()) {
            java.util.Map<String, Object> result = aiConfigService.testConnection();
            redirectAttributes.addFlashAttribute("testResult", result);
        }
        return "redirect:/admin/ai";
    }

    @PostMapping("/admin/accounts/status")
    public String updateAccount(@RequestParam Long id,
                                @RequestParam String role,
                                @RequestParam String status,
                                HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isAdmin()) {
            adminService.updateAccountStatus(id, role, status);
        }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/admin/applications/review")
    public String review(@RequestParam Long id,
                         @RequestParam String status,
                         @RequestParam(required = false) String comment,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isAdmin()) {
            adminService.reviewMerchantApplication(id, status, comment);
            redirectAttributes.addFlashAttribute("success", "商家申请已处理。");
        }
        return "redirect:/admin/applications";
    }

    @PostMapping("/admin/products/return")
    public String returnProduct(@RequestParam Long id,
                                @RequestParam(required = false) String reason,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isAdmin()) {
            productService.returnProduct(id, reason);
            redirectAttributes.addFlashAttribute("success", "商品已打回。");
        }
        return "redirect:/admin/products";
    }

    private boolean requireAdmin(HttpSession session, Model model) {
        return WebUtil.requireRole(WebUtil.currentUser(session), "ADMIN", model);
    }
}
