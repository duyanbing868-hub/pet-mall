package com.example.petmall.service;

import com.example.petmall.mapper.CartMapper;
import com.example.petmall.mapper.OrderMapper;
import com.example.petmall.mapper.ProductMapper;
import com.example.petmall.model.CartItemView;
import com.example.petmall.model.OrderView;
import com.example.petmall.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final AnalyticsService analyticsService;

    public OrderService(CartMapper cartMapper, ProductMapper productMapper, OrderMapper orderMapper, AnalyticsService analyticsService) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.analyticsService = analyticsService;
    }

    @Transactional
    public String checkout(Long customerId, List<Long> selectedCartIds, String province, String city, String county, String detailAddress) {
        if (selectedCartIds == null || selectedCartIds.isEmpty()) {
            return "请选择要结算的商品。";
        }
        String normalizedAddress = buildAddress(province, city, county, detailAddress);
        if (!StringUtils.hasText(normalizedAddress)) {
            return "请填写收货地址。";
        }
        if (normalizedAddress.length() > 255) {
            return "收货地址不能超过 255 个字符。";
        }
        List<CartItemView> items = cartMapper.listByUser(customerId);
        if (items.isEmpty()) {
            return "购物车为空。";
        }
        Set<Long> selectedIds = new HashSet<>(selectedCartIds);
        List<CartItemView> selectedItems = items.stream()
                .filter(item -> selectedIds.contains(item.getCartId()))
                .toList();
        if (selectedItems.isEmpty()) {
            return "请选择有效的购物车商品。";
        }
        for (CartItemView item : selectedItems) {
            Product product = productMapper.findById(item.getProductId());
            if (product == null || product.getStock() < item.getQuantity()) {
                return "商品库存不足：" + item.getProductName();
            }
            int updated = productMapper.decreaseStock(product.getId(), item.getQuantity());
            if (updated == 0) {
                return "商品库存不足：" + item.getProductName();
            }
            orderMapper.insert(customerId, product.getId(), product.getMerchantId(),
                    item.getPrice(), item.getQuantity(), item.getSubtotal(), normalizedAddress);
            analyticsService.trackPurchase(customerId, product, item.getQuantity());
        }
        for (CartItemView item : selectedItems) {
            cartMapper.deleteItem(customerId, item.getProductId());
        }
        return null;
    }

    public List<OrderView> listByCustomer(Long customerId) {
        return orderMapper.listByCustomer(customerId);
    }

    public List<OrderView> listByMerchant(Long merchantId) {
        return orderMapper.listByMerchant(merchantId);
    }

    public String cancel(Long id, Long customerId) {
        return orderMapper.cancelByCustomer(id, customerId) == 1 ? null : "订单已发货或不存在，无法取消。";
    }

    public String ship(Long id, Long merchantId) {
        return orderMapper.shipByMerchant(id, merchantId) == 1 ? null : "订单不存在或已取消，无法发货。";
    }

    private String buildAddress(String province, String city, String county, String detailAddress) {
        if (!StringUtils.hasText(province) || !StringUtils.hasText(city)
                || !StringUtils.hasText(county) || !StringUtils.hasText(detailAddress)) {
            return "";
        }
        return province.trim() + " " + city.trim() + " " + county.trim() + " " + detailAddress.trim();
    }
}
