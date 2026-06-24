package com.example.petmall.controller;

import com.example.petmall.model.Product;
import com.example.petmall.model.User;
import com.example.petmall.service.OrderService;
import com.example.petmall.service.ImageStorageService;
import com.example.petmall.service.ProductService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;

@Controller
public class MerchantController {
    private final ProductService productService;
    private final OrderService orderService;
    private final ImageStorageService imageStorageService;

    public MerchantController(ProductService productService, OrderService orderService, ImageStorageService imageStorageService) {
        this.productService = productService;
        this.orderService = orderService;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping("/merchant")
    public String dashboard(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "MERCHANT", model)) {
            return "message";
        }
        model.addAttribute("products", productService.listByMerchant(user.getId()));
        model.addAttribute("orders", orderService.listByMerchant(user.getId()));
        return "merchant-dashboard";
    }

    @GetMapping("/merchant/products/new")
    public String newProduct(HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "MERCHANT", model)) {
            return "message";
        }
        if (!user.isMerchantApproved()) {
            model.addAttribute("message", "商家申请审核通过后才能上架商品。当前状态：" + user.getMerchantReviewStatus());
            return "message";
        }
        model.addAttribute("product", new Product());
        return "product-form";
    }

    @GetMapping("/merchant/products/edit")
    public String editProduct(@RequestParam Long id, HttpSession session, Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "MERCHANT", model)) {
            return "message";
        }
        Product product = productService.findById(id);
        if (product == null || !product.getMerchantId().equals(user.getId())) {
            model.addAttribute("message", "只能编辑自己上架的商品。");
            return "message";
        }
        if ("RETURNED".equals(product.getStatus())) {
            model.addAttribute("message", "该商品已被管理员打回，不能直接编辑恢复。");
            return "message";
        }
        model.addAttribute("product", product);
        return "product-form";
    }

    @PostMapping("/merchant/products")
    public String createProduct(@RequestParam String name,
                                @RequestParam String category,
                                @RequestParam BigDecimal price,
                                @RequestParam Integer stock,
                                @RequestParam(required = false) String imageUrl,
                                @RequestParam(required = false) MultipartFile imageFile,
                                @RequestParam String description,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "MERCHANT", model)) {
            return "message";
        }
        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        try {
            product.setImageUrl(resolveImageUrl(imageUrl, imageFile));
        } catch (IOException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/merchant/products/new";
        }
        product.setDescription(description);
        String error = productService.createProduct(user, product);
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "商品上架成功。" : error);
        return error == null ? "redirect:/merchant" : "redirect:/merchant/products/new";
    }

    @PostMapping("/merchant/products/update")
    public String updateProduct(@RequestParam Long id,
                                @RequestParam String name,
                                @RequestParam String category,
                                @RequestParam BigDecimal price,
                                @RequestParam Integer stock,
                                @RequestParam(required = false) String imageUrl,
                                @RequestParam(required = false) MultipartFile imageFile,
                                @RequestParam String description,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User user = WebUtil.currentUser(session);
        if (!WebUtil.requireRole(user, "MERCHANT", model)) {
            return "message";
        }
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        try {
            product.setImageUrl(resolveImageUrl(imageUrl, imageFile));
        } catch (IOException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/merchant/products/edit?id=" + id;
        }
        product.setDescription(description);
        String error = productService.updateByMerchant(user, product);
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "商品已更新。" : error);
        return "redirect:/merchant";
    }

    @PostMapping("/merchant/products/status")
    public String updateStatus(@RequestParam Long id,
                               @RequestParam String status,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return "redirect:/login";
        }
        String error = productService.setMerchantStatus(user, id, status);
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "商品状态已更新。" : error);
        return "redirect:/merchant";
    }

    @PostMapping("/merchant/orders/ship")
    public String ship(@RequestParam Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return "redirect:/login";
        }
        String error = orderService.ship(id, user.getId());
        redirectAttributes.addFlashAttribute(error == null ? "success" : "error",
                error == null ? "订单已发货。" : error);
        return "redirect:/merchant";
    }

    private String resolveImageUrl(String currentImageUrl, MultipartFile imageFile) throws IOException {
        String uploadedImageUrl = imageStorageService.storeProductImage(imageFile);
        return uploadedImageUrl == null ? currentImageUrl : uploadedImageUrl;
    }
}
