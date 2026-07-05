package com.example.petmall.mapper;

import com.example.petmall.model.Product;
import com.example.petmall.model.RecommendationView;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {
    Product findById(@Param("id") Long id);

    List<Product> listOnSale(@Param("category") String category, @Param("keyword") String keyword);

    List<Product> listByMerchant(@Param("merchantId") Long merchantId);

    List<Product> listAllForAdmin();

    List<RecommendationView> recommendForCustomer(@Param("customerId") Long customerId, @Param("limit") Integer limit);

    List<RecommendationView> recommendByProfile(@Param("customerId") Long customerId, @Param("limit") Integer limit);

    List<RecommendationView> recommendByBehavior(@Param("customerId") Long customerId, @Param("limit") Integer limit);

    List<RecommendationView> listHotProducts(@Param("limit") Integer limit);

    int insert(Product product);

    int updateByMerchant(Product product);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("returnReason") String returnReason);

    int updateMerchantStatus(@Param("id") Long id, @Param("merchantId") Long merchantId, @Param("status") String status);

    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
