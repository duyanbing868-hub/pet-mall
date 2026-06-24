package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.service.OrderService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "CUSTOMER", model)) {
            return "message";
        }
        model.addAttribute("orders", orderService.listByCustomer(user.getId()));
        return "orders";
    }

    @PostMapping("/orders/cancel")
    public String cancel(@RequestParam Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return "redirect:/login";
        }
        String error = orderService.cancel(id, user.getId());
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "订单已取消。" : error);
        return "redirect:/orders";
    }
}
