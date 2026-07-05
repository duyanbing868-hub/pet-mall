package com.example.petmall.controller;

import com.example.petmall.model.Product;
import com.example.petmall.model.User;
import com.example.petmall.service.ImageStorageService;
import com.example.petmall.service.OrderService;
import com.example.petmall.service.ProductService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant")
public class ApiMerchantController {
    private final ProductService productService;
    private final OrderService orderService;
    private final ImageStorageService imageStorageService;

    public ApiMerchantController(ProductService productService, OrderService orderService, ImageStorageService imageStorageService) {
        this.productService = productService;
        this.orderService = orderService;
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/products/upload")
    public ResponseEntity<Map<String, Object>> uploadProductImage(@RequestParam("file") MultipartFile file,
                                                                  HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return unauthorized("请先登录商家账号。");
        }
        try {
            String imageUrl = imageStorageService.storeProductImage(file);
            if (imageUrl == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "请选择要上传的商品图片。"));
            }
            return ResponseEntity.ok(Map.of("success", true, "imageUrl", imageUrl));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "商品图片保存失败，请稍后重试。"));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return unauthorized("请先登录商家账号。");
        }
        return ResponseEntity.ok(Map.of(
                "products", productService.listByMerchant(user.getId()),
                "orders", orderService.listByMerchant(user.getId()),
                "merchantApproved", user.isMerchantApproved(),
                "reviewStatus", user.getMerchantReviewStatus()
        ));
    }

    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> saveProduct(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return unauthorized("请先登录商家账号。");
        }
        Product product = toProduct(request);
        String error = product.getId() == null
                ? productService.createProduct(user, product)
                : productService.updateByMerchant(user, product);
        return result(error, product.getId() == null ? "商品上架成功。" : "商品已更新。");
    }

    @PostMapping("/products/status")
    public ResponseEntity<Map<String, Object>> status(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return unauthorized("请先登录商家账号。");
        }
        String error = productService.setMerchantStatus(user, asLong(request.get("id")), stringValue(request.get("status")));
        return result(error, "商品状态已更新。");
    }

    @PostMapping("/orders/ship")
    public ResponseEntity<Map<String, Object>> ship(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isMerchant()) {
            return unauthorized("请先登录商家账号。");
        }
        String error = orderService.ship(asLong(request.get("id")), user.getId());
        return result(error, "订单已发货。");
    }

    private Product toProduct(Map<String, Object> request) {
        Product product = new Product();
        product.setId(asLong(request.get("id")));
        product.setName(stringValue(request.get("name")));
        product.setCategory(stringValue(request.get("category")));
        product.setPrice(new BigDecimal(stringValue(request.getOrDefault("price", "0"))));
        product.setStock(asInt(request.get("stock"), 1));
        product.setImageUrl(stringValue(request.get("imageUrl")));
        product.setDescription(stringValue(request.get("description")));
        return product;
    }

    private ResponseEntity<Map<String, Object>> result(String error, String success) {
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", error));
        }
        return ResponseEntity.ok(Map.of("success", true, "message", success));
    }

    private ResponseEntity<Map<String, Object>> unauthorized(String message) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", false);
        result.put("message", message);
        return ResponseEntity.status(401).body(result);
    }

    private Long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value == null || value.toString().isBlank() ? null : Long.parseLong(value.toString());
    }

    private Integer asInt(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return value == null ? fallback : Integer.parseInt(value.toString());
        } catch (Exception e) {
            return fallback;
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
