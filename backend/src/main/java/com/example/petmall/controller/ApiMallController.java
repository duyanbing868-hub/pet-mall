package com.example.petmall.controller;

import com.example.petmall.model.BehaviorEventRequest;
import com.example.petmall.model.Product;
import com.example.petmall.model.User;
import com.example.petmall.service.AnalyticsService;
import com.example.petmall.service.CartService;
import com.example.petmall.service.OrderService;
import com.example.petmall.service.ProductService;
import com.example.petmall.service.RecommendationService;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mall")
public class ApiMallController {
    private final ProductService productService;
    private final RecommendationService recommendationService;
    private final AnalyticsService analyticsService;
    private final CartService cartService;
    private final OrderService orderService;

    public ApiMallController(ProductService productService,
                             RecommendationService recommendationService,
                             AnalyticsService analyticsService,
                             CartService cartService,
                             OrderService orderService) {
        this.productService = productService;
        this.recommendationService = recommendationService;
        this.analyticsService = analyticsService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> products(@RequestParam(required = false) String category,
                                                        @RequestParam(required = false) String keyword,
                                                        HttpSession session) {
        User user = WebUtil.currentUser(session);
        Long customerId = user != null && user.isCustomer() ? user.getId() : null;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", productService.listOnSale(category, keyword));
        result.put("recommendations", recommendationService.recommendForCustomer(customerId, 6));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<?> product(@PathVariable Long id, HttpSession session) {
        Product product = productService.findById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        User user = WebUtil.currentUser(session);
        if (user != null && user.isCustomer()) {
            analyticsService.trackProductView(user.getId(), product, "frontend-detail");
        }
        return ResponseEntity.ok(Map.of("product", product));
    }

    @GetMapping("/cart")
    public ResponseEntity<?> cart(HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        var items = cartService.list(user.getId());
        return ResponseEntity.ok(Map.of("items", items, "total", cartService.total(items)));
    }

    @PostMapping("/cart/add")
    public ResponseEntity<Map<String, Object>> addCart(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        Long productId = asLong(request.get("productId"));
        Integer quantity = asInt(request.get("quantity"), 1);
        String error = cartService.add(user.getId(), productId, quantity);
        return result(error, "已加入购物车。");
    }

    @PostMapping("/cart/update")
    public ResponseEntity<Map<String, Object>> updateCart(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        cartService.setQuantity(user.getId(), asLong(request.get("productId")), asInt(request.get("quantity"), 1));
        return ResponseEntity.ok(Map.of("success", true, "message", "购物车已更新。"));
    }

    @PostMapping("/cart/remove")
    public ResponseEntity<Map<String, Object>> removeCart(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        cartService.deleteItem(user.getId(), asLong(request.get("productId")));
        return ResponseEntity.ok(Map.of("success", true, "message", "商品已移出购物车。"));
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        @SuppressWarnings("unchecked")
        List<Object> ids = (List<Object>) request.get("selectedCartIds");
        List<Long> selectedCartIds = ids == null ? List.of() : ids.stream().map(this::asLong).toList();
        String error = orderService.checkout(user.getId(), selectedCartIds,
                stringValue(request.get("province")),
                stringValue(request.get("city")),
                stringValue(request.get("county")),
                stringValue(request.get("detailAddress")));
        return result(error, "结算成功，商家发货前可取消订单。");
    }

    @GetMapping("/orders")
    public ResponseEntity<?> orders(HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        return ResponseEntity.ok(Map.of("orders", orderService.listByCustomer(user.getId())));
    }

    @PostMapping("/orders/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@RequestBody Map<String, Object> request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        if (user == null || !user.isCustomer()) {
            return unauthorized("请先登录普通用户账号。");
        }
        String error = orderService.cancel(asLong(request.get("id")), user.getId());
        return result(error, "订单已取消。");
    }

    @PostMapping("/events")
    public ResponseEntity<Map<String, Object>> track(@RequestBody BehaviorEventRequest request, HttpSession session) {
        User user = WebUtil.currentUser(session);
        Long customerId = user != null && user.isCustomer() ? user.getId() : null;
        analyticsService.trackFrontendEvent(customerId, request);
        return ResponseEntity.ok(Map.of("success", true));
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
        return value == null ? null : Long.parseLong(value.toString());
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
