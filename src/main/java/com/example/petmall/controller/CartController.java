package com.example.petmall.controller;

import com.example.petmall.model.CartItemView;
import com.example.petmall.model.User;
import com.example.petmall.service.CartService;
import com.example.petmall.service.OrderService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CartController {
    private final CartService cartService;
    private final OrderService orderService;

    public CartController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "CUSTOMER", model)) {
            return "message";
        }
        List<CartItemView> items = cartService.list(user.getId());
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.total(items));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "1") Integer quantity,
                      HttpSession session,
                      RedirectAttributes redirectAttributes,
                      Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "CUSTOMER", model)) {
            return "message";
        }
        String error = cartService.add(user.getId(), productId, quantity);
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "已加入购物车。" : error);
        return "redirect:/products/" + productId;
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam Long productId,
                         @RequestParam Integer quantity,
                         HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isCustomer()) {
            cartService.setQuantity(user.getId(), productId, quantity);
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam Long productId, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isCustomer()) {
            cartService.deleteItem(user.getId(), productId);
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clear(HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user != null && user.isCustomer()) {
            cartService.clear(user.getId());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam(required = false) List<Long> selectedCartIds,
                           @RequestParam String province,
                           @RequestParam String city,
                           @RequestParam String county,
                           @RequestParam String detailAddress,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return "redirect:/login";
        }
        String error = orderService.checkout(user.getId(), selectedCartIds, province, city, county, detailAddress);
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "结算成功，商家发货前可取消订单。" : error);
        return error == null ? "redirect:/orders" : "redirect:/cart";
    }
}
