package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.service.AdminService;
import com.example.petmall.service.ProductService;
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

    public AdminController(AdminService adminService, ProductService productService) {
        this.adminService = adminService;
        this.productService = productService;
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
