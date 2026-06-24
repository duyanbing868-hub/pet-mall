package com.example.petmall.mapper;

import com.example.petmall.model.CartItemView;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CartMapper {
    List<CartItemView> listByUser(@Param("userId") Long userId);

    int insertOrIncrease(@Param("userId") Long userId, @Param("productId") Long productId, @Param("quantity") Integer quantity);

    int setQuantity(@Param("userId") Long userId, @Param("productId") Long productId, @Param("quantity") Integer quantity);

    int deleteItem(@Param("userId") Long userId, @Param("productId") Long productId);

    int clear(@Param("userId") Long userId);
}
