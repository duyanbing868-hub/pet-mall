package com.example.petmall.mapper;

import com.example.petmall.model.OrderView;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface OrderMapper {
    int insert(@Param("customerId") Long customerId,
               @Param("productId") Long productId,
               @Param("merchantId") Long merchantId,
               @Param("unitPrice") BigDecimal unitPrice,
               @Param("quantity") Integer quantity,
               @Param("totalAmount") BigDecimal totalAmount,
               @Param("deliveryAddress") String deliveryAddress);

    OrderView findById(@Param("id") Long id);

    List<OrderView> listByCustomer(@Param("customerId") Long customerId);

    List<OrderView> listByMerchant(@Param("merchantId") Long merchantId);

    int cancelByCustomer(@Param("id") Long id, @Param("customerId") Long customerId);

    int shipByMerchant(@Param("id") Long id, @Param("merchantId") Long merchantId);
}
