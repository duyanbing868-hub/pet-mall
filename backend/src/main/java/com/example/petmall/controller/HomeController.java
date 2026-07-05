package com.example.petmall.controller;

import com.example.petmall.service.ProductService;
import com.example.petmall.service.AnalyticsService;
import com.example.petmall.service.RecommendationService;
import com.example.petmall.model.Product;
import com.example.petmall.model.User;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {
    private final ProductService productService;
    private final AnalyticsService analyticsService;
    private final RecommendationService recommendationService;

    public HomeController(ProductService productService,
                          AnalyticsService analyticsService,
                          RecommendationService recommendationService) {
        this.productService = productService;
        this.analyticsService = analyticsService;
        this.recommendationService = recommendationService;
    }

    @GetMapping({"/", "/products"})
    public String index(@RequestParam(required = false) String category,
                        @RequestParam(required = false) String keyword,
                        HttpSession session,
                        Model model) {
        User user = WebUtil.currentUser(session);
        model.addAttribute("products", productService.listOnSale(category, keyword));
        model.addAttribute("recommendations", recommendationService.recommendForCustomer(
                user != null && user.isCustomer() ? user.getId() : null, 4));
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);
        return "index";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Product product = productService.findById(id);
        User user = WebUtil.currentUser(session);
        if (user != null && user.isCustomer()) {
            analyticsService.trackProductView(user.getId(), product, "detail");
        }
        model.addAttribute("product", product);
        model.addAttribute("recommendations", recommendationService.recommendForCustomer(
                user != null && user.isCustomer() ? user.getId() : null, 4));
        return "product-detail";
    }
}
