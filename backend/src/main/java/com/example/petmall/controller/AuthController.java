package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        User user = authService.login(username, password);
        if (user == null) {
            model.addAttribute("error", "用户名或密码错误，或账号已被禁用。");
            return "login";
        }
        session.setAttribute("loginUser", user);
        if (user.isAdmin()) {
            return "redirect:/admin";
        }
        if (user.isMerchant()) {
            return "redirect:/merchant";
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String displayName,
                           @RequestParam(required = false) String phone,
                           @RequestParam(defaultValue = "CUSTOMER") String role,
                           @RequestParam(required = false) String shopName,
                           @RequestParam(required = false) String reason,
                           Model model) {
        try {
            String error = authService.register(username, password, displayName, phone, role, shopName, reason);
            if (error != null) {
                model.addAttribute("error", error);
                return "register";
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        model.addAttribute("success", "注册成功，请登录。商家账号需要等待管理员审核后才能上架商品。");
        return "login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
