package com.example.petmall.service;

import com.example.petmall.mapper.ProductMapper;
import com.example.petmall.model.RecommendationView;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {
    private final ProductMapper productMapper;

    public RecommendationService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<RecommendationView> recommendForCustomer(Long customerId, int limit) {
        if (customerId == null) {
            return productMapper.listHotProducts(limit);
        }
        List<RecommendationView> products = productMapper.recommendForCustomer(customerId, limit);
        return products.isEmpty() ? productMapper.listHotProducts(limit) : products;
    }

    public Map<String, List<RecommendationView>> compareStrategies(Long customerId, int limit) {
        int safeLimit = limit < 1 ? 8 : Math.min(limit, 20);
        Map<String, List<RecommendationView>> result = new LinkedHashMap<>();
        result.put("mixed", recommendForCustomer(customerId, safeLimit));
        result.put("profile", customerId == null ? productMapper.listHotProducts(safeLimit) : productMapper.recommendByProfile(customerId, safeLimit));
        result.put("behavior", customerId == null ? productMapper.listHotProducts(safeLimit) : productMapper.recommendByBehavior(customerId, safeLimit));
        result.put("hot", productMapper.listHotProducts(safeLimit));
        return result;
    }
}
