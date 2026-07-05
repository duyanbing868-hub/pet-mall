package com.example.petmall.service;

import com.example.petmall.mapper.CartMapper;
import com.example.petmall.mapper.ProductMapper;
import com.example.petmall.model.CartItemView;
import com.example.petmall.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final AnalyticsService analyticsService;

    public CartService(CartMapper cartMapper, ProductMapper productMapper, AnalyticsService analyticsService) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
        this.analyticsService = analyticsService;
    }

    public List<CartItemView> list(Long userId) {
        return cartMapper.listByUser(userId);
    }

    public String add(Long userId, Long productId, Integer quantity) {
        Product product = productMapper.findById(productId);
        if (product == null || !"ON_SALE".equals(product.getStatus())) {
            return "商品不存在或已下架。";
        }
        int safeQuantity = quantity == null || quantity < 1 ? 1 : quantity;
        if (product.getStock() < safeQuantity) {
            return "库存不足。";
        }
        cartMapper.insertOrIncrease(userId, productId, safeQuantity);
        analyticsService.trackAddCart(userId, product, safeQuantity);
        return null;
    }

    public void setQuantity(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            cartMapper.deleteItem(userId, productId);
        } else {
            cartMapper.setQuantity(userId, productId, quantity);
        }
    }

    public void deleteItem(Long userId, Long productId) {
        cartMapper.deleteItem(userId, productId);
    }

    public void clear(Long userId) {
        cartMapper.clear(userId);
    }

    public BigDecimal total(List<CartItemView> items) {
        return items.stream()
                .map(CartItemView::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
