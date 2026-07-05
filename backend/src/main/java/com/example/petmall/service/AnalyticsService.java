package com.example.petmall.service;

import com.example.petmall.mapper.AnalyticsMapper;
import com.example.petmall.model.AnalyticsMetric;
import com.example.petmall.model.BehaviorEventRequest;
import com.example.petmall.model.BehaviorEventView;
import com.example.petmall.model.Product;
import com.example.petmall.model.UserProfile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnalyticsService {
    private final AnalyticsMapper analyticsMapper;

    public AnalyticsService(AnalyticsMapper analyticsMapper) {
        this.analyticsMapper = analyticsMapper;
    }

    @Transactional
    public void trackProductView(Long customerId, Product product, String source) {
        if (customerId == null || product == null) {
            return;
        }
        track(customerId, "VIEW_PRODUCT", product.getId(), product.getCategory(), source, 1, 1, 0, 0, 1);
    }

    @Transactional
    public void trackAddCart(Long customerId, Product product, Integer quantity) {
        if (customerId == null || product == null) {
            return;
        }
        int safeQuantity = quantity == null || quantity < 1 ? 1 : quantity;
        track(customerId, "ADD_CART", product.getId(), product.getCategory(), "cart", safeQuantity, 0, 1, 0, 3);
    }

    @Transactional
    public void trackPurchase(Long customerId, Product product, Integer quantity) {
        if (customerId == null || product == null) {
            return;
        }
        int safeQuantity = quantity == null || quantity < 1 ? 1 : quantity;
        track(customerId, "PURCHASE", product.getId(), product.getCategory(), "checkout", safeQuantity, 0, 0, 1, 6);
    }

    @Transactional
    public void trackFrontendEvent(Long customerId, BehaviorEventRequest request) {
        if (request == null || !StringUtils.hasText(request.getEventType())) {
            return;
        }
        String eventType = request.getEventType().trim().toUpperCase();
        if (!"PAGE_VIEW".equals(eventType) && !"SEARCH".equals(eventType)) {
            return;
        }
        int quantity = request.getQuantity() == null || request.getQuantity() < 1 ? 1 : request.getQuantity();
        analyticsMapper.insertEvent(customerId, eventType, request.getProductId(),
                request.getCategory(), request.getSource(), quantity);
        if (customerId != null) {
            int browseDelta = "PAGE_VIEW".equals(eventType) ? 1 : 0;
            analyticsMapper.upsertProfile(customerId, request.getCategory(), browseDelta, 0, 0, 1);
            String favoriteCategory = analyticsMapper.findFavoriteCategory(customerId);
            analyticsMapper.upsertProfile(customerId, favoriteCategory, 0, 0, 0, 0);
        }
    }

    public List<AnalyticsMetric> countEventsByType() {
        return analyticsMapper.countEventsByType();
    }

    public List<AnalyticsMetric> countEventsByCategory() {
        return analyticsMapper.countEventsByCategory();
    }

    public List<AnalyticsMetric> topViewedProducts() {
        return analyticsMapper.topProductsByEvent("VIEW_PRODUCT");
    }

    public List<AnalyticsMetric> topPurchasedProducts() {
        return analyticsMapper.topProductsByEvent("PURCHASE");
    }

    public List<AnalyticsMetric> revenueByCategory() {
        return analyticsMapper.revenueByCategory();
    }

    public List<AnalyticsMetric> salesTrend(int days) {
        return analyticsMapper.salesTrend(days);
    }

    public List<AnalyticsMetric> userSegments() {
        return analyticsMapper.userSegments();
    }

    public List<AnalyticsMetric> conversionFunnel() {
        return analyticsMapper.conversionFunnel();
    }

    public Integer countTodayEvents() {
        return analyticsMapper.countTodayEvents();
    }

    public List<BehaviorEventView> recentEvents(int limit) {
        return analyticsMapper.recentEvents(limit);
    }

    public List<UserProfile> listProfiles() {
        return analyticsMapper.listProfiles();
    }

    private void track(Long customerId, String eventType, Long productId, String category, String source,
                       Integer quantity, Integer browseDelta, Integer cartDelta, Integer orderDelta, Integer scoreDelta) {
        analyticsMapper.insertEvent(customerId, eventType, productId, category, source, quantity);
        analyticsMapper.upsertProfile(customerId, category, browseDelta, cartDelta, orderDelta, scoreDelta);
        String favoriteCategory = analyticsMapper.findFavoriteCategory(customerId);
        analyticsMapper.upsertProfile(customerId, favoriteCategory, 0, 0, 0, 0);
    }
}
